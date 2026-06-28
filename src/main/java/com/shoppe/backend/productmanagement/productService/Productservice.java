package com.shoppe.backend.productmanagement.productService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.shoppe.backend.entity.Shop;
import com.shoppe.backend.entity.User;
import com.shoppe.backend.productmanagement.productDto.ShopRegisterRequest;
import com.shoppe.backend.productmanagement.productRepository.ShopRepository;
import com.shoppe.backend.security.CustomUserDetails;
import com.shoppe.backend.uploadCloud.CloudinaryService;
import com.shoppe.backend.usermanagement.userRepository.UserRepository;

@Service
public class Productservice {
    @Autowired
    private ShopRepository shopRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    public Shop registerShop(ShopRegisterRequest request, CustomUserDetails userDetails) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new RuntimeException("Tên Shop không được để trống");
        }
        if (request.getName().length() > 100) {
            throw new RuntimeException("Tên Shop không được vượt quá 100 ký tự");
        }
        User owner = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin người dùng"));
        if (shopRepository.findByOwnerId(owner.getId()).isPresent()) {
            throw new RuntimeException("Tài khoản của bạn đã được liên kết với một Shop khác");
        }
        String avatarUrl = null;
        if (request.getAvatar() != null && !request.getAvatar().isEmpty()) {
            try {
                avatarUrl = cloudinaryService.uploadWithFolder(request.getAvatar(), "avatar");
            } catch (Exception e) {
                throw new RuntimeException("Lỗi khi upload ảnh đại diện: " + e.getMessage());
            }
        }
        String coverUrl = null;
        if (request.getCover() != null && !request.getCover().isEmpty()) {
            try {
                coverUrl = cloudinaryService.uploadWithFolder(request.getCover(), "cover");
            } catch (Exception e) {
                throw new RuntimeException("Lỗi khi upload ảnh bìa: " + e.getMessage());
            }
        }
        Shop shop = new Shop();
        shop.setOwner(owner);
        shop.setName(request.getName().trim());
        shop.setDescription(request.getDescription());
        shop.setAvatarUrl(avatarUrl);
        shop.setCoverUrl(coverUrl);
        return shopRepository.save(shop);
    }
}
