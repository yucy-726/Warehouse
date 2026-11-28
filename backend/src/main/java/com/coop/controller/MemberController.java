package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.Member;
import com.coop.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 合作社成员管理
 * 权限：查询→全部角色；增删改→仅系统管理员(ADMIN)
 */
@RestController
@RequestMapping("/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<Member> findById(@PathVariable Integer id) {
        return Result.success(memberService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<Member>> findAll() {
        return Result.success(memberService.findAll());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> insert(@Valid @RequestBody Member member) {
        memberService.insert(member);
        return Result.success();
    }

    @PutMapping("/update")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@Valid @RequestBody Member member) {
        memberService.update(member);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Integer id) {
        memberService.delete(id);
        return Result.success();
    }
}
