package com.coop.pojo;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 盘点明细
 */
public class StockCheckItem {
    private Integer id;
    @NotNull(message = "缺少盘点单ID")
    private Integer checkId;
    @NotNull(message = "缺少库存记录ID")
    private Integer inventoryId;
    private Integer productId;
    private String batchNo;
    @NotNull(message = "账面数量不能为空")
    private BigDecimal bookQty;
    @NotNull(message = "实盘数量不能为空")
    private BigDecimal actualQty;
    private BigDecimal diffQty;
    private String remark;

    // 关联
    private String productName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getCheckId() { return checkId; }
    public void setCheckId(Integer checkId) { this.checkId = checkId; }
    public Integer getInventoryId() { return inventoryId; }
    public void setInventoryId(Integer inventoryId) { this.inventoryId = inventoryId; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }
    public BigDecimal getBookQty() { return bookQty; }
    public void setBookQty(BigDecimal bookQty) { this.bookQty = bookQty; }
    public BigDecimal getActualQty() { return actualQty; }
    public void setActualQty(BigDecimal actualQty) { this.actualQty = actualQty; }
    public BigDecimal getDiffQty() { return diffQty; }
    public void setDiffQty(BigDecimal diffQty) { this.diffQty = diffQty; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
}
