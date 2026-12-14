package com.restaurant.dto;

import com.restaurant.entity.OrderItem;
import java.util.List;

/**
 * Carries all bill data to the bill view template.
 */
public class BillDto {
    private int tableNumber;
    private String customerName;
    private String customerPhone;
    private List<OrderItem> orderItems;
    private double subtotal;
    private double gst;
    private double total;

    public BillDto(int tableNumber, String customerName, String customerPhone,
                   List<OrderItem> orderItems, double subtotal, double gst, double total) {
        this.tableNumber = tableNumber;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.orderItems = orderItems;
        this.subtotal = subtotal;
        this.gst = gst;
        this.total = total;
    }

    public int getTableNumber() { return tableNumber; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public List<OrderItem> getOrderItems() { return orderItems; }
    public double getSubtotal() { return subtotal; }
    public double getGst() { return gst; }
    public double getTotal() { return total; }
}
