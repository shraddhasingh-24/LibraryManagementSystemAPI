package com.userauthproject.api.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
//@NoArgsConstructor
//@RequiredArgsConstructor
public class CheckoutRequest {
    private List<Long> bookIds;

}
