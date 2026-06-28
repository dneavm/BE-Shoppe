package com.shoppe.backend.usermanagement.userService;

import com.shoppe.backend.entity.User;
import com.shoppe.backend.usermanagement.userDto.RegisterRequest;
import com.shoppe.backend.usermanagement.userRepository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shoppe.backend.security.JwtUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class Userservice {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Map<String, Object> login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsernameOrEmailOrPhone(username, username, username);

        if (userOpt.isEmpty()) {
            throw new RuntimeException("Tài khoản không tồn tại");
        }

        User user = userOpt.get();

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("Mật khẩu không chính xác");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        return result;

    }

    public void register(RegisterRequest registerRequest) {
        Optional<User> userOpt = userRepository.findByUsername(registerRequest.getUsername());

        if (userOpt.isPresent()) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại");
        }

        Optional<User> userOpt1 = userRepository.findByEmail(registerRequest.getEmail());
        if (userOpt1.isPresent()) {
            throw new RuntimeException("Email đã tồn tại");
        }

        Optional<User> userOpt2 = userRepository.findByPhone(registerRequest.getPhone());
        if (userOpt2.isPresent()) {
            throw new RuntimeException("Số điện thoại đã tồn tại");
        }

        String hashedPassword = passwordEncoder.encode(registerRequest.getPassword());
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPhone(registerRequest.getPhone());
        user.setPasswordHash(hashedPassword);
        user.setFullName(registerRequest.getFullname());
        userRepository.save(user);

    }

}
