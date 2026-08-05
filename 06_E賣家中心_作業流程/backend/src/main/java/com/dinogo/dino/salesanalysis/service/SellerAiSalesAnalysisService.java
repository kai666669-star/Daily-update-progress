package com.dinogo.dino.salesanalysis.service;

import com.dinogo.dino.salesanalysis.dto.SellerAiSalesAnalysisResponse;
import com.dinogo.dino.salesanalysis.entity.SellerAiSalesAnalysis;
import com.dinogo.dino.salesanalysis.repository.SellerAiSalesAnalysisRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellerAiSalesAnalysisService {

    private final ChatClient chatClient;
    private final SellerSalesDataCollector salesDataCollector;
    private final SellerAiSalesAnalysisRepository analysisRepository;
    private final String modelName;

    public SellerAiSalesAnalysisService(
            ObjectProvider<ChatClient.Builder> chatClientBuilderProvider,
            SellerSalesDataCollector salesDataCollector,
            SellerAiSalesAnalysisRepository analysisRepository,
            @Value("${app.ai.model-name}") String modelName
    ) {
        ChatClient.Builder chatClientBuilder = chatClientBuilderProvider.getIfAvailable();
        this.chatClient = chatClientBuilder == null ? null : chatClientBuilder.build();
        this.salesDataCollector = salesDataCollector;
        this.analysisRepository = analysisRepository;
        this.modelName = modelName;
    }

    @Transactional(readOnly = true)
    public SellerAiSalesAnalysisResponse getLatest(Long sellerId) {
        return analysisRepository.findFirstBySellerIdOrderByGeneratedAtDesc(sellerId)
                .map(SellerAiSalesAnalysisResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("尚未產生 AI 銷售分析"));
    }

    @Transactional(readOnly = true)
    public List<SellerAiSalesAnalysisResponse> getHistory(Long sellerId) {
        return analysisRepository.findBySellerIdOrderByGeneratedAtDesc(sellerId)
                .stream()
                .map(SellerAiSalesAnalysisResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SellerAiSalesAnalysisResponse getOne(Long sellerId, Long analysisId) {
        return analysisRepository.findBySellerIdAndAnalysisId(sellerId, analysisId)
                .map(SellerAiSalesAnalysisResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("找不到此分析紀錄"));
    }

    @Transactional
    public SellerAiSalesAnalysisResponse generateAnalysis(Long sellerId) {
        SalesAnalysisSourceData sourceData = salesDataCollector.collectLast30Days(sellerId);
        AiSalesAnalysisResult aiResult = generateAiResult(sourceData);

        SellerAiSalesAnalysis analysis = new SellerAiSalesAnalysis();
        analysis.setSellerId(sellerId);
        analysis.setAnalysisPeriodStart(sourceData.periodStart());
        analysis.setAnalysisPeriodEnd(sourceData.periodEnd());
        analysis.setRevenueAmount(sourceData.revenueAmount());
        analysis.setOrderCount(sourceData.orderCount());
        analysis.setProductCount(sourceData.productCount());
        analysis.setUsedCouponCount(sourceData.usedCouponCount());
        analysis.setTopProductSummary(sourceData.topProductSummary());
        analysis.setCouponSummary(aiResult.couponSummary());
        analysis.setRiskSummary(aiResult.riskSummary());
        analysis.setAiSummary(aiResult.aiSummary());
        analysis.setAiRecommendation(aiResult.aiRecommendation());
        analysis.setModelName(modelName);
        analysis.setGeneratedAt(LocalDateTime.now());

        return SellerAiSalesAnalysisResponse.from(analysisRepository.save(analysis));
    }

    private AiSalesAnalysisResult generateAiResult(SalesAnalysisSourceData sourceData) {
        if (chatClient == null) {
            return fallbackResult(sourceData);
        }

        try {
            String content = chatClient.prompt()
                    .system("""
                            你是 DINO-GO 賣家中心的銷售分析助理。
                            你只能根據使用者提供的統計資料分析，不可以自行假設不存在的訂單、商品或優惠券。
                            請使用繁體中文，語氣清楚、務實，適合後台儀表板顯示。
                            """)
                    .user(buildPrompt(sourceData))
                    .call()
                    .content();

            return splitAiContent(content);
        } catch (RuntimeException exception) {
            return new AiSalesAnalysisResult(
                    "Spring AI 呼叫失敗，系統已先儲存原始銷售統計。錯誤訊息：" + exception.getMessage(),
                    sourceData.couponSummary(),
                    sourceData.riskSummary(),
                    "請確認 OPENAI_API_KEY、模型名稱與網路連線後，再重新產生分析。"
            );
        }
    }

    private String buildPrompt(SalesAnalysisSourceData data) {
        return """
                請根據以下賣家近 30 天資料產生銷售分析。

                分析期間：%s 到 %s
                營收金額：%s
                訂單數：%s
                商品數：%s
                優惠券使用數：%s
                熱銷商品摘要：%s
                優惠券原始摘要：%s
                風險原始摘要：%s

                請固定用以下格式輸出，不要加入其他標題：
                銷售摘要：
                <用 2 到 3 句說明目前銷售狀況>

                優惠券摘要：
                <說明優惠券使用狀況與可調整方向>

                風險摘要：
                <說明可能的出貨、庫存、訂單或營運風險>

                經營建議：
                <列出 3 點具體建議>
                """.formatted(
                data.periodStart(),
                data.periodEnd(),
                data.revenueAmount(),
                data.orderCount(),
                data.productCount(),
                data.usedCouponCount(),
                data.topProductSummary(),
                data.couponSummary(),
                data.riskSummary()
        );
    }

    private AiSalesAnalysisResult splitAiContent(String content) {
        String aiSummary = section(content, "銷售摘要：", "優惠券摘要：");
        String couponSummary = section(content, "優惠券摘要：", "風險摘要：");
        String riskSummary = section(content, "風險摘要：", "經營建議：");
        String recommendation = section(content, "經營建議：", null);

        if (aiSummary.isBlank()) {
            aiSummary = content;
        }
        if (couponSummary.isBlank()) {
            couponSummary = "AI 未提供獨立優惠券摘要，請查看銷售摘要。";
        }
        if (riskSummary.isBlank()) {
            riskSummary = "AI 未提供獨立風險摘要，請查看銷售摘要。";
        }
        if (recommendation.isBlank()) {
            recommendation = "AI 未提供獨立經營建議，請查看銷售摘要。";
        }

        return new AiSalesAnalysisResult(aiSummary, couponSummary, riskSummary, recommendation);
    }

    private String section(String content, String startMarker, String endMarker) {
        int start = content.indexOf(startMarker);
        if (start < 0) {
            return "";
        }

        int contentStart = start + startMarker.length();
        int end = endMarker == null ? content.length() : content.indexOf(endMarker, contentStart);
        if (end < 0) {
            end = content.length();
        }

        return content.substring(contentStart, end).trim();
    }

    private AiSalesAnalysisResult fallbackResult(SalesAnalysisSourceData sourceData) {
        String summary = "尚未設定 Spring AI ChatClient，系統已先儲存原始銷售統計。"
                + " 本期營收為 " + sourceData.revenueAmount()
                + "，訂單數為 " + sourceData.orderCount() + "。";

        return new AiSalesAnalysisResult(
                summary,
                sourceData.couponSummary(),
                sourceData.riskSummary(),
                "請設定 OPENAI_API_KEY 後重新產生分析，即可取得 AI 經營建議。"
        );
    }
}
