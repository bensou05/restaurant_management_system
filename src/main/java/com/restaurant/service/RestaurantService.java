package com.restaurant.service;

import com.restaurant.dto.BillDto;
import com.restaurant.entity.*;
import com.restaurant.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RestaurantService {

    // ---- preserved constant from original code ----
    private static final double GST_RATE = 0.05;
    private static final int TOTAL_TABLES = 5;

    private final MenuItemRepository menuRepo;
    private final RestaurantTableRepository tableRepo;
    private final OrderItemRepository orderRepo;
    private final BillRecordRepository billRepo;

    public RestaurantService(MenuItemRepository menuRepo,
                             RestaurantTableRepository tableRepo,
                             OrderItemRepository orderRepo,
                             BillRecordRepository billRepo) {
        this.menuRepo = menuRepo;
        this.tableRepo = tableRepo;
        this.orderRepo = orderRepo;
        this.billRepo = billRepo;
    }

    // -------------------------------------------------------
    // Seed data: runs once after the application starts
    // -------------------------------------------------------
    @EventListener(ApplicationReadyEvent.class)
    public void seedData() {
        if (menuRepo.count() == 0) {
            menuRepo.save(new MenuItem("Masala Dosa", 80));
            menuRepo.save(new MenuItem("Idli (2 pcs)", 40));
            menuRepo.save(new MenuItem("Veg Biryani", 150));
            menuRepo.save(new MenuItem("Paneer Butter Masala", 180));
            menuRepo.save(new MenuItem("Chapati (2 pcs)", 30));
            menuRepo.save(new MenuItem("Filter Coffee", 25));
            menuRepo.save(new MenuItem("Gulab Jamun", 50));
        }
        if (tableRepo.count() == 0) {
            for (int i = 1; i <= TOTAL_TABLES; i++) {
                tableRepo.save(new RestaurantTable(i));
            }
        }
    }

    // -------------------------------------------------------
    // Menu operations
    // -------------------------------------------------------
    public List<MenuItem> getAllMenuItems() {
        return menuRepo.findAll();
    }

    public List<MenuItem> getAvailableMenuItems() {
        return menuRepo.findByAvailableTrue();
    }

    public MenuItem addMenuItem(String name, double price) {
        return menuRepo.save(new MenuItem(name, price));
    }

    @Transactional
    public void toggleMenuItemAvailability(Long id) {
        MenuItem item = menuRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found: " + id));
        item.setAvailable(!item.isAvailable());
        menuRepo.save(item);
    }

    @Transactional
    public void deleteMenuItem(Long id) {
        menuRepo.deleteById(id);
    }

    // -------------------------------------------------------
    // Table operations
    // -------------------------------------------------------
    public List<RestaurantTable> getAllTables() {
        return tableRepo.findAll();
    }

    public RestaurantTable getTable(int tableNumber) {
        return tableRepo.findByTableNumber(tableNumber)
                .orElseThrow(() -> new IllegalArgumentException("Table not found: " + tableNumber));
    }

    @Transactional
    public RestaurantTable registerCustomer(int tableNumber, String name, String phone) {
        RestaurantTable table = getTable(tableNumber);
        if (table.isOccupied()) {
            throw new IllegalStateException("Table " + tableNumber + " is already occupied.");
        }
        table.setCustomerName(name);
        table.setCustomerPhone(phone);
        table.setOccupied(true);
        return tableRepo.save(table);
    }

    // -------------------------------------------------------
    // Order operations  (business logic preserved from original)
    // -------------------------------------------------------
    @Transactional
    public void addOrder(int tableNumber, Long menuItemId, int quantity) {
        RestaurantTable table = getTable(tableNumber);
        if (!table.isOccupied()) {
            throw new IllegalStateException("No customer seated at table " + tableNumber + ". Register a customer first.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        MenuItem item = menuRepo.findById(menuItemId)
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found: " + menuItemId));

        // If the same item already ordered for this table, add to quantity (matches original logic)
        Optional<OrderItem> existing = orderRepo.findByTableAndMenuItem_Id(table, menuItemId);
        if (existing.isPresent()) {
            existing.get().addQuantity(quantity);
            orderRepo.save(existing.get());
        } else {
            orderRepo.save(new OrderItem(table, item, quantity));
        }
    }

    public List<OrderItem> getOrdersForTable(int tableNumber) {
        RestaurantTable table = getTable(tableNumber);
        return orderRepo.findByTable(table);
    }

    // -------------------------------------------------------
    // Billing  (business logic preserved from original)
    // -------------------------------------------------------
    @Transactional
    public BillDto generateBill(int tableNumber) {
        RestaurantTable table = getTable(tableNumber);
        if (!table.isOccupied()) {
            throw new IllegalStateException("No customer at table " + tableNumber + ".");
        }
        List<OrderItem> items = orderRepo.findByTable(table);
        if (items.isEmpty()) {
            throw new IllegalStateException("No orders placed for table " + tableNumber + ".");
        }

        double subtotal = items.stream().mapToDouble(OrderItem::getAmount).sum();
        double gst = subtotal * GST_RATE;
        double total = subtotal + gst;

        // Persist bill record for history
        BillRecord record = new BillRecord();
        record.setTableNumber(tableNumber);
        record.setCustomerName(table.getCustomerName());
        record.setCustomerPhone(table.getCustomerPhone());
        record.setSubtotal(subtotal);
        record.setGst(gst);
        record.setTotal(total);
        record.setBilledAt(LocalDateTime.now());
        record.setItemsSummary(
            items.stream()
                 .map(o -> o.getMenuItem().getName() + " x" + o.getQuantity())
                 .collect(Collectors.joining(", "))
        );
        billRepo.save(record);

        BillDto dto = new BillDto(tableNumber, table.getCustomerName(),
                table.getCustomerPhone(), items, subtotal, gst, total);

        // Clear table after billing (matches original table.clear())
        orderRepo.deleteByTable(table);
        table.setOccupied(false);
        table.setCustomerName(null);
        table.setCustomerPhone(null);
        tableRepo.save(table);

        return dto;
    }

    // -------------------------------------------------------
    // Bill history
    // -------------------------------------------------------
    public List<BillRecord> getBillHistory() {
        return billRepo.findAllByOrderByBilledAtDesc();
    }
}
