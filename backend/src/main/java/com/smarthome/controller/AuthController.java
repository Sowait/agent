package com.smarthome.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smarthome.dto.AuthDtos;
import com.smarthome.entity.User;
import com.smarthome.mapper.UserMapper;
import com.smarthome.service.JwtService;
import com.smarthome.utils.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    // 简易内存验证码存储（生产可用Redis）
    private final Map<String, String> captchaStore = new ConcurrentHashMap<>();

    @PostMapping("/login")
    public ApiResponse<AuthDtos.TokenResponse> login(@Valid @RequestBody AuthDtos.LoginRequest req) {
        // 校验验证码
        String expect = captchaStore.get(req.getCaptchaId());
        if (expect == null || !expect.equalsIgnoreCase(req.getCaptchaCode())) {
            return ApiResponse.fail("验证码错误或已过期");
        }
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        var userDetails = (org.springframework.security.core.userdetails.User) authentication.getPrincipal();
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, userDetails.getUsername()));
        String token = jwtService.generateToken(userDetails);
        AuthDtos.TokenResponse resp = new AuthDtos.TokenResponse();
        resp.setToken(token);
        resp.setUsername(user.getUsername());
        resp.setNickname(user.getNickname());
        resp.setAvatar(user.getAvatar());
        return ApiResponse.success(resp);
    }

    @PostMapping("/register")
    public ApiResponse<String> register(@Valid @RequestBody AuthDtos.RegisterRequest req) {
        User exist = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (exist != null) {
            return ApiResponse.fail("用户名已存在");
        }
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setEmail(req.getEmail());
        user.setNickname(req.getNickname());
        user.setStatus(1);
        userMapper.insert(user);
        return ApiResponse.success("注册成功");
    }

    @GetMapping("/captcha")
    public ApiResponse<Map<String, String>> captcha() {
        // 伪验证码：返回四位随机字母数字
        String id = UUID.randomUUID().toString();
        String code = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        captchaStore.put(id, code);
        return ApiResponse.success(Map.of("captchaId", id, "code", code));
    }
}