package com.selflearning.store.repositories;

import com.selflearning.store.entities.Product;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @EntityGraph(attributePaths = "category")
    List<Product> findAllByCategory_Id(Byte category_id);
}