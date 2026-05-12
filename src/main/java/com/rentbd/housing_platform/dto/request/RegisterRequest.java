package com.rentbd.housing_platform.dto.request;

import com.rentbd.housing_platform.enums.UserRole;
import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private String phone;
    private UserRole role;
    private String nid;
}