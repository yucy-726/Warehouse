package com.coop.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 库存调拨单
 */
public class StockTransfer {
    private Integer id;
    @Size(max = 30)
    private String transferNo;
    @NotNull(message = "请选择产品")
    private Integer productId;
    private String batchNo;
    private Integer fromLocationId;
    private Integer toLocationId;
    @NotNull(message = "请输入数量")
    @DecimalMin(value = "0.01", message = "数量必须大于0")
    private BigDecimal quantity;
    private String status;
    private Integer memberId;
    @Size(max = 500)
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private String productName;
    private String fromLocationCode;
    private String toLocationCode;
    private String memberName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTransferNo() { return transferNo; }
    public void setTransferNo(String transferNo) { this.transferNo = transferNo; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }
    public Integer getFromLocationId() { return fromLocationId; }
    public void setFromLocationId(Integer fromLocationId) { this.fromLocationId = fromLocationId; }
    public Integer getToLocationId() { return toLocationId; }
    public void setToLocationId(Integer toLocationId) { this.toLocationId = toLocationId; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getMemberId() { return memberId; }
    public void setMemberId(Integer memberId) { this.memberId = memberId; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getFromLocationCode() { return fromLocationCode; }
    public void setFromLocationCode(String fromLocationCode) { this.fromLocationCode = fromLocationCode; }
    public String getToLocationCode() { return toLocationCode; }
    public void setToLocationCode(String toLocationCode) { this.toLocationCode = toLocationCode; }
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
}
