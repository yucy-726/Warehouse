package com.coop.controller;

import com.coop.common.BizException;
import com.coop.common.Result;
import com.coop.mapper.MemberMapper;
import com.coop.pojo.*;
import com.coop.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证接口：登录、刷新 Token、获取当前用户
 */
@RestController
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final MemberMapper memberMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtTokenProvider jwtTokenProvider,
                          MemberMapper memberMapper,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.memberMapper = memberMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /** API 欢迎页 */
    @GetMapping("/")
    public Result<String> index() {
        return Result.success("🌾 合作社农产品仓储管理系统 API 服务运行中 | 请通过前端页面访问：http://localhost:5173");
    }

    /** 登录 */
    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Member member = memberMapper.findByUsername(request.getUsername());
        if (member == null || !passwordEncoder.matches(request.getPassword(), member.getPassword())) {
            throw new BizException("用户名或密码错误");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(
                member.getId(), member.getUsername(), member.getRole());
        String refreshToken = jwtTokenProvider.generateRefreshToken(
                member.getId(), member.getUsername(), member.getRole());

        return Result.success(new LoginResponse(accessToken, refreshToken, AuthUser.from(member)));
    }

    /** 刷新 Token */
    @PostMapping("/auth/refresh")
    public Result<LoginResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        String token = request.getRefreshToken();
        if (!jwtTokenProvider.validateToken(token) || !jwtTokenProvider.isRefreshToken(token)) {
            throw new BizException("refreshToken 无效或已过期，请重新登录");
        }

        Integer userId = jwtTokenProvider.getUserId(token);
        Member member = memberMapper.findById(userId);
        if (member == null) {
            throw new BizException("用户不存在");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(
                member.getId(), member.getUsername(), member.getRole());
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(
                member.getId(), member.getUsername(), member.getRole());

        return Result.success(new LoginResponse(accessToken, newRefreshToken, AuthUser.from(member)));
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/auth/me")
    public Result<AuthUser> me() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof Integer) {
            Member member = memberMapper.findById((Integer) principal);
            if (member == null) throw new BizException("用户不存在");
            return Result.success(AuthUser.from(member));
        }
        throw new BizException("未登录");
    }

    /** 退出登录（前端清除 Token 即可，服务端无需额外操作） */
    @PostMapping("/auth/logout")
    public Result<Void> logout() {
        SecurityContextHolder.clearContext();
        return Result.success();
    }
}
