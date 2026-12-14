package com.restaurant.repository;

import com.restaurant.entity.OrderItem;
import com.restaurant.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByTable(RestaurantTable table);
    Optional<OrderItem> findByTableAndMenuItem_Id(RestaurantTable table, Long menuItemId);
    void deleteByTable(RestaurantTable table);
}
