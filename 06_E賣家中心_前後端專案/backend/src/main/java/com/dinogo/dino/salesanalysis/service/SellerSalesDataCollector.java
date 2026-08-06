package com.dinogo.dino.salesanalysis.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SellerSalesDataCollector {

    private final JdbcTemplate jdbcTemplate;

    public SellerSalesDataCollector(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public SalesAnalysisSourceData collectLast30Days(Long sellerId) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(30);

        BigDecimal revenueAmount = queryRevenueAmount(sellerId, start, end);
        Integer orderCount = queryOrderCount(sellerId, start, end);
        Integer productCount = queryProductCount(sellerId);
        Integer usedCouponCount = queryUsedCouponCount(sellerId, start, end);
        String topProductSummary = queryTopProductSummary(sellerId, start, end);
        String couponSummary = buildCouponSummary(usedCouponCount);
        String riskSummary = queryRiskSummary(sellerId, start, end);

        return new SalesAnalysisSourceData(
                start,
                end,
                revenueAmount,
                orderCount,
                productCount,
                usedCouponCount,
                topProductSummary,
                couponSummary,
                riskSummary
        );
    }

    private BigDecimal queryRevenueAmount(Long sellerId, LocalDate start, LocalDate end) {
        String sql = """
                SELECT COALESCE(SUM(o.total_amount), 0)
                FROM sales.Orders o
                WHERE o.seller_id = ?
                  AND o.created_at >= ?
                  AND o.created_at < DATEADD(day, 1, ?)
                  AND o.status NOT IN ('CANCELLED', 'REFUNDED')
                """;
        return queryForObjectOrDefault(sql, BigDecimal.ZERO, sellerId, start, end);
    }

    private Integer queryOrderCount(Long sellerId, LocalDate start, LocalDate end) {
        String sql = """
                SELECT COUNT(1)
                FROM sales.Orders o
                WHERE o.seller_id = ?
                  AND o.created_at >= ?
                  AND o.created_at < DATEADD(day, 1, ?)
                """;
        return queryForObjectOrDefault(sql, 0, sellerId, start, end);
    }

    private Integer queryProductCount(Long sellerId) {
        String sql = """
                SELECT COUNT(1)
                FROM catalog.Product p
                WHERE p.seller_id = ?
                """;
        return queryForObjectOrDefault(sql, 0, sellerId);
    }

    private Integer queryUsedCouponCount(Long sellerId, LocalDate start, LocalDate end) {
        String sql = """
                SELECT COUNT(1)
                FROM seller.MemberCoupon mc
                JOIN seller.Coupon c ON c.coupon_id = mc.coupon_id
                WHERE c.seller_id = ?
                  AND mc.is_used = 1
                  AND mc.used_at >= ?
                  AND mc.used_at < DATEADD(day, 1, ?)
                """;
        return queryForObjectOrDefault(sql, 0, sellerId, start, end);
    }

    private String queryTopProductSummary(Long sellerId, LocalDate start, LocalDate end) {
        String sql = """
                SELECT TOP 5 p.product_name, SUM(oi.quantity) AS sold_count
                FROM sales.OrderItem oi
                JOIN sales.Orders o ON o.order_id = oi.order_id
                JOIN catalog.Product p ON p.product_id = oi.product_id
                WHERE o.seller_id = ?
                  AND o.created_at >= ?
                  AND o.created_at < DATEADD(day, 1, ?)
                  AND o.status NOT IN ('CANCELLED', 'REFUNDED')
                GROUP BY p.product_name
                ORDER BY sold_count DESC
                """;

        try {
            List<String> rows = jdbcTemplate.query(sql, (rs, rowNum) ->
                    (rowNum + 1) + ". " + rs.getString("product_name")
                            + "，銷售 " + rs.getInt("sold_count") + " 件",
                    sellerId,
                    start,
                    end
            );
            return rows.isEmpty() ? "近 30 天尚無商品銷售資料。" : String.join("；", rows);
        } catch (DataAccessException exception) {
            return "尚未能讀取熱銷商品資料，請確認 sales.Orders、sales.OrderItem、catalog.Product 表與欄位名稱。";
        }
    }

    private String queryRiskSummary(Long sellerId, LocalDate start, LocalDate end) {
        String sql = """
                SELECT COUNT(1)
                FROM sales.Orders o
                WHERE o.seller_id = ?
                  AND o.created_at >= ?
                  AND o.created_at < DATEADD(day, 1, ?)
                  AND o.status IN ('PENDING_SHIPMENT', 'DELAYED', 'RETURN_REQUESTED')
                """;
        Integer riskOrderCount = queryForObjectOrDefault(sql, 0, sellerId, start, end);

        if (riskOrderCount == 0) {
            return "近 30 天沒有待出貨、延遲或退貨申請等高風險訂單。";
        }
        return "近 30 天有 " + riskOrderCount + " 筆待出貨、延遲或退貨申請訂單，建議優先追蹤。";
    }

    private String buildCouponSummary(Integer usedCouponCount) {
        if (usedCouponCount == 0) {
            return "近 30 天尚無優惠券使用紀錄。";
        }
        return "近 30 天優惠券已使用 " + usedCouponCount + " 次。";
    }

    private <T> T queryForObjectOrDefault(String sql, T defaultValue, Object... args) {
        try {
            @SuppressWarnings("unchecked")
            Class<T> requiredType = (Class<T>) defaultValue.getClass();
            T value = jdbcTemplate.queryForObject(sql, requiredType, args);
            return value == null ? defaultValue : value;
        } catch (DataAccessException exception) {
            return defaultValue;
        }
    }
}
