package com.hcs.patientService.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * User DTO from UserService (for Feign Client)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {
    private UUID id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private LocalDateTime dateOfBirth;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private Boolean isActive;
    private Boolean isEmailVerified;
    private List<String> roles;
    private LocalDateTime createdAt;
}

