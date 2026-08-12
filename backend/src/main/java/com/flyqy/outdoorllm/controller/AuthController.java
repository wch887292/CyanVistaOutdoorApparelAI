package com.flyqy.outdoorllm.controller;

import com.flyqy.outdoorllm.dto.ApiResponse;
import com.flyqy.outdoorllm.security.AuthResponse;
import com.flyqy.outdoorllm.security.AppUserDetailsService;
import com.flyqy.outdoorllm.security.JwtUtil;
import com.flyqy.outdoorllm.security.LoginRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AppUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@RequestBody LoginRequest req) {
        UserDetails ud;
        try {
            ud = userDetailsService.loadUserByUsername(req.getUsername());
        } catch (Exception e) {
            return ApiResponse.error(401, "用户名或密码错误");
        }
        if (req.getPassword() == null || !passwordEncoder.matches(req.getPassword(), ud.getPassword())) {
            return ApiResponse.error(401, "用户名或密码错误");
        }
        String token = jwtUtil.generate(ud.getUsername());
        AuthResponse resp = new AuthResponse(
                ud.getUsername(), token, 720L * 60, "ROLE_ADMIN");
        return ApiResponse.success(resp);
    }
}
