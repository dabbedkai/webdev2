package com.webdev2.repository;

import com.webdev2.model.Product;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProductRepository {

    private final Map<Long, Product> products = new LinkedHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public Product save(Product product) {
        product.setId(idCounter.getAndIncrement());
        products.put(product.getId(), product);
        return product;
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    public Product update(Product product) {
        products.put(product.getId(), product);
        return product;
    }

    public boolean deleteById(Long id) {
        return products.remove(id) != null;
    }
}
