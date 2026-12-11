package com.dbtest.scm.Order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.Map;

@Slf4j
@Repository
@RequiredArgsConstructor
public class OrderRepository {

    private final JdbcTemplate jdbcTemplate;

    // 발주서 생성
    public int createPurchaseOrder(OrderRequest req) {
        log.info("발주서 생성");
        String sql = """
                    INSERT INTO PurchaseOrder (status, project_id, supplier_id, engineer_name)
                    VALUES ('요청', ?, ?, ?)
                    RETURNING id
                """;

        Integer id = jdbcTemplate.queryForObject(sql, Integer.class,
                req.getProjectId(), req.getSupplierId(), req.getEngineerName());

        return id != null ? id : 0;
    }

    // 발주 항목 생성
    public int createOrderLine(int poId, OrderRequest.OrderItem item) {
        log.info("발주 항목 생성");
        String sql = """
                    INSERT INTO PurchaseOrderLine (po_id, part_id, quantity, unit_price_at_order)
                    VALUES (?, ?, ?, ?)
                    RETURNING id
                """;
        Integer id = jdbcTemplate.queryForObject(sql, Integer.class,
                poId, item.getPartId(), item.getQuantity(), item.getUnitPrice());

        return id != null ? id : 0;
    }

    public int createDelivery(int transportModeId, double distanceKm) {
        log.info("납품기록 생성 시작");
        String sql = """
                    INSERT INTO Delivery (arrival_date, status, transport_mode_id, distance_km)
                    VALUES (CURRENT_DATE, '정상', ?, ?) -- 날짜는 DB 기본값 사용 권장
                    RETURNING id
                """;

        Integer id = jdbcTemplate.queryForObject(sql, Integer.class,
                transportModeId, distanceKm); // 거리 값 바인딩

        return id != null ? id : 0;
    }

    // 납품 상세 생성
    public void createDeliveryLine(int deliveryId, int poLineId, int qty) {
        log.info("납품 상세 기록 생성 시작");
        String sql = """
                    INSERT INTO DeliveryLine (delivery_id, po_line_id, quantity, inspection_result)
                    VALUES (?, ?, ?, '양호')
                """;
        jdbcTemplate.update(sql, deliveryId, poLineId, qty);
        log.info("납품 상세 기록 생성완료");
    }

    // 재고 반영 (Upsert: 있으면 수정, 없으면 삽입)
    public void upsertInventory(int warehouseId, int partId, int qty) {
        log.info("재고 반영 시작");
        String sql = """
                    INSERT INTO Inventory (warehouse_id, part_id, quantity)
                    VALUES (?, ?, ?)
                    ON CONFLICT (warehouse_id, part_id)
                    DO UPDATE SET quantity = Inventory.quantity + EXCLUDED.quantity
                """;
        jdbcTemplate.update(sql, warehouseId, partId, qty);
        log.info("재고 반영 완료");
    }

    public Map<String, Object> findPartSupplierInfo(int supplierId, int partId) {
        String sql = """
        SELECT min_order_qty, unit_price, lead_time 
        FROM PartSupplierInfo 
        WHERE supplier_id = ? AND part_id = ?
    """;
        try {
            return jdbcTemplate.queryForMap(sql, supplierId, partId);
        } catch (EmptyResultDataAccessException e) {
            return null; // 계약 관계 없음
        }
    }

    // 탄소 배출 이력 기록
    public void createCarbonEmission(int deliveryId, int projectId, String type, double amount, String standard) {
        log.info("탄소 배출 이력 기록 시작");
        String sql = """
            INSERT INTO CarbonEmissionRecord (delivery_id, project_id, emission_type, co2_amount, calc_standard, record_date)
            VALUES (?, ?, ?, ?, ?, CURRENT_DATE)
        """;
        jdbcTemplate.update(sql, deliveryId, projectId, type, amount, standard);
        log.info("탄소 배출 이력 기록 완료");
    }

    // 운송 수단의 배출 계수 조회 (트럭=0.5, 선박=0.2 등)
    public double getTransportEmissionFactor(int transportModeId) {
        String sql = "SELECT emission_factor FROM TransportMode WHERE id = ?";
        try {
            double em = jdbcTemplate.queryForObject(sql, Double.class, transportModeId);
            return em != 0 ? em:0.5;
        } catch (Exception e) {
            return 0.5; // 기본값 (트럭)
        }
    }

    // 프로젝트 ID 존재 확인
    public boolean existsProject(int id) {
        String sql = "SELECT count(*) FROM ShipProject WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    // 공급업체 ID 존재 확인
    public boolean existsSupplier(int id) {
        String sql = "SELECT count(*) FROM Supplier WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    // 창고 ID 존재 확인
    public boolean existsWarehouse(int id) {
        String sql = "SELECT count(*) FROM Warehouse WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    // 부품 ID 존재 확인
    public boolean existsPart(int id) {
        String sql = "SELECT count(*) FROM Part WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }
}
