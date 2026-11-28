package com.coop.service;

import com.coop.common.BizException;
import com.coop.mapper.MemberMapper;
import com.coop.mapper.WarehouseOrderMapper;
import com.coop.pojo.Member;
import com.coop.service.impl.MemberServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * MemberService 单元测试
 */
@ExtendWith(MockitoExtension.class)
class MemberServiceImplTest {

    @Mock
    private MemberMapper memberMapper;

    @Mock
    private WarehouseOrderMapper warehouseOrderMapper;

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private MemberServiceImpl memberService;

    @BeforeEach
    void setUp() {
        memberService = new MemberServiceImpl(passwordEncoder);
        // 通过反射注入 mock
        try {
            java.lang.reflect.Field memberMapperField = MemberServiceImpl.class.getDeclaredField("memberMapper");
            memberMapperField.setAccessible(true);
            memberMapperField.set(memberService, memberMapper);

            java.lang.reflect.Field orderMapperField = MemberServiceImpl.class.getDeclaredField("warehouseOrderMapper");
            orderMapperField.setAccessible(true);
            orderMapperField.set(memberService, warehouseOrderMapper);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void findById_WhenExists_ShouldReturnMember() {
        Member member = new Member();
        member.setId(1);
        member.setName("管理员");
        when(memberMapper.findById(1)).thenReturn(member);

        Member result = memberService.findById(1);
        assertNotNull(result);
        assertEquals("管理员", result.getName());
    }

    @Test
    void findById_WhenNotExists_ShouldThrowException() {
        when(memberMapper.findById(999)).thenReturn(null);
        assertThrows(BizException.class, () -> memberService.findById(999));
    }

    @Test
    void insert_WithPassword_ShouldEncodePassword() {
        Member member = new Member();
        member.setName("测试");
        member.setPassword("123456");

        memberService.insert(member);

        // 密码应被 BCrypt 加密（不再是明文）
        assertNotEquals("123456", member.getPassword());
        assertTrue(member.getPassword().startsWith("$2a$"));
        verify(memberMapper).insert(member);
    }

    @Test
    void insert_WithoutPassword_ShouldNotEncode() {
        Member member = new Member();
        member.setName("测试");
        member.setPassword("");

        memberService.insert(member);
        verify(memberMapper).insert(member);
    }

    @Test
    void update_WithNewPassword_ShouldEncodePassword() {
        Member existing = new Member();
        existing.setId(1);
        existing.setName("旧名字");
        when(memberMapper.findById(1)).thenReturn(existing);

        Member update = new Member();
        update.setId(1);
        update.setName("新名字");
        update.setPassword("newpass");

        memberService.update(update);
        assertNotEquals("newpass", update.getPassword());
        assertTrue(update.getPassword().startsWith("$2a$"));
        verify(memberMapper).update(update);
    }

    @Test
    void update_WithoutPassword_ShouldSetPasswordToNull() {
        Member existing = new Member();
        existing.setId(1);
        when(memberMapper.findById(1)).thenReturn(existing);

        Member update = new Member();
        update.setId(1);
        update.setName("新名字");
        update.setPassword("");

        memberService.update(update);
        assertNull(update.getPassword());
        verify(memberMapper).update(update);
    }

    @Test
    void delete_WhenHasOrders_ShouldThrowException() {
        Member existing = new Member();
        existing.setId(1);
        when(memberMapper.findById(1)).thenReturn(existing);
        when(warehouseOrderMapper.countByMember(1)).thenReturn(5);

        assertThrows(BizException.class, () -> memberService.delete(1));
        verify(memberMapper, never()).delete(1);
    }

    @Test
    void delete_WhenNoOrders_ShouldDelete() {
        Member existing = new Member();
        existing.setId(1);
        when(memberMapper.findById(1)).thenReturn(existing);
        when(warehouseOrderMapper.countByMember(1)).thenReturn(0);

        memberService.delete(1);
        verify(memberMapper).delete(1);
    }
}
