package com.hengthay.ecommercebackendspring.profiles;

import com.hengthay.ecommercebackendspring.users.UserDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileDto {
    private Long id;
    private String fullName;
    private String phoneNumber;
    private String avatarUrl;
    private UserDto user;
    private Boolean active;
}
