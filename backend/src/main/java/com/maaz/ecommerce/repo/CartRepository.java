package com.maaz.ecommerce.repo;

import com.maaz.ecommerce.model.Cart;
import com.maaz.ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUser(User user);
}