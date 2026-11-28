package com.coop.controller;

import com.coop.common.BizException;
import com.coop.common.Result;
import com.coop.mapper.MemberMapper;
import com.coop.pojo.AuthUser;
import com.coop.pojo.LoginRequest;
import com.coop.pojo.LoginResponse;
import com.coop.pojo.Member;
import com.coop.pojo.RefreshRequest;
import com.coop.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * AuthController 单元测试
 */
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private MemberMapper memberMapper;

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private AuthController authController;

    @BeforeEach
    void setUp() {
        authController = new AuthController(authenticationManager, jwtTokenProvider, memberMapper, passwordEncoder);
    }

    @Test
    void login_WithValidCredentials_ShouldReturnTokens() {
        Member member = new Member();
        member.setId(1);
        member.setUsername("admin");
        member.setPassword(passwordEncoder.encode("Admin@2026"));
        member.setRole("ADMIN");
        member.setName("系统管理员");

        when(memberMapper.findByUsername("admin")).thenReturn(member);
        when(jwtTokenProvider.generateAccessToken(1, "admin", "ADMIN")).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(1, "admin", "ADMIN")).thenReturn("refresh-token");

        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("Admin@2026");

        Result<LoginResponse> result = authController.login(request);

        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals("access-token", result.getData().getAccessToken());
        assertEquals("refresh-token", result.getData().getRefreshToken());
        assertEquals("admin", result.getData().getUser().getUsername());
    }

    @Test
    void login_WithInvalidPassword_ShouldThrowException() {
        Member member = new Member();
        member.setId(1);
        member.setUsername("admin");
        member.setPassword(passwordEncoder.encode("Admin@2026"));

        when(memberMapper.findByUsername("admin")).thenReturn(member);

        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("wrong");

        assertThrows(BizException.class, () -> authController.login(request));
    }

    @Test
    void login_WithNonExistentUser_ShouldThrowException() {
        when(memberMapper.findByUsername("nobody")).thenReturn(null);

        LoginRequest request = new LoginRequest();
        request.setUsername("nobody");
        request.setPassword("123456");

        assertThrows(BizException.class, () -> authController.login(request));
    }

    @Test
    void refresh_WithValidRefreshToken_ShouldReturnNewTokens() {
        when(jwtTokenProvider.validateToken("refresh-token")).thenReturn(true);
        when(jwtTokenProvider.isRefreshToken("refresh-token")).thenReturn(true);
        when(jwtTokenProvider.getUserId("refresh-token")).thenReturn(3);

        Member member = new Member();
        member.setId(3);
        member.setUsername("CK");
        member.setRole("MANAGER");
        when(memberMapper.findById(3)).thenReturn(member);

        when(jwtTokenProvider.generateAccessToken(3, "CK", "MANAGER")).thenReturn("new-access");
        when(jwtTokenProvider.generateRefreshToken(3, "CK", "MANAGER")).thenReturn("new-refresh");

        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken("refresh-token");

        Result<LoginResponse> result = authController.refresh(request);

        assertEquals(200, result.getCode());
        assertEquals("new-access", result.getData().getAccessToken());
        assertEquals("new-refresh", result.getData().getRefreshToken());
    }

    @Test
    void refresh_WithInvalidToken_ShouldThrowException() {
        when(jwtTokenProvider.validateToken("bad-token")).thenReturn(false);

        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken("bad-token");

        assertThrows(BizException.class, () -> authController.refresh(request));
    }

    @Test
    void refresh_WithAccessToken_ShouldThrowException() {
        when(jwtTokenProvider.validateToken("access-token")).thenReturn(true);
        when(jwtTokenProvider.isRefreshToken("access-token")).thenReturn(false);

        RefreshRequest request = new RefreshRequest();
        request.setRefreshToken("access-token");

        assertThrows(BizException.class, () -> authController.refresh(request));
    }

    @Test
    void logout_ShouldReturnSuccess() {
        Result<Void> result = authController.logout();
        assertEquals(200, result.getCode());
    }
}
