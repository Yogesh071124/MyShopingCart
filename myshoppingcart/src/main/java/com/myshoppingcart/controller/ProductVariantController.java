
package com.myshoppingcart.controller;

import com.myshoppingcart.entity.ProductVariant;
import com.myshoppingcart.service.ProductVariantService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products/{productId}/variants")
public class ProductVariantController {

    private final ProductVariantService variantService;

    public ProductVariantController(
            ProductVariantService variantService) {
        this.variantService = variantService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductVariant createVariant(
            @PathVariable Long productId,
            @RequestBody ProductVariant variant) {

        return variantService.createVariant(productId, variant);
    }

    @GetMapping
    public List<ProductVariant> getVariants(
            @PathVariable Long productId) {

        return variantService.getVariants(productId);
    }

    @GetMapping("/{variantId}")
    public ProductVariant getVariant(
            @PathVariable Long productId,
            @PathVariable Long variantId) {

        return variantService.getVariant(variantId);
    }

    @PutMapping("/{variantId}")
    public ProductVariant updateVariant(
            @PathVariable Long productId,
            @PathVariable Long variantId,
            @RequestBody ProductVariant variant) {

        return variantService.updateVariant(variantId, variant);
    }
}
