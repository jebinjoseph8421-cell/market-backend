
package com.product.dao;

import com.product.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {


    // =====================================================
    // FIND USER BY EMAIL
    //
    // USED FOR:
    // - EMAIL/PASSWORD LOGIN
    // - GOOGLE LOGIN
    // =====================================================

    Optional<User> findByEmail(
            String email
    );



  
}

