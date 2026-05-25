package com.example.HPDN.services;

import com.example.HPDN.dto.LoginRequest;
import com.example.HPDN.models.AppUser;
import com.example.HPDN.models.RestaurantTable;
import com.example.HPDN.models.TableStatus;
import com.example.HPDN.repositories.RestaurantTableRepository;
import com.example.HPDN.repositories.UserRepository;
import com.example.HPDN.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String authenticateAdmin(LoginRequest request) {
        Optional<AppUser> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isPresent() && passwordEncoder.matches(request.getPassword(), userOpt.get().getPassword())) {
            if ("ADMIN".equals(userOpt.get().getRole())) {
                return jwtUtil.generateAdminToken(request.getUsername());
            }
        }
        throw new RuntimeException("Invalid credentials");
    }

    public String scanTable(Long tableId) {
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new RuntimeException("Table not found"));

        if (table.getStatus() == TableStatus.ORDERING) {
            // Already ordering, return new token for existing session or reject? 
            // Better to just give them the token for the existing session so multiple people at the table can order
            return jwtUtil.generateTableToken(table.getTableNumber(), table.getCurrentSessionId());
        }

        // Generate new session
        String sessionId = UUID.randomUUID().toString();
        table.setStatus(TableStatus.ORDERING);
        table.setCurrentSessionId(sessionId);
        tableRepository.save(table);

        return jwtUtil.generateTableToken(table.getTableNumber(), sessionId);
    }
}
