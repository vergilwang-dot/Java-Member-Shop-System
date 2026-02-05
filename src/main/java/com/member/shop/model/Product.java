package com.member.shop.model;

import java.math.BigDecimal;

public class Product {
	private Integer id;
    private String name;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private String description;
    
	public Product() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	public Product(String name, String category, BigDecimal price, Integer stock, String description) {
		super();
		this.name = name;
		this.category = category;
		this.price = price;
		this.stock = stock;
		this.description = description;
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
	public String getCategory() {
		return category;
	}
	public void setCategory(String category) {
		this.category = category;
	}
	public BigDecimal getPrice() {
		return price;
	}
	public void setPrice(BigDecimal price) {
		this.price = price;
	}
	public Integer getStock() {
		return stock;
	}
	public void setStock(Integer stock) {
		this.stock = stock;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
    
    

}
