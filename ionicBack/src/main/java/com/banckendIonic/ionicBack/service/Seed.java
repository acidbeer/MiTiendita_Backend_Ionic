package com.banckendIonic.ionicBack.service;

import com.banckendIonic.ionicBack.entity.Product;
import com.banckendIonic.ionicBack.entity.Role;
import com.banckendIonic.ionicBack.entity.User;
import com.banckendIonic.ionicBack.repository.ProductRepository;
import com.banckendIonic.ionicBack.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class Seed implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder pe;
    private final ProductRepository products;

    public Seed(UserRepository users, ProductRepository products, PasswordEncoder pe) {
        this.users = users; this.products = products; this.pe = pe;
    }

    @Override public void run(String... args) {
        // Admin por defecto
        users.findByEmail("admin@tienda.com").orElseGet(() -> {
            var a = new User();
            a.setName("Admin");
            a.setEmail("admin@tienda.com");
            a.setPassword(pe.encode("admin123"));
            a.getRoles().add(Role.ADMIN);
            return users.save(a);
        });

        // Producto de ejemplo si está vacío
        if (products.count() == 0) {
            var p = new Product();
            p.setTitle("Gorra");
            p.setDescription("Gorra negra");
            p.setPrice(BigDecimal.valueOf(35000));
            p.setImageUrl("/uploads/demo.png");
            products.save(p);
        }
    }
}
