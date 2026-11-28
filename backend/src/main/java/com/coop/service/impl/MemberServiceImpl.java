package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.MemberMapper;
import com.coop.mapper.WarehouseOrderMapper;
import com.coop.pojo.Member;
import com.coop.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemberServiceImpl implements MemberService {

    private final PasswordEncoder passwordEncoder;

    public MemberServiceImpl(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private WarehouseOrderMapper warehouseOrderMapper;

    @Override
    public Member findById(Integer id) {
        Member member = memberMapper.findById(id);
        if (member == null) throw new BizException("成员不存在");
        return member;
    }

    @Override
    public List<Member> findAll() {
        return memberMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(Member member) {
        if (member.getPassword() != null && !member.getPassword().isEmpty()) {
            member.setPassword(passwordEncoder.encode(member.getPassword()));
        }
        memberMapper.insert(member);
    }

    @Override
    @Transactional
    public void update(Member member) {
        if (member.getId() == null) throw new BizException("成员ID不能为空");
        findById(member.getId());
        if (member.getPassword() != null && !member.getPassword().isEmpty()) {
            member.setPassword(passwordEncoder.encode(member.getPassword()));
        } else {
            member.setPassword(null); // 密码为空时不更新密码字段
        }
        memberMapper.update(member);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (id == null) throw new BizException("成员ID不能为空");
        findById(id);
        if (warehouseOrderMapper.countByMember(id) > 0) {
            throw new BizException("该成员已存在出入库单据，无法删除");
        }
        memberMapper.delete(id);
    }
}
