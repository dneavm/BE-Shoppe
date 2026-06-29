package com.shoppe.backend.productmanagement.productController;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.shoppe.backend.entity.Shop;
import com.shoppe.backend.productmanagement.productDto.ShopRegisterRequest;
import com.shoppe.backend.productmanagement.productService.Productservice;
import com.shoppe.backend.security.CustomUserDetails;

@RestController
@RequestMapping("/api")
public class Productcontroller {

    @Autowired
    private Productservice productService;

    @PostMapping("/register/shop")
    public ResponseEntity<?> registerShop(
            @ModelAttribute ShopRegisterRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        try {
            if (userDetails == null) {
                return ResponseEntity.status(401).body(Map.of("message", "Vui lòng đăng nhập trước khi đăng ký Shop"));
            }
            Shop shop = productService.registerShop(request, userDetails);
            return ResponseEntity.ok(Map.of(
                    "message", "Đăng ký Shop thành công",
                    "id", shop.getId(),
                    "name", shop.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

}
