package com.example.HPDN.services;

import com.example.HPDN.models.RestaurantTable;
import com.example.HPDN.models.TableStatus;
import com.example.HPDN.repositories.RestaurantTableRepository;
import com.example.HPDN.models.OrderRecord;
import com.example.HPDN.models.OrderStatus;
import com.example.HPDN.repositories.OrderRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TableService {

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private OrderRecordRepository orderRepository;

    public List<RestaurantTable> getEmptyTables() {
        return tableRepository.findByStatus(TableStatus.EMPTY);
    }

    @Transactional
    public void resetTable(Long tableId) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new RuntimeException("Table not found"));
        table.setStatus(TableStatus.EMPTY);
        table.setCurrentSessionId(null);
        tableRepository.save(table);

        List<OrderRecord> pendingOrders = orderRepository.findByRestaurantTableIdAndStatus(tableId, OrderStatus.PENDING);
        for (OrderRecord order : pendingOrders) {
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
        }
    }
}
