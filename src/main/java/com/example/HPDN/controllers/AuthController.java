package com.example.HPDN.controllers;

import com.example.HPDN.dto.LoginRequest;
import com.example.HPDN.dto.TokenResponse;
import com.example.HPDN.models.RestaurantTable;
import com.example.HPDN.services.AuthService;
import com.example.HPDN.services.TableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private TableService tableService;

    @PostMapping("/admin/login")
    public ResponseEntity<TokenResponse> adminLogin(@RequestBody LoginRequest request) {
        String token = authService.authenticateAdmin(request);
        return ResponseEntity.ok(new TokenResponse(token));
    }

    @GetMapping("/tables/empty")
    public ResponseEntity<List<RestaurantTable>> getEmptyTables() {
        return ResponseEntity.ok(tableService.getEmptyTables());
    }

    @PostMapping("/tables/{id}/scan")
    public ResponseEntity<TokenResponse> scanTable(@PathVariable Long id) {
        String token = authService.scanTable(id);
        return ResponseEntity.ok(new TokenResponse(token));
    }
}
