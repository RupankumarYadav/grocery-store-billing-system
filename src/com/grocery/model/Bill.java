package com.grocery.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A customer bill. Holds the list of cart items and the bill totals. */
public class Bill {
    private int billId;
    private LocalDateTime billDate = LocalDateTime.now();
    private String customerName;
    private String customerPhone;
    private double discountPercent;
    private int cashierId;
    private final List<CartItem> items = new ArrayList<>();

    public double getSubtotal() {
        return items.stream().mapToDouble(CartItem::getAmount).sum();
    }
    public double getGstAmount() {
        return items.stream().mapToDouble(CartItem::getGstAmount).sum();
    }
    public double getDiscountAmount() {
        return (getSubtotal() + getGstAmount()) * discountPercent / 100.0;
    }
    public double getGrandTotal() {
        return Math.round(getSubtotal() + getGstAmount() - getDiscountAmount());
    }

    public int getBillId()                    { return billId; }
    public void setBillId(int billId)         { this.billId = billId; }
    public LocalDateTime getBillDate()        { return billDate; }
    public void setBillDate(LocalDateTime d)  { this.billDate = d; }
    public String getCustomerName()           { return customerName; }
    public void setCustomerName(String n)     { this.customerName = n; }
    public String getCustomerPhone()          { return customerPhone; }
    public void setCustomerPhone(String p)    { this.customerPhone = p; }
    public double getDiscountPercent()        { return discountPercent; }
    public void setDiscountPercent(double d)  { this.discountPercent = d; }
    public int getCashierId()                 { return cashierId; }
    public void setCashierId(int id)          { this.cashierId = id; }
    public List<CartItem> getItems()          { return items; }
}
