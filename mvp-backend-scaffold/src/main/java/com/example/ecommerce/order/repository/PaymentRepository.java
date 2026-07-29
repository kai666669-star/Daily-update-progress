package com.example.ecommerce.order.repository;

import com.example.ecommerce.order.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}

