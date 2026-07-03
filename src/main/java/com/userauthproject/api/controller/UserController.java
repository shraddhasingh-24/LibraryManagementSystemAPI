package com.userauthproject.api.controller;

import com.userauthproject.api.dto.StandardResponse;
import com.userauthproject.api.entity.user;
import com.userauthproject.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.nio.file.attribute.UserPrincipal;
import com.userauthproject.api.dto.UserProfileResponse;
import java.util.List;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;
import java.util.LinkedHashMap;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/Users")
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public StandardResponse register(@RequestBody user user) {
        return userService.saveUser(user);
    }

    @GetMapping("/profile")
    public StandardResponse getProfile(
            @RequestHeader("token") String token) {

        return userService.getProfile(token);
    }
    @GetMapping("/all")
    public StandardResponse getAllUsers(
            @RequestHeader("token") String token) {

        return userService.getAllUsers(token);
    }

    @PostMapping("/update")
public StandardResponse updateUser(@RequestHeader("token")String token, @RequestBody user newUser) {return userService.updateUser(newUser,token);}
    @DeleteMapping("/delete")
    public StandardResponse deleteUser(
            @RequestHeader("token") String token){

       return userService.deleteUser(token);
    }

    @GetMapping("/active")
    public StandardResponse getActiveUsers(
            @RequestHeader("token") String token) {

        return userService.getActiveUsers(token);
    }

    @PostMapping("/login")
    public StandardResponse login(@RequestBody user user) {
        return userService.login(
                user.getEmail(),
                user.getPassword()
        );
    }

    @GetMapping("/test")
    public String test() {
        return "API is working";
    }
}