package com.shoppe.backend.usermanagement.userDto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
}
