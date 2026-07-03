package com.userauthproject.api.controller;

import com.userauthproject.api.dto.CheckoutRequest;
import com.userauthproject.api.dto.CheckoutResponse;
import com.userauthproject.api.entity.Checkout;
import com.userauthproject.api.service.CheckoutService;
import org.springframework.web.bind.annotation.*;
import com.userauthproject.api.dto.StandardResponse;

import java.util.List;

@RestController
@RequestMapping("/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public StandardResponse checkoutBooks(@RequestHeader("token") String token, @RequestBody CheckoutRequest request) {

        return checkoutService.checkoutResponse(request, token);
    }

    @PostMapping("/return")
    public StandardResponse returnBook(@RequestHeader("token") String token, @RequestBody Checkout checkout) {

        return checkoutService.returnBook(checkout.getBookId(), token);
    }

    @PostMapping("/return/multiple")
    public StandardResponse returnMultiple(@RequestHeader("token") String token, @RequestBody CheckoutRequest request) {
        return checkoutService.returnBooks(request, token);
    }
}
