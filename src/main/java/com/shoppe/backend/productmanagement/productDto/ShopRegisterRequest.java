package com.shoppe.backend.productmanagement.productDto;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class ShopRegisterRequest {
    private String name;
    private String description;
    private MultipartFile avatar;
    private MultipartFile cover;
}
