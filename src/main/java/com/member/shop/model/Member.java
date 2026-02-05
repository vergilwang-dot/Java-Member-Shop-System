package com.member.shop.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Member {
    private Integer id;
    private String username;
    private String password;
    private String email;
    private MemberLevel level;
    private BigDecimal balance;
    private Timestamp createdAt;
    
    // 權限檢查邏輯：判斷目前會員是否為管理員
    public boolean isAdmin() {
    		if (this.level == null) return false;
        return "ADMIN".equalsIgnoreCase(this.level.name());
    }
    
    public Member() {
		super();
		// TODO Auto-generated constructor stub
	}
    
    	public Member(String username, String password, String email, MemberLevel level, BigDecimal balance,
			Timestamp createdAt) {
		super();
		this.username = username;
		this.password = password;
		this.email = email;
		this.level = level;
		this.balance = balance;
		this.createdAt = createdAt;
	}
    	    	
    		public Integer getId() {
			return id;
		}

		public void setId(Integer id) {
			this.id = id;
		}

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public String getPassword() {
			return password;
		}

		public void setPassword(String password) {
			this.password = password;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

		public MemberLevel getLevel() {
			return level;
		}

		public void setLevel(MemberLevel level) {
			this.level = level;
		}

		public BigDecimal getBalance() {
			return balance;
		}

		public void setBalance(BigDecimal balance) {
			this.balance = balance;
		}

		public Timestamp getCreatedAt() {
			return createdAt;
		}

		public void setCreatedAt(Timestamp createdAt) {
			this.createdAt = createdAt;
		}

	@Override
    public String toString() {
        return "Member [id=" + id + ", username=" + username + ", level=" + level + ", balance=" + balance + "]";
    }
}