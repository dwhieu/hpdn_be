package com.example.HPDN.repositories;

import com.example.HPDN.models.RestaurantTable;
import com.example.HPDN.models.TableStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByStatus(TableStatus status);
    Optional<RestaurantTable> findByTableNumber(String tableNumber);
}
