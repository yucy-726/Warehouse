package com.coop.service;

import com.coop.pojo.Member;

import java.util.List;

public interface MemberService {
    Member findById(Integer id);
    List<Member> findAll();
    void insert(Member member);
    void update(Member member);
    void delete(Integer id);
}
