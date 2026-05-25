package com.example.HPDN.repositories;

import com.example.HPDN.models.OrderRecord;
import com.example.HPDN.models.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRecordRepository extends JpaRepository<OrderRecord, Long> {
    List<OrderRecord> findByRestaurantTableId(Long restaurantTableId);
    List<OrderRecord> findByRestaurantTableIdAndStatus(Long restaurantTableId, OrderStatus status);
    List<OrderRecord> findByRestaurantTableIdAndStatusIn(Long restaurantTableId, List<OrderStatus> statuses);
}
