package com.userauthproject.api.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class BookErrorDetail {

    private Long bookId;
    private String bookName;

    private Long userId;
    private String userName;

    private LocalDateTime checkoutDate;
    private LocalDateTime returnDate;

    private String createdBy;
    private LocalDateTime createdOn;

    private String updatedBy;
    private LocalDateTime updatedOn;
}