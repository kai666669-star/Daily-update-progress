package com.dinogo.dino.salesanalysis.controller;

import com.dinogo.dino.salesanalysis.dto.SellerAiSalesAnalysisResponse;
import com.dinogo.dino.salesanalysis.service.SellerAiSalesAnalysisService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seller/ai-sales-analysis")
public class SellerAiSalesAnalysisController {

    private final SellerAiSalesAnalysisService analysisService;

    public SellerAiSalesAnalysisController(SellerAiSalesAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping("/latest")
    public SellerAiSalesAnalysisResponse getLatest(@RequestParam Long sellerId) {
        return analysisService.getLatest(sellerId);
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public SellerAiSalesAnalysisResponse generate(@RequestParam Long sellerId) {
        return analysisService.generateAnalysis(sellerId);
    }

    @GetMapping
    public List<SellerAiSalesAnalysisResponse> getHistory(@RequestParam Long sellerId) {
        return analysisService.getHistory(sellerId);
    }

    @GetMapping("/{analysisId}")
    public SellerAiSalesAnalysisResponse getOne(
            @RequestParam Long sellerId,
            @PathVariable Long analysisId
    ) {
        return analysisService.getOne(sellerId, analysisId);
    }
}
