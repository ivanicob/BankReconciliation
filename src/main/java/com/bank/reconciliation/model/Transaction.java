package com.bank.reconciliation.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Transaction {
	
	private final String id;
	private final BigDecimal amount;
	private final String currency;
	
	/**
	 * Constructor
	 * 
	 * @param id
	 * @param amount
	 * @param currency
	 */
	public Transaction(String id, BigDecimal amount, String currency) {
		super();
		this.id = id;
		this.amount = amount;
		this.currency = currency;
	}
	
	/**
	 * Gets the unique identifier for this transaction.
	 * <p>
	 * This ID is used as the primary key for sorting and matching during 
	 * the reconciliation process.
	 * 
	 * @return A {@link String} representing the transaction ID.
	 */
	public String getId() {
		return id;
	}
	
	/**
	 * Gets the amount for this transaction.
	 * 
	 * @return A {@link BigDecimal} representing the amount.
	 */
	public BigDecimal getAmount() {
		return amount;
	}
	
	/**
	 * Gets the currency for this transaction.
	 * 
	 * @return A {@link String} representing the currency.
	 */
	public String getCurrency() {
		return currency;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, currency);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		Transaction other = (Transaction) obj;
		return Objects.equals(id, other.id) && Objects.equals(currency, other.currency);
	}

	@Override
	public String toString() {
		return id + "," + amount + "," + currency;
	}
	
	

}
