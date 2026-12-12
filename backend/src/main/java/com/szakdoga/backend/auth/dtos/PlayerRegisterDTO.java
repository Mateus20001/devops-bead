package com.szakdoga.backend.auth.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PlayerRegisterDTO {

    private String firstName;
    private String lastName;
    private String username;
    private String password;

}
