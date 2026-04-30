package com.example.minibank.repository;

import com.example.minibank.domain.entity.FraudFlag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FraudFlagRepository extends JpaRepository<FraudFlag, Long> {
    List<FraudFlag> findByReviewedFalseOrderByCreatedAtDesc();
}
