package com.dbtest.scm.Supplier;

import com.dbtest.scm.Util.Exception.CustomException.SupplierNotExistException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Repository
@RequiredArgsConstructor
public class SupplierRepository {

    private final JdbcTemplate jdbcTemplate;

    // 공급업체 목록 조회
    public List<SupplierStatsDto> findSuppliers(List<String> esgGrades, Double minRatio, Double maxRatio) {
        StringBuilder sql = new StringBuilder("""
                    SELECT s.id, s.name, s.country, s.esg_grade,
                           COALESCE(SUM(pol.quantity * pol.unit_price_at_order), 0) as total_order_amount,
                           COUNT(DISTINCT d.id) as total_deliveries,
                           COUNT(DISTINCT CASE WHEN d.status = '지연' THEN d.id END) as late_deliveries
                    FROM Supplier s
                    LEFT JOIN PurchaseOrder po ON s.id = po.supplier_id
                    LEFT JOIN PurchaseOrderLine pol ON po.id = pol.po_id
                    LEFT JOIN DeliveryLine dl ON pol.id = dl.po_line_id
                    LEFT JOIN Delivery d ON dl.delivery_id = d.id
                    WHERE 1=1
                """);

        List<Object> params = new ArrayList<>();

        // ESG 등급 필터
        if (esgGrades != null && !esgGrades.isEmpty()) {
            sql.append(" AND s.esg_grade IN (");
            for (int i = 0; i < esgGrades.size(); i++) {
                sql.append(i == 0 ? "?" : ", ?");
                params.add(esgGrades.get(i));
            }
            sql.append(") ");
        }

        sql.append(" GROUP BY s.id, s.name, s.country, s.esg_grade ");

        sql.append(" HAVING 1=1 "); // 문법 오류 방지용 더미 조건

        if (minRatio != null) {
            // "납품 0건이면 지연율 0%로 간주" -> 0 >= minRatio 인지 체크
            sql.append("""
                 AND (CASE
                        WHEN COUNT(d.id) = 0 THEN 0.0
                        ELSE (COUNT(CASE WHEN d.status = '지연' THEN 1 END)::float / COUNT(d.id) * 100)
                      END) >= ?
            """);
            params.add(minRatio);
        }

        if (maxRatio != null) {
            // "납품 0건이면 지연율 0%로 간주" -> 0 <= maxRatio 인지 체크
            // 예: 최대 지연율 30%로 검색하면, 0%(납품없음)인 업체도 포함됨
            sql.append("""
                 AND (CASE
                        WHEN COUNT(d.id) = 0 THEN 0.0
                        ELSE (COUNT(CASE WHEN d.status = '지연' THEN 1 END)::float / COUNT(d.id) * 100)
                      END) <= ?
            """);
            params.add(maxRatio);
        }

        sql.append(" ORDER BY s.id ");

        return jdbcTemplate.query(sql.toString(),
                new BeanPropertyRowMapper<>(SupplierStatsDto.class),
                params.toArray());
    }

    // 상세 화면용: 최근 발주 내역 조회 (N개)
    public List<Map<String, Object>> findRecentOrders(int supplierId, int limit) {
        String sql = """
            SELECT po.id, 
                   po.order_date, 
                   po.status, 
                   COUNT(DISTINCT pol.id) as item_count,
                   COALESCE(SUM(pol.quantity * pol.unit_price_at_order), 0) as total_price,
                   
                   -- 납품 건수와 지연 건수를 문자열로 합쳐서 보여줌
                   CASE 
                       WHEN COUNT(d.id) = 0 THEN '배송전'
                       ELSE CONCAT(COUNT(DISTINCT d.id), '건 납품 (지연 ', 
                                   COUNT(DISTINCT CASE WHEN d.status = '지연' THEN d.id END), '건)')
                   END as delivery_summary,
                   
                   -- 화면에서 빨간색으로 칠할지 말지 결정하기 위한 플래그
                   CASE WHEN COUNT(CASE WHEN d.status = '지연' THEN 1 END) > 0 THEN true ELSE false END as has_delay
                   
            FROM PurchaseOrder po
            LEFT JOIN PurchaseOrderLine pol ON po.id = pol.po_id
            LEFT JOIN DeliveryLine dl ON pol.id = dl.po_line_id
            LEFT JOIN Delivery d ON dl.delivery_id = d.id
            
            WHERE po.supplier_id = ?
            GROUP BY po.id, po.order_date, po.status
            ORDER BY po.order_date DESC
            LIMIT ?
        """;
        return jdbcTemplate.queryForList(sql, supplierId, limit);
    }

    public String findSupplierNameById(int id) {
        String sql = "SELECT name FROM Supplier WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, String.class, id);
        } catch (Exception e) {
            throw new SupplierNotExistException();
        }
    }

    public List<Map<String, Object>> findAllSuppliers(){
        String sql = "SELECT * FROM Supplier";
        try {
            return jdbcTemplate.queryForList(sql);
        } catch (Exception e) {
            throw new SupplierNotExistException();
        }
    }

    // 발주 로직용: 공급업체 ID로 국가명 조회
    public String findCountryById(int id) {
        String sql = "SELECT country FROM Supplier WHERE id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, String.class, id);
        } catch (Exception e) {
            return "Unknown";
        }
    }

}
