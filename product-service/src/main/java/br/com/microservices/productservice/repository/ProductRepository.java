package br.com.microservices.productservice.repository;

import br.com.microservices.productservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product,Long> {
    boolean existsBySku(String sku);
    boolean existsBySkuAndIdNot(String sku,Long id);
}