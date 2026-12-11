package com.dbtest.scm.DashBoard;

import com.dbtest.scm.Util.Exception.CustomException.ProjectNotExistException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class DashboardRepository {

    private final JdbcTemplate jdbcTemplate;

    public DashboardRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 이름 일부 검색 또는 ID 검색
    public DashboardDto findProject(String keyword) {
        String sql = """
                    SELECT id AS project_id, name AS project_name, ship_type,
                           contract_date, delivery_due_date, status, shipyard_id
                    FROM ShipProject
                    WHERE name LIKE ? OR CAST(id AS TEXT) = ?
                    LIMIT 1
                """;
        try {
            return jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(DashboardDto.class),
                    "%" + keyword + "%", keyword);
        } catch (Exception e) {
            throw new ProjectNotExistException();
        }
    }

    public DashboardDto findProjectById(int projectId) {
        String sql = """
                SELECT id AS project_id, name AS project_name, ship_type,
                contract_date, delivery_due_date, status, shipyard_id
                FROM ShipProject
                WHERE id = ?
                LIMIT 1
                """;
        try {
            return jdbcTemplate.queryForObject(sql,
                    new BeanPropertyRowMapper<>(DashboardDto.class), projectId);
        } catch (Exception e) {
            throw new ProjectNotExistException();
        }
    }

    // 총 발주 금액 계산
    public Long getTotalOrderAmount(int projectId) {
        String sql = """
                    SELECT COALESCE(SUM(pol.quantity * pol.unit_price_at_order), 0)
                    FROM PurchaseOrder po
                    JOIN PurchaseOrderLine pol ON po.id = pol.po_id
                    WHERE po.project_id = ?
                """;
        return jdbcTemplate.queryForObject(sql, Long.class, projectId);
    }

    // 공급업체별 발주 금액 상위 3개
    public List<Map<String, Object>> getTopSuppliers(int projectId) {
        String sql = """
            SELECT s.id AS supplier_id,  -- 비교를 위해 ID가 필요함!
                   s.name AS supplier_name, 
                   SUM(pol.quantity * pol.unit_price_at_order) AS total_amount
            FROM PurchaseOrder po
            JOIN PurchaseOrderLine pol ON po.id = pol.po_id
            JOIN Supplier s ON po.supplier_id = s.id
            WHERE po.project_id = ?
            GROUP BY s.id, s.name
            ORDER BY total_amount DESC
            LIMIT 3
        """;
        return jdbcTemplate.queryForList(sql, projectId);
    }

    // 탄소 배출량 조회
    public Map<String, Object> getCarbonEmissionStats(int projectId) {
        // 편의상 Project에 직접 연결된 기록만 조회한다고 가정 (Delivery 연결분은 생략)
        String sql = """
                    SELECT
                        COALESCE(SUM(CASE WHEN emission_type = '운송' THEN co2_amount ELSE 0 END), 0) as transport,
                        COALESCE(SUM(CASE WHEN emission_type = '보관' THEN co2_amount ELSE 0 END), 0) as storage,
                        COALESCE(SUM(co2_amount), 0) as total
                    FROM CarbonEmissionRecord
                    WHERE project_id = ?
                """;
        return jdbcTemplate.queryForMap(sql, projectId);
    }

    public List<Map<String, Object>> findProjectsByShipyardId(int shipyardId) {
        String sql = """
                    SELECT id, name
                    FROM ShipProject
                    WHERE shipyard_id = ?
                    ORDER BY id
                """;
        return jdbcTemplate.queryForList(sql, shipyardId);
    }

    public List<Map<String, Object>> findAllProjects() {
        String sql = "SELECT id, name FROM ShipProject ORDER BY id";
        return jdbcTemplate.queryForList(sql);
    }

    // 공급업체용: 내가 '발주를 받은적 있는' 프로젝트만 조회
    public List<Map<String, Object>> findProjectsBySupplierId(int supplierId) {
        String sql = """
            SELECT DISTINCT p.id, p.name
            FROM ShipProject p
            JOIN PurchaseOrder po ON p.id = po.project_id
            WHERE po.supplier_id = ?
            ORDER BY p.name
        """;
        return jdbcTemplate.queryForList(sql, supplierId);
    }

    // 공급업체 접근 권한 체크
    public boolean isSupplierInvolvedInProject(int projectId, int supplierId) {
        String sql = "SELECT count(*) FROM PurchaseOrder WHERE project_id = ? AND supplier_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, projectId, supplierId);
        return count != null && count > 0;
    }
}
