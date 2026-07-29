package com.example.ecommerce.support.repository;

import com.example.ecommerce.support.entity.Faq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaqRepository extends JpaRepository<Faq, Long> {
    List<Faq> findByModule(String module);
}

