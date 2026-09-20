package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.Member;
import com.coop.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 合作社成员管理
 */
@RestController
@RequestMapping("/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @GetMapping("/findById/{id}")
    public Result<Member> findById(@PathVariable Integer id) {
        return Result.success(memberService.findById(id));
    }

    @GetMapping("/findAll")
    public Result<List<Member>> findAll() {
        return Result.success(memberService.findAll());
    }

    @PostMapping("/insert")
    public Result<Void> insert(@Valid @RequestBody Member member) {
        memberService.insert(member);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody Member member) {
        memberService.update(member);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        memberService.delete(id);
        return Result.success();
    }
}
