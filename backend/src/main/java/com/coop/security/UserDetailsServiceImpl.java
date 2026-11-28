package com.coop.security;

import com.coop.mapper.MemberMapper;
import com.coop.pojo.Member;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Spring Security 用户详情服务
 * 从数据库加载用户信息用于认证
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final MemberMapper memberMapper;

    public UserDetailsServiceImpl(MemberMapper memberMapper) {
        this.memberMapper = memberMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Member member = memberMapper.findByUsername(username);
        if (member == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        return new User(
                member.getUsername(),
                member.getPassword() == null ? "" : member.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + member.getRole()))
        );
    }
}
