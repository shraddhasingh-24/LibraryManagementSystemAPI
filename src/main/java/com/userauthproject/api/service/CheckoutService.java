package com.userauthproject.api.service;

import com.userauthproject.api.dto.BookErrorDetail;
import com.userauthproject.api.dto.CheckoutRequest;
import com.userauthproject.api.dto.CheckoutResponse;
import com.userauthproject.api.entity.Book;
import com.userauthproject.api.entity.Checkout;
import com.userauthproject.api.entity.Token;
import com.userauthproject.api.entity.user;
import com.userauthproject.api.repository.BookRepository;
import com.userauthproject.api.repository.CheckoutRepository;
import com.userauthproject.api.repository.TokenRepository;
import com.userauthproject.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import com.userauthproject.api.dto.StandardResponse;

import java.time.LocalDateTime;
import java.util.*;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class CheckoutService
{
    private final CheckoutRepository checkoutRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final TokenRepository tokenRepository;
    public CheckoutService(
            CheckoutRepository checkoutRepository,
            UserRepository userRepository,
            BookRepository bookRepository,
            TokenRepository tokenRepository) {
        this.checkoutRepository = checkoutRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.tokenRepository = tokenRepository;
    }
    //public Checkout checkoutBook(Long userId, Long bookId){
          public StandardResponse checkoutResponse(CheckoutRequest request, String token) {

              Token tokenEntity = tokenRepository.findByToken(token)
                      .orElseThrow(() -> new IllegalArgumentException("Invalid Token"));

              Long userId = tokenEntity.getUserId();
          List<Long> bookIds = request.getBookIds();
          user loggedInUser = userRepository.findById(userId).orElseThrow(() ->
                  new IllegalArgumentException("User not found!"));
          // Book book = bookRepository.findById(bookId)
          //       .orElseThrow(()->
          //             new IllegalArgumentException("Book not found"));
          Long count =
                  checkoutRepository.countByUserIdAndReturnDateIsNull(userId);
          if (count + bookIds.size() > 3) {
              throw new IllegalArgumentException(
                      "User cannot borrow more than 3 books");
          }
          List<BookErrorDetail>errors = new ArrayList<>();
              for (Long bookId : bookIds) {

                  Book book = bookRepository.findById(bookId)
                          .orElseThrow(() ->
                                  new IllegalArgumentException("Book not found"));

                  if (checkoutRepository.existsByBookIdAndReturnDateIsNull(bookId)) {

                      Checkout existingCheckout = checkoutRepository
                              .findByBookIdAndReturnDateIsNull(bookId)
                              .orElse(null);

                      if (existingCheckout != null) {
                          user existingUser = userRepository
                                  .findById(existingCheckout.getUserId())
                                  .orElse(null);

                          BookErrorDetail error = new BookErrorDetail();

                          error.setBookId(book.getId());
                          error.setBookName(book.getTitle());

                          error.setUserId(existingCheckout.getUserId());

                          if (existingUser != null) {
                              error.setUserName(existingUser.getName());
                          }

                          error.setCheckoutDate(existingCheckout.getCheckoutDate());
                          error.setReturnDate(existingCheckout.getReturnDate());

                          error.setCreatedBy(existingCheckout.getCreatedBy());
                          error.setCreatedOn(existingCheckout.getCreatedOn());

                          error.setUpdatedBy(existingCheckout.getUpdatedBy());
                          error.setUpdatedOn(existingCheckout.getUpdatedOn());

                          errors.add(error);
                      }
                  }
              }
              if (!errors.isEmpty()) {

                  StandardResponse response = new StandardResponse();
                  Map<String,Object> status= new HashMap<>();
                  status.put("statusCode",-2);
                  status.put("statusMessage","Checkout Failed");
                  response.setStatus(status);
                  Map<String,Object> details = new HashMap<>();
                  details.put("notEligibleBooks", errors);
                  response.setDetails(details);

                  return response;
              }
          List<Checkout> checkouts = new ArrayList<>();
          for (Long bookId : bookIds) {
              Book book = bookRepository.findById(bookId).orElseThrow(() ->
                      new IllegalArgumentException("Book not found"));

          Checkout checkout = new Checkout();
          checkout.setUserId(userId);
          checkout.setBookId(bookId);
          checkout.setCheckoutDate(LocalDateTime.now());
          checkout.setReturnDate(null);
          checkout.setCreatedOn(LocalDateTime.now());
          checkout.setCreatedBy(loggedInUser.getName());
          book.setAvailable(false);
          bookRepository.save(book);
          checkouts.add(checkoutRepository.save(checkout));
      }
              StandardResponse response = new StandardResponse();

              Map<String,Object> status= new HashMap<>();
              status.put("statusCode",1);
              status.put("statusMessage","Registered Processed successfully");
              response.setStatus(status);
              response.setDetails(checkouts);

              return response;

    }
    public StandardResponse returnBook(Long bookId , String token){
            Token tokenEntity = tokenRepository.findByToken(token)
                    .orElseThrow(()->new IllegalArgumentException("Invalid Token"));
            Long userId = tokenEntity.getUserId();
        user loggedInUser = userRepository.findById(userId)
                .orElseThrow(()->new IllegalArgumentException("User not found!"));
        Checkout checkout = checkoutRepository
                .findByUserIdAndBookIdAndReturnDateIsNull(userId,bookId)
                .orElseThrow(()->new IllegalArgumentException("Checkout record not found"));
        checkout.setReturnDate(LocalDateTime.now());
        checkout.setUpdatedOn(LocalDateTime.now());
        checkout.setUpdatedBy(loggedInUser.getName());
        Book book = bookRepository.findById(bookId)
                .orElseThrow(()->new IllegalArgumentException("Book not found"));
        book.setAvailable(true);
        bookRepository.save(book);
        StandardResponse standardResponse = new StandardResponse();

        Map<String,Object> status = new LinkedHashMap<>();
        status.put("statusCode",1);
        status.put("statusMessage","Book Returned Successfully");

        standardResponse.setStatus(status);
        standardResponse.setDetails(checkout);

        return standardResponse;
    }
    public StandardResponse returnBooks(CheckoutRequest request, String token) {

        Token tokenEntity = tokenRepository.findByToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Token"));

        Long userId = tokenEntity.getUserId();
        List<Long> bookIds = request.getBookIds();

        user loggedInUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Checkout> returnedBooks = new ArrayList<>();

        for (Long bookId : bookIds) {

            Checkout checkout = checkoutRepository
                    .findByUserIdAndBookIdAndReturnDateIsNull(userId, bookId)
                    .orElse(null);

            if (checkout == null) {
                System.out.println("Book " + bookId + " is not checked out.");
                continue;
            }

            checkout.setReturnDate(LocalDateTime.now());
            checkout.setUpdatedOn(LocalDateTime.now());
            checkout.setUpdatedBy(loggedInUser.getName());

            Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> new IllegalArgumentException("Book not found"));

            book.setAvailable(true);
            bookRepository.save(book);

            returnedBooks.add(checkoutRepository.save(checkout));
        }

        StandardResponse standardResponse = new StandardResponse();

        Map<String,Object> status = new LinkedHashMap<>();

        status.put("statusCode",1);
        status.put("statusMessage","Books Returned Successfully");

        standardResponse.setStatus(status);
        standardResponse.setDetails(returnedBooks);

        return standardResponse;
    }
}
