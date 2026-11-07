package com.peoplemanager.peopleapi.dto.contacts;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonDTO {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 120, message = "Name must be between 3 and 120 characters")
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Size(min = 3, max = 120, message = "Name must be between 3 and 120 characters")
    private String email;

    @Size(max = 30, message = "Phone must be at most 30 characters")
    @Pattern(regexp = "^[0-9]{10,11}$", message = "Phone must have 10 or 11 digits")
    private String phone;
}