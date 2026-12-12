package com.szakdoga.backend.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class UserShowDTO {
    private String firstName;
    private String lastName;
    private String name;

    public UserShowDTO(String firstName, String lastName, String name) {

        this.firstName = firstName;
        this.lastName = lastName;
        this.name = name;

    }
}
