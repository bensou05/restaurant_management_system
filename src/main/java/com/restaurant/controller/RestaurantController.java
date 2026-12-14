package com.restaurant.controller;

import com.restaurant.dto.BillDto;
import com.restaurant.dto.OrderRequest;
import com.restaurant.entity.MenuItem;
import com.restaurant.entity.RestaurantTable;
import com.restaurant.service.RestaurantService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class RestaurantController {

    private final RestaurantService service;

    public RestaurantController(RestaurantService service) {
        this.service = service;
    }

    // -------------------------------------------------------
    // Dashboard
    // -------------------------------------------------------
    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("tables", service.getAllTables());
        model.addAttribute("menuCount", service.getAllMenuItems().size());
        model.addAttribute("billCount", service.getBillHistory().size());
        return "dashboard";
    }

    // -------------------------------------------------------
    // Menu
    // -------------------------------------------------------
    @GetMapping("/menu")
    public String viewMenu(Model model) {
        model.addAttribute("menuItems", service.getAllMenuItems());
        return "menu";
    }

    @PostMapping("/menu/add")
    public String addMenuItem(@RequestParam String name,
                              @RequestParam double price,
                              RedirectAttributes ra) {
        try {
            if (name == null || name.trim().isEmpty()) {
                ra.addFlashAttribute("error", "Item name cannot be empty.");
                return "redirect:/menu";
            }
            if (price <= 0) {
                ra.addFlashAttribute("error", "Price must be greater than 0.");
                return "redirect:/menu";
            }
            service.addMenuItem(name.trim(), price);
            ra.addFlashAttribute("success", "\"" + name.trim() + "\" added to the menu.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/menu";
    }

    @PostMapping("/menu/toggle/{id}")
    public String toggleMenuItem(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.toggleMenuItemAvailability(id);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/menu";
    }

    @PostMapping("/menu/delete/{id}")
    public String deleteMenuItem(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.deleteMenuItem(id);
            ra.addFlashAttribute("success", "Menu item deleted.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/menu";
    }

    // -------------------------------------------------------
    // Tables
    // -------------------------------------------------------
    @GetMapping("/tables")
    public String viewTables(Model model) {
        model.addAttribute("tables", service.getAllTables());
        return "tables";
    }

    @PostMapping("/tables/register")
    public String registerCustomer(@RequestParam int tableNumber,
                                   @RequestParam String customerName,
                                   @RequestParam String customerPhone,
                                   RedirectAttributes ra) {
        try {
            if (customerName == null || customerName.trim().isEmpty()) {
                ra.addFlashAttribute("error", "Customer name cannot be empty.");
                return "redirect:/tables";
            }
            service.registerCustomer(tableNumber, customerName.trim(), customerPhone.trim());
            ra.addFlashAttribute("success",
                    customerName.trim() + " seated at Table " + tableNumber + ".");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tables";
    }

    // -------------------------------------------------------
    // Orders
    // -------------------------------------------------------
    @GetMapping("/orders")
    public String orderPage(Model model,
                            @RequestParam(required = false) Integer table) {
        model.addAttribute("tables", service.getAllTables());
        model.addAttribute("menuItems", service.getAvailableMenuItems());
        model.addAttribute("selectedTable", table);

        if (table != null) {
            try {
                List<?> orders = service.getOrdersForTable(table);
                model.addAttribute("currentOrders", orders);
                model.addAttribute("tableInfo", service.getTable(table));
            } catch (Exception e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "orders";
    }

    @PostMapping("/orders/add")
    public String addOrder(@RequestParam int tableNumber,
                           @RequestParam Long menuItemId,
                           @RequestParam int quantity,
                           RedirectAttributes ra) {
        try {
            service.addOrder(tableNumber, menuItemId, quantity);
            ra.addFlashAttribute("success", "Order added to Table " + tableNumber + ".");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders?table=" + tableNumber;
    }

    // -------------------------------------------------------
    // Billing
    // -------------------------------------------------------
    @GetMapping("/bill")
    public String billPage(Model model) {
        model.addAttribute("tables", service.getAllTables());
        return "bill";
    }

    @PostMapping("/bill/generate")
    public String generateBill(@RequestParam int tableNumber,
                               Model model,
                               RedirectAttributes ra) {
        try {
            BillDto bill = service.generateBill(tableNumber);
            model.addAttribute("bill", bill);
            model.addAttribute("tables", service.getAllTables());
            return "bill";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/bill";
        }
    }

    // -------------------------------------------------------
    // Bill History
    // -------------------------------------------------------
    @GetMapping("/history")
    public String billHistory(Model model) {
        model.addAttribute("bills", service.getBillHistory());
        return "history";
    }
}
