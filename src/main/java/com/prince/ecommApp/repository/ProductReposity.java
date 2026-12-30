package com.prince.ecommApp.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;


import com.prince.ecommApp.model.Product;

@Repository
public interface ProductReposity extends JpaRepository<Product, UUID>,
        JpaSpecificationExecutor<Product> {
}
