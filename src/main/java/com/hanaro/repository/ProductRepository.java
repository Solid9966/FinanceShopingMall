package com.hanaro.repository;

import com.hanaro.entity.Product;
import com.hanaro.entity.ProductType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    default boolean hasProduct(Long id) {
        return findById(id).isPresent();
    }

    default long countByProductType(ProductType productType) {
        return findAll().stream()
                .filter(product -> product.getProductType() == productType)
                .count();
    }
}
