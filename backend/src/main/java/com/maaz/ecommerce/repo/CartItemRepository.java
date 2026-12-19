package com.maaz.ecommerce.repo;

import com.maaz.ecommerce.model.Cart;
import com.maaz.ecommerce.model.CartItem;
import com.maaz.ecommerce.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
}