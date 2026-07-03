package com.userauthproject.api.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CheckoutResponse {

    private boolean status;

    private int statusCode;

    private String statusMessage;

    private Object details;
}