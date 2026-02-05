package com.member.shop.model;

import java.math.BigDecimal;

public class OrderItem {
	private Integer id;
    private Integer orderId;
    private Integer productId;
    private Integer quantity;
    private BigDecimal priceAtTime;
    
	public OrderItem() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	public OrderItem(Integer orderId, Integer productId, Integer quantity, BigDecimal priceAtTime) {
		super();
		this.orderId = orderId;
		this.productId = productId;
		this.quantity = quantity;
		this.priceAtTime = priceAtTime;
	}

	public Integer getId() {
		return id;
	}
	public void setId(Integer id) {
		this.id = id;
	}
	public Integer getOrderId() {
		return orderId;
	}
	public void setOrderId(Integer orderId) {
		this.orderId = orderId;
	}
	public Integer getProductId() {
		return productId;
	}
	public void setProductId(Integer productId) {
		this.productId = productId;
	}
	public Integer getQuantity() {
		return quantity;
	}
	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}
	public BigDecimal getPriceAtTime() {
		return priceAtTime;
	}
	public void setPriceAtTime(BigDecimal priceAtTime) {
		this.priceAtTime = priceAtTime;
	}
    
    
}
