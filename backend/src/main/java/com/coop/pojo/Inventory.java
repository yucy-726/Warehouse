package com.coop.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 库存
 */
public class Inventory {
    private Integer id;
    @NotNull(message = "请选择产品")
    private Integer productId;
    @NotBlank(message = "批次号不能为空")
    @Size(min = 1, max = 30, message = "批次号长度为1-30个字符")
    private String batchNo;
    @NotNull(message = "请输入数量")
    @DecimalMin(value = "0", message = "库存数量不能为负")
    private BigDecimal quantity;
    @Size(max = 50, message = "库位长度不能超过50个字符")
    private String location;
    @Size(max = 20, message = "状态长度不能超过20个字符")
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date produceDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expireDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    // 关联显示
    private String productName;
    private String category;
    private String unit;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getProduceDate() { return produceDate; }
    public void setProduceDate(Date produceDate) { this.produceDate = produceDate; }

    public Date getExpireDate() { return expireDate; }
    public void setExpireDate(Date expireDate) { this.expireDate = expireDate; }

    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }

    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}
