
package com.myshoppingcart.service;

import com.myshoppingcart.dto.ProductRequest;
import com.myshoppingcart.dto.ProductResponse;
import com.myshoppingcart.entity.Category;
import com.myshoppingcart.entity.Product;
import com.myshoppingcart.repository.CategoryRepository;
import com.myshoppingcart.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // Create Product
    public ProductResponse createProduct(ProductRequest request) {

        validateProduct(request);

        Category category = getActiveCategory(request.getCategoryId());

        Product product = new Product();

        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());

        product.setDiscountPercentage(
                request.getDiscountPercentage() == null
                        ? BigDecimal.ZERO
                        : request.getDiscountPercentage()
        );

        product.setStockQuantity(request.getStockQuantity());
        product.setBrand(request.getBrand());
        product.setImageUrl(request.getImageUrl());
        product.setCategory(category);
        product.setActive(true);

        return mapToResponse(productRepository.save(product));
    }

    // Get All Products
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Active Products
    @Transactional(readOnly = true)
    public List<ProductResponse> getActiveProducts() {
        return productRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Product By ID
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        return mapToResponse(getProductEntity(id));
    }

    // Search Products By Name
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Products By Brand
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByBrand(String brand) {
        return productRepository.findByBrandIgnoreCase(brand)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Products By Category
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(Long categoryId) {

        getActiveCategory(categoryId);

        return productRepository.findAll()
                .stream()
                .filter(product -> product.getCategory() != null
                        && product.getCategory().getId().equals(categoryId)
                        && Boolean.TRUE.equals(product.getActive()))
                .map(this::mapToResponse)
                .toList();
    }

    // Update Product
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        validateProduct(request);

        Product existingProduct = getProductEntity(id);
        Category category = getActiveCategory(request.getCategoryId());

        existingProduct.setName(request.getName().trim());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());

        existingProduct.setDiscountPercentage(
                request.getDiscountPercentage() == null
                        ? BigDecimal.ZERO
                        : request.getDiscountPercentage()
        );

        existingProduct.setStockQuantity(request.getStockQuantity());
        existingProduct.setBrand(request.getBrand());
        existingProduct.setImageUrl(request.getImageUrl());
        existingProduct.setCategory(category);

        return mapToResponse(productRepository.save(existingProduct));
    }

    // Soft Delete Product
    public void deleteProduct(Long id) {
        Product product = getProductEntity(id);
        product.setActive(false);
        productRepository.save(product);
    }

    // Find Product
    private Product getProductEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found with ID: " + id));
    }

    // Find Active Category
    private Category getActiveCategory(Long categoryId) {
        return categoryRepository.findByIdAndActiveTrue(categoryId)
                .orElseThrow(() ->
                        new RuntimeException("Active category not found with ID: " + categoryId));
    }

    // Validation
    private void validateProduct(ProductRequest request) {

        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }

        if (request.getDescription() == null
                || request.getDescription().isBlank()) {
            throw new IllegalArgumentException("Product description is required");
        }

        if (request.getPrice() == null
                || request.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        if (request.getStockQuantity() == null
                || request.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }

        if (request.getDiscountPercentage() != null
                && (request.getDiscountPercentage()
                .compareTo(BigDecimal.ZERO) < 0
                || request.getDiscountPercentage()
                .compareTo(new BigDecimal("100")) > 0)) {
            throw new IllegalArgumentException(
                    "Discount must be between 0 and 100");
        }

        if (request.getCategoryId() == null) {
            throw new IllegalArgumentException("Category ID is required");
        }
    }

    // Entity To Response DTO
    private ProductResponse mapToResponse(Product product) {

        Long categoryId = null;
        String categoryName = null;

        if (product.getCategory() != null) {
            categoryId = product.getCategory().getId();
            categoryName = product.getCategory().getName();
        }

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getDiscountPercentage(),
                product.getStockQuantity(),
                product.getBrand(),
                product.getImageUrl(),
                product.getActive(),
                categoryId,
                categoryName,
                product.getCreatedAt()
        );
    }
}
