
package com.myshoppingcart.service;

import com.myshoppingcart.entity.Product;
import com.myshoppingcart.entity.ProductVariant;
import com.myshoppingcart.repository.ProductRepository;
import com.myshoppingcart.repository.ProductVariantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductVariantService {

    private final ProductVariantRepository variantRepository;
    private final ProductRepository productRepository;

    public ProductVariantService(
            ProductVariantRepository variantRepository,
            ProductRepository productRepository) {

        this.variantRepository = variantRepository;
        this.productRepository = productRepository;
    }

    public ProductVariant createVariant(
            Long productId,
            ProductVariant variant) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        if (variant.getSku() == null || variant.getSku().isBlank()) {
            throw new IllegalArgumentException("SKU is required");
        }

        if (variant.getStockQuantity() == null ||
                variant.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Invalid stock quantity");
        }

        variant.setProduct(product);
        variant.setActive(true);

        return variantRepository.save(variant);
    }

    @Transactional(readOnly = true)
    public List<ProductVariant> getVariants(Long productId) {

        return variantRepository
                .findByProductIdAndActiveTrue(productId);
    }

    @Transactional(readOnly = true)
    public ProductVariant getVariant(Long variantId) {

        return variantRepository.findById(variantId)
                .orElseThrow(() ->
                        new RuntimeException("Variant not found"));
    }

    public ProductVariant updateVariant(
            Long variantId,
            ProductVariant updatedVariant) {

        ProductVariant existing = getVariant(variantId);

        existing.setSizeValue(updatedVariant.getSizeValue());
        existing.setSizeSystem(updatedVariant.getSizeSystem());
        existing.setColorName(updatedVariant.getColorName());
        existing.setStockQuantity(updatedVariant.getStockQuantity());

        return variantRepository.save(existing);
    }
}
