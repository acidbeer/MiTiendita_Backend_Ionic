package com.banckendIonic.ionicBack.controller;


import com.banckendIonic.ionicBack.entity.Product;
import com.banckendIonic.ionicBack.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/products")
@CrossOrigin
public class ProductController {
    private final ProductRepository repo;

    public ProductController(ProductRepository repo){
        this.repo=repo;
    }


    @GetMapping
    public List<Product> all(){
        return repo.findAll();
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Product create(@RequestBody Product p){
        return repo.save(p);
    }


    @GetMapping("/{id}")
    public Product one(@PathVariable Long id){
        return repo.findById(id).orElseThrow();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product p) {
        return repo.findById(id)
                .map(existing -> {
                    existing.setTitle(p.getTitle());
                    existing.setDescription(p.getDescription());
                    existing.setPrice(p.getPrice());
                    existing.setImageUrl(p.getImageUrl());
                    return repo.save(existing);
                })
                .orElseThrow(); // lanza NoSuchElementException si no existe
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }
        repo.deleteById(id);
    }
}
