
package com.myshoppingcart.repository;

import com.myshoppingcart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByCartId(Long cartId);

    Optional<CartItem> findByCartIdAndProductId(
            Long cartId,
            Long productId
    );

    Optional<CartItem> findByCartIdAndProductIdAndVariantId(
            Long cartId,
            Long productId,
            Long variantId
    );

    Optional<CartItem> findByCartIdAndProductIdAndVariantIsNull(
            Long cartId,
            Long productId
    );

    Optional<CartItem> findByIdAndCartId(
            Long id,
            Long cartId
    );

    void deleteByCartId(Long cartId);
}
