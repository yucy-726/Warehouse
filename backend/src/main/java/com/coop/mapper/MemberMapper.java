package com.coop.mapper;

import com.coop.pojo.Member;

import java.util.List;

public interface MemberMapper {
    Member findById(Integer id);
    Member findByUsername(String username);
    List<Member> findAll();
    void insert(Member member);
    void update(Member member);
    void delete(Integer id);
}
