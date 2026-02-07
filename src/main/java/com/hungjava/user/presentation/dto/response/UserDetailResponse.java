package com.hungjava.user.presentation.dto.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
public class UserDetailResponse {
    private String username;
    private String fullName;
    private String avatar;
    private String gender;
    private String email;
    private LocalDate birthday;
    private String phoneNumber;
    private List<AddressResponse> addresses;
}
