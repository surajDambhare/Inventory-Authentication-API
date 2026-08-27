package com.actions.inventory.service;

import com.actions.inventory.dto.ProductRequest;
import com.actions.inventory.dto.ProductResponse;
import com.actions.inventory.model.Product;
import com.actions.inventory.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<ProductResponse> getAllProducts(int page, int size, String sortBy) {
        PageRequest pageRequest = PageRequest.of(page, size,
                Sort.by(sortBy).ascending());

        return productRepository.findAll(pageRequest)
                .map(this::mapToProductResponse);
    }

    public ProductResponse getProductById(Long productId) {
        Product product = findProductById(productId);
        return mapToProductResponse(product);
    }

    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getStockQuantity()
        );

        Product savedProduct = productRepository.save(product);
        return mapToProductResponse(savedProduct);
    }

    public ProductResponse updateProduct(
            Long productId,
            ProductRequest request) {
        Product product = findProductById(productId);
        product.update(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getStockQuantity()
        );

        Product updatedProduct = productRepository.save(product);
        return mapToProductResponse(updatedProduct);
    }

    public void deleteProduct(Long productId) {
        Product product = findProductById(productId);
        productRepository.delete(product);
    }

    private Product findProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new NoSuchElementException("Product not found with id: " + productId)
                );
    }

    private ProductResponse mapToProductResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity()
        );
    }
}