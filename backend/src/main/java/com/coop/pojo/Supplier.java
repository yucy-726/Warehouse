package com.coop.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;

/**
 * 供应商
 */
public class Supplier {
    private Integer id;
    @NotBlank(message = "供应商名称不能为空")
    @Size(min = 1, max = 100, message = "供应商名称长度为1-100个字符")
    private String name;
    @Size(max = 50, message = "联系人长度不能超过50个字符")
    private String contact;
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String phone;
    @Size(max = 200, message = "地址长度不能超过200个字符")
    private String address;
    @Size(max = 10, message = "信用等级长度不能超过10个字符")
    private String creditLevel;
    @Size(max = 20, message = "合作状态长度不能超过20个字符")
    private String cooperationStatus;
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCreditLevel() { return creditLevel; }
    public void setCreditLevel(String creditLevel) { this.creditLevel = creditLevel; }
    public String getCooperationStatus() { return cooperationStatus; }
    public void setCooperationStatus(String cooperationStatus) { this.cooperationStatus = cooperationStatus; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}
