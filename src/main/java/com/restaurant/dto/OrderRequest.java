package com.restaurant.dto;

/**
 * Carries a single item-order request from the frontend form.
 */
public class OrderRequest {
    private int tableNumber;
    private Long menuItemId;
    private int quantity;

    public int getTableNumber() { return tableNumber; }
    public void setTableNumber(int tableNumber) { this.tableNumber = tableNumber; }

    public Long getMenuItemId() { return menuItemId; }
    public void setMenuItemId(Long menuItemId) { this.menuItemId = menuItemId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
