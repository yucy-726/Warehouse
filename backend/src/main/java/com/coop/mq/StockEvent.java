package com.coop.mq;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 库存事件消息体：出入库单据完成后投递，消费者异步处理预警检查
 */
public class StockEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer orderId;
    private String orderNo;
    /** IN=入库 / OUT=出库 */
    private String type;
    private Integer productId;
    private String batchNo;
    private BigDecimal quantity;
    private Date eventTime;

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public Date getEventTime() { return eventTime; }
    public void setEventTime(Date eventTime) { this.eventTime = eventTime; }
}
