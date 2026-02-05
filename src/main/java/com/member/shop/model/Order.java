package com.member.shop.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

public class Order {
	private Integer id;
    private Integer memberId;
    private BigDecimal totalPrice;
    private Timestamp createdAt;
    private List<OrderItem> items;
	
    public Order() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Order(Integer memberId, BigDecimal totalPrice, Timestamp createdAt, List<OrderItem> items) {
		super();
		this.memberId = memberId;
		this.totalPrice = totalPrice;
		this.createdAt = createdAt;
		this.items = items;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public Integer getMemberId() {
		return memberId;
	}

	public void setMemberId(Integer memberId) {
		this.memberId = memberId;
	}

	public BigDecimal getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(BigDecimal totalPrice) {
		this.totalPrice = totalPrice;
	}

	public Timestamp getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Timestamp createdAt) {
		this.createdAt = createdAt;
	}

	public List<OrderItem> getItems() {
		return items;
	}

	public void setItems(List<OrderItem> items) {
		this.items = items;
	}
    	    

}
