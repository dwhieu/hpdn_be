package com.example.HPDN;

import com.example.HPDN.models.AppUser;
import com.example.HPDN.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Kiểm tra xem đã có admin chưa
        if (userRepository.findByUsername("admin").isEmpty()) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456")); // Mật khẩu mặc định là 123456
            admin.setRole("ADMIN");
            userRepository.save(admin);
            System.out.println("Đã tự động tạo tài khoản Admin mặc định: admin / 123456");
        }
    }
}
