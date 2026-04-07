package com.vovanvi.ecommerce.repository;

import com.vovanvi.ecommerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByCategory_Id(Long categoryId);

    List<Product> findByNameContainingIgnoreCaseOrderByIdAsc(String name);

    List<Product> findByCategory_IdOrderByIdAsc(Long categoryId);

    List<Product> findByNameContainingIgnoreCaseAndCategory_IdOrderByIdAsc(String name, Long categoryId);
}
