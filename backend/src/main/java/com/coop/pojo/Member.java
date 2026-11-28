package com.coop.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;

/**
 * 合作社成员
 */
public class Member {
    private Integer id;
    @NotBlank(message = "成员姓名不能为空")
    @Size(min = 1, max = 50, message = "成员姓名长度为1-50个字符")
    private String name;
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String phone;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date joinDate;
    @Size(max = 50, message = "作物类型长度不能超过50个字符")
    private String cropType;
    @Size(max = 50, message = "登录账号长度不能超过50个字符")
    private String username;
    @JsonIgnore
    @Size(max = 100, message = "密码长度不能超过100个字符")
    private String password;
    @Size(max = 20, message = "角色长度不能超过20个字符")
    private String role; // ADMIN=系统管理员, MANAGER=仓库经理, OPERATOR=仓储操作员, AUDITOR=财务审计员
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Date getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(Date joinDate) {
        this.joinDate = joinDate;
    }

    public String getCropType() {
        return cropType;
    }

    public void setCropType(String cropType) {
        this.cropType = cropType;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
