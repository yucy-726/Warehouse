package com.coop.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 出入库单据
 */
public class WarehouseOrder {
    private Integer id;
    @Size(max = 30, message = "单据号长度不能超过30个字符")
    private String orderNo;
    @NotBlank(message = "请选择单据类型")
    @Size(max = 10, message = "单据类型长度不能超过10个字符")
    private String type;
    private Integer memberId;
    private Integer customerId;
    @NotNull(message = "请选择产品")
    private Integer productId;
    @Size(max = 30, message = "批次号长度不能超过30个字符")
    private String batchNo;
    @NotNull(message = "请输入数量")
    @DecimalMin(value = "0.01", message = "数量必须大于0")
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    @Size(max = 20, message = "状态长度不能超过20个字符")
    private String status;
    @Size(max = 50, message = "库位长度不能超过50个字符")
    private String location;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date produceDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expireDate;
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    // 关联显示字段
    private String memberName;
    private String customerName;
    private String productName;
    private String unit;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Integer getMemberId() { return memberId; }
    public void setMemberId(Integer memberId) { this.memberId = memberId; }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Date getProduceDate() { return produceDate; }
    public void setProduceDate(Date produceDate) { this.produceDate = produceDate; }

    public Date getExpireDate() { return expireDate; }
    public void setExpireDate(Date expireDate) { this.expireDate = expireDate; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}
