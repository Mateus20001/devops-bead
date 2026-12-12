package com.szakdoga.backend.auth.dtos;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserListingDTO {
    private String firstName;
    private String lastName;
    private String username;
    public UserListingDTO( String firstName, String lastName, String name) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = name;
    }
}
