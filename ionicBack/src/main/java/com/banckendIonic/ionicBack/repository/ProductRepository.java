package com.banckendIonic.ionicBack.repository;

import com.banckendIonic.ionicBack.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository <Product, Long> {

}
