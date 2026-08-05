package com.dinogo.dino.salesanalysis.repository;

import com.dinogo.dino.salesanalysis.entity.SellerAiSalesAnalysis;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SellerAiSalesAnalysisRepository extends JpaRepository<SellerAiSalesAnalysis, Long> {

    Optional<SellerAiSalesAnalysis> findFirstBySellerIdOrderByGeneratedAtDesc(Long sellerId);

    List<SellerAiSalesAnalysis> findBySellerIdOrderByGeneratedAtDesc(Long sellerId);

    Optional<SellerAiSalesAnalysis> findBySellerIdAndAnalysisId(Long sellerId, Long analysisId);
}
