
package com.myshoppingcart.mapper;

import com.myshoppingcart.dto.ProductResponse;
import com.myshoppingcart.entity.Product;

public class ProductMapper {

    public ProductResponse toProductResponse(Product product) {

        ProductResponse response = new ProductResponse();

        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setDiscountPercentage(product.getDiscountPercentage());
        response.setStockQuantity(product.getStockQuantity());
        response.setBrand(product.getBrand());
        response.setImageUrl(product.getImageUrl());
        response.setActive(product.getActive());
        response.setCreatedAt(product.getCreatedAt());

        if (product.getCategory() != null) {
            response.setCategoryId(product.getCategory().getId());
            response.setCategoryName(product.getCategory().getName());
        }

        return response;
    }
}
