package org.daniil3006.apigateway.dto;

import lombok.Value;

import java.time.LocalDate;

@Value
public class RegisterDto {
    String username;
    String password;
    String name;
    LocalDate birthDate;
}
