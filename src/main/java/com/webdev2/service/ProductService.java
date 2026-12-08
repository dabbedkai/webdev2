package com.webdev2.service;

import com.webdev2.exception.ResourceNotFoundException;
import com.webdev2.model.Product;
import com.webdev2.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product with ID " + id + " was not found."));
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product updated) {
        getProductById(id);
        updated.setId(id);
        return productRepository.update(updated);
    }

    public void deleteProduct(Long id) {
        if (!productRepository.deleteById(id)) {
            throw new ResourceNotFoundException("Product with ID " + id + " was not found.");
        }
    }
}
