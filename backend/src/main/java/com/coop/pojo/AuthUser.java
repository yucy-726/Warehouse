package com.coop.pojo;

/**
 * 返回给前端的用户信息（不含密码）
 */
public class AuthUser {

    private Integer id;
    private String name;
    private String username;
    private String role;

    public AuthUser() {}

    public AuthUser(Integer id, String name, String username, String role) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.role = role;
    }

    public static AuthUser from(Member member) {
        return new AuthUser(member.getId(), member.getName(), member.getUsername(), member.getRole());
    }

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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
