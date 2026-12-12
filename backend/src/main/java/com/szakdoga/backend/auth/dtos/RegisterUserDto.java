package com.szakdoga.backend.auth.dtos;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class RegisterUserDto {

    @Getter
    @Setter
    private String firstName;
    @Getter
    @Setter
    private String lastName;
    @Getter
    @Setter
    private String name;
    @Getter
    @Setter
    private String password;

    @Setter
    @Getter
    private List<String> roles;

    public RegisterUserDto(String firstName, String lastName, String name, String password, List<String> roles) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.name = name;
        this.password = password;
        this.roles = roles;
    }

}