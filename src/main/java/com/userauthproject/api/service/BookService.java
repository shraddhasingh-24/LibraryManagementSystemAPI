package com.userauthproject.api.service;

import com.userauthproject.api.entity.Book;
import com.userauthproject.api.entity.Book;
import com.userauthproject.api.repository.BookRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import com.userauthproject.api.repository.UserRepository;
import com.userauthproject.api.entity.user;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    public BookService(BookRepository bookRepository, UserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }
    public Book addBook(Book book,Long userId){
        user loggedInUser = userRepository.findById(userId).orElseThrow(() ->
                new IllegalArgumentException("User NOT FOUND"));


        book.setAvailable(true);
        book.setCreatedOn(LocalDateTime.now());
        book.setCreatedBy(loggedInUser.getName());

        return bookRepository.save(book);
    }
    public List<Book>getAllBooks() {
        return bookRepository.findAll();
    }

}