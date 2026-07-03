package com.userauthproject.api.dto;
import com.userauthproject.api.entity.Checkout;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
@JsonPropertyOrder({
        "userId",
        "name",
        "email",
        "age",
        "gender",
        "dateOfBirth",
        "active",
        "totalBooksCheckedOut",
        "totalBooksReturned",
        "totalLoginCount",
        "checkoutHistory"

})
@Getter
@Setter
@NoArgsConstructor
public class UserProfileResponse {

    private Long userId;
    private String name;
    private String email;
    private Integer age;
    private String gender;
    private String dateOfBirth;
    private Boolean active;

    private Long totalBooksCheckedOut;
    private Long totalBooksReturned;
    private Long totalLoginCount;

    private List<Checkout> checkoutHistory;
}
