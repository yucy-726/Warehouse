package com.coop.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 库存盘点单
 */
public class StockCheck {
    private Integer id;
    @Size(max = 30, message = "盘点单号长度不能超过30个字符")
    private String checkNo;
    private Integer memberId;
    private String status;
    private BigDecimal totalDiff;
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date checkDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    // 关联
    private String memberName;
    private List<StockCheckItem> items;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCheckNo() { return checkNo; }
    public void setCheckNo(String checkNo) { this.checkNo = checkNo; }
    public Integer getMemberId() { return memberId; }
    public void setMemberId(Integer memberId) { this.memberId = memberId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalDiff() { return totalDiff; }
    public void setTotalDiff(BigDecimal totalDiff) { this.totalDiff = totalDiff; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCheckDate() { return checkDate; }
    public void setCheckDate(Date checkDate) { this.checkDate = checkDate; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    public List<StockCheckItem> getItems() { return items; }
    public void setItems(List<StockCheckItem> items) { this.items = items; }
}
