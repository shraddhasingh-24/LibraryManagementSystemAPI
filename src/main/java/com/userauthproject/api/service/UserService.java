package com.userauthproject.api.service;

import com.userauthproject.api.dto.CheckoutResponse;
import com.userauthproject.api.dto.StandardResponse;
import com.userauthproject.api.dto.UserProfileResponse;
import com.userauthproject.api.entity.Checkout;
import com.userauthproject.api.entity.Password;
import com.userauthproject.api.entity.Token;
import com.userauthproject.api.entity.user;
import com.userauthproject.api.repository.CheckoutRepository;
import com.userauthproject.api.repository.PasswordRepository;
import com.userauthproject.api.repository.TokenRepository;
import com.userauthproject.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ResponseStatusException;
import com.userauthproject.api.dto.UserProfileResponse;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class UserService {

//    @Autowired
    private final UserRepository userRepository;
    private final PasswordRepository passwordRepository;
    private final TokenRepository tokenRepository;
    private final CheckoutRepository checkoutRepository;

    public StandardResponse saveUser(user newUser) {
        user existingUser = userRepository.findByEmail(newUser.getEmail());
        if (existingUser != null) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (newUser.getAge()<18){
            throw new IllegalArgumentException("Age must be greater than 18");
        }
        user savedUser = userRepository.save(newUser);
        Password password = new Password();
        password.setUserId(savedUser.getId());
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        password.setEncryptedPassword(encoder.encode(newUser.getPassword()));
        password.setCreatedBy(savedUser.getName());
        passwordRepository.save(password);
        StandardResponse standardResponse = new StandardResponse();
        Map<String,Object> map = new LinkedHashMap<>();
        map.put("statusCode",1);
        map.put("statusMessage","Register Processed successfully");
        standardResponse.setStatus(map);
        standardResponse.setDetails(savedUser);
        return standardResponse;

    }

    public StandardResponse getAllUsers(String token) {

        tokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid Token"));

        List<user> users = userRepository.findAll();

        StandardResponse standardResponse = new StandardResponse();

        Map<String,Object> status = new LinkedHashMap<>();
        status.put("statusCode",1);
        status.put("statusMessage","Request Processed Successfully");

        standardResponse.setStatus(status);
        standardResponse.setDetails(users);

        return standardResponse;
    }

    public StandardResponse getProfile(String token) {

        Token tokenEntity = tokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid Token"));

        Long userId = tokenEntity.getUserId();
        user user = userRepository.findById(userId)
                .orElseThrow(()->
                        new IllegalArgumentException("User not found"));
        List<Checkout> checkoutHistory = checkoutRepository.findByUserId(userId);
        Long totalBooksCheckedOut = checkoutRepository.countByUserId(userId);
        Long totalBooksReturned = checkoutRepository.countByUserIdAndReturnDateIsNotNull(userId);
        UserProfileResponse response = new UserProfileResponse();
         response.setUserId(user.getId());
         response.setName(user.getName());
         response.setEmail(user.getEmail());
         response.setAge(user.getAge());
         response.setGender(user.getGender());
         response.setDateOfBirth(user.getDateOfBirth());
         response.setTotalLoginCount(user.getLoginCount());
         response.setActive(user.isActive());
         response.setTotalBooksCheckedOut(totalBooksCheckedOut);
         response.setTotalBooksReturned(totalBooksReturned);
        response.setCheckoutHistory(checkoutHistory);
        StandardResponse standardResponse = new StandardResponse();
         Map<String,Object> status = new LinkedHashMap<>();
         status.put("statusCode",1);
         status.put("statusMessage","Registered Processed successfully");
         standardResponse.setStatus(status);
         standardResponse.setDetails(response);
         return standardResponse;
    }

    public StandardResponse updateUser( user newUser, String token) {
        Token tokenEntity = tokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid Token"));
        Long userId = tokenEntity.getUserId();
        user existingUser = userRepository.findById(userId)
                .orElse(null);

        if (existingUser != null) {
            existingUser.setName(newUser.getName());
            existingUser.setEmail(newUser.getEmail());
            existingUser.setPassword(newUser.getPassword());
            //existingUser.setToken(newUser.getToken());
            existingUser.setActive(newUser.isActive());

            existingUser.setAge(newUser.getAge());
            existingUser.setGender(newUser.getGender());
            existingUser.setDateOfBirth(newUser.getDateOfBirth());

            user updatedUser = userRepository.save(existingUser);

            StandardResponse standardResponse = new StandardResponse();

            Map<String,Object> status = new LinkedHashMap<>();
            status.put("statusCode",1);
            status.put("statusMessage","User Updated successfully");

            standardResponse.setStatus(status);
            standardResponse.setDetails(updatedUser);

            return standardResponse;
        }

        return null;
    }

    public StandardResponse deleteUser(String token ) {
        Token tokenEntity=tokenRepository.findByToken(token)
            .orElseThrow(() ->
                    new IllegalArgumentException("Invalid Token"));
        Long userId = tokenEntity.getUserId();
        userRepository.deleteById(userId);
        StandardResponse standardResponse = new StandardResponse();

        Map<String,Object> status = new LinkedHashMap<>();
        status.put("statusCode",1);
        status.put("statusMessage","User Deleted successfully");

        standardResponse.setStatus(status);
        standardResponse.setDetails(null);

        return standardResponse;
    }

    public StandardResponse login(String email, String password) {

        user existingUser = userRepository.findByEmail(email);

        if (existingUser == null) {
            throw new IllegalArgumentException("Invalid email");
        }
        System.out.println("db Password:"+ existingUser.getPassword());
        System.out.println("input Password:"+ password);
        if (!existingUser.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid Password");

        }
        System.out.println(" User ID:"+ existingUser.getId());
        System.out.println("Before:"+ existingUser.getLoginCount());
        existingUser.setLoginCount(
                existingUser.getLoginCount()== null
                ? 1L
                        :existingUser.getLoginCount()+ 1
        );
        System.out.println("After:"+ existingUser.getLoginCount());
        userRepository.save(existingUser);
        System.out.println("Login Count:"+ existingUser.getLoginCount());

        tokenRepository.findByUserId(existingUser.getId())
                .ifPresent(tokenRepository::delete);

        String token = java.util.UUID.randomUUID()
                .toString()
                .replace("-", "");
        Token tokenEntity = new Token();
        tokenEntity.setUserId(existingUser.getId());
        tokenEntity.setToken(token);
        tokenEntity.setCreatedOn(LocalDateTime.now());
        tokenEntity.setUpdatedOn(LocalDateTime.now());
        tokenRepository.save(tokenEntity);

        existingUser.setToken(token);
        existingUser.setActive(true);
        user loggedInUser = userRepository.save(existingUser);

        StandardResponse standardResponse = new StandardResponse();

        Map<String,Object> status = new LinkedHashMap<>();
        status.put("statusCode",1);
        status.put("statusMessage","Login Processed successfully");

        standardResponse.setStatus(status);
        standardResponse.setDetails(loggedInUser);

        return standardResponse;
    }

    public StandardResponse getActiveUsers(String token) {
        tokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid Token"));

        List<user> users = userRepository.findByActiveTrue();

        StandardResponse standardResponse = new StandardResponse();

        Map<String,Object> status = new LinkedHashMap<>();
        status.put("statusCode",1);
        status.put("statusMessage","Request Processed Successfully");

        standardResponse.setStatus(status);
        standardResponse.setDetails(users);

        return standardResponse;
    }
}