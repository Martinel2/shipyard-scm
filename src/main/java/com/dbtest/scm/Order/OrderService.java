package com.dbtest.scm.Order;

import com.dbtest.scm.DashBoard.DashboardDto;
import com.dbtest.scm.DashBoard.DashboardRepository;
import com.dbtest.scm.Supplier.SupplierRepository;
import com.dbtest.scm.User.UserDto;
import com.dbtest.scm.Util.Exception.CustomException.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final DashboardRepository dashboardRepository;
    private final SupplierRepository supplierRepository;

    @Transactional
    public void placeOrder(OrderRequest req, UserDto user) {
        log.info("트랜잭션 시작");
        try {
            // 요청한 프로젝트가 내 조선소 것이 맞는지 확인
            DashboardDto project = dashboardRepository.findProjectById(req.getProjectId());

            // 프로젝트가 속한 조선소 ID와 내 조선소 ID가 다르면 예외 발생
            if (project.getShipyardId() != user.getShipyardId()) {
                log.info("트랜잭션 롤백!");
                throw new SecurityException("타 조선소의 프로젝트에는 발주할 수 없습니다.");
            }

            if (req.getItems() == null || req.getItems().isEmpty()) {
                throw new IllegalArgumentException("발주할 품목이 하나도 없습니다.");
            }

            // 프로젝트 확인
            if (req.getProjectId() == null || !orderRepository.existsProject(req.getProjectId())) {
                throw new ProjectNotExistException();
            }

            // 공급업체 확인
            if (req.getSupplierId() == null || !orderRepository.existsSupplier(req.getSupplierId())) {
                throw new SupplierNotExistException();
            }

            // 창고 확인
            if (req.getWarehouseId() == null || !orderRepository.existsWarehouse(req.getWarehouseId())) {
                throw new WarehouseNotExistException();
            }

            // 발주서 생성
            int poId = orderRepository.createPurchaseOrder(req);

            String country = supplierRepository.findCountryById(req.getSupplierId());

            int transportModeId;
            double distanceKm;

            switch (country) {
                case "대한민국" -> {
                    // 국내: 트럭(1), 거리는 평균 300km
                    transportModeId = 1;
                    distanceKm = 300.0;
                }
                case "중국", "일본" -> {
                    // 인근 국가: 선박(2), 거리 1,000km
                    transportModeId = 2;
                    distanceKm = 1000.0;
                }
                case "미국", "독일" -> {
                    // 원거리: 선박(2), 거리 10,000km
                    transportModeId = 2;
                    distanceKm = 10000.0;
                }
                case null, default -> {
                    // 그 외: 항공(4)으로 긴급 배송 가정
                    transportModeId = 4;
                    distanceKm = 5000.0;
                }
            }

            // 납품 헤더 생성 (자동 초기 납품)
            int deliveryId = orderRepository.createDelivery(transportModeId, distanceKm);

            // 각 부품별 처리
            for (OrderRequest.OrderItem item : req.getItems()) {
                if (item.getPartId() == null || !orderRepository.existsPart(item.getPartId())) {
                    throw new PartNotExistException();
                }
                if ((item.getQuantity() == null || item.getQuantity() == 0)
                        || (item.getUnitPrice() == null || item.getUnitPrice() == 0)) {
                    throw new IllegalNumberException();
                }
                // 발주 항목 저장
                int poLineId = orderRepository.createOrderLine(poId, item);

                // 납품 수량 계산 (요구사항: 발주 수량의 50%만 초기 납품)
                int deliveredQty = (int) Math.ceil(item.getQuantity() * 0.5);

                Map<String, Object> contractInfo = orderRepository.findPartSupplierInfo(req.getSupplierId(), item.getPartId());

                // 해당 공급업체가 취급하는 부품인가?
                if (contractInfo == null) {
                    throw new IllegalArgumentException(
                            "해당 공급업체(ID:" + req.getSupplierId() + ")는 부품(ID:" + item.getPartId() + ")을 공급하지 않습니다.");
                }

                // 최소 주문 수량(MOQ) 준수 여부
                int minQty = (int) contractInfo.get("min_order_qty");
                if (item.getQuantity() < minQty) {
                    throw new IllegalArgumentException(
                            "부품(ID:" + item.getPartId() + ")의 최소 주문 수량은 " + minQty + "개 입니다. (입력: " + item.getQuantity() + ")");
                }

                // 납품 상세 저장
                orderRepository.createDeliveryLine(deliveryId, poLineId, deliveredQty);

                // 재고 증가 (입고된 수량만큼)
                orderRepository.upsertInventory(req.getWarehouseId(), item.getPartId(), deliveredQty);
            }

            // 배출 계수 조회 (트럭 1km당 0.5kg)
            double factor = orderRepository.getTransportEmissionFactor(transportModeId);

            // 총 배출량 계산 (거리 x 계수)
            double co2Amount = distanceKm * factor;
            String calcStandard = "운송수단(ID:" + transportModeId + ") " + distanceKm + "km 운행";

            // 기록 저장
            orderRepository.createCarbonEmission(deliveryId, req.getProjectId(), "운송", co2Amount, calcStandard);

            log.info("트랜잭션 커밋");

        } catch (ScmAppException | IllegalArgumentException e) {
            // 우리가 의도적으로 던진 예외 (검증 실패)
            log.error("검증 실패로 인한 트랜잭션 롤백: {}", e.getMessage());
            throw e; // 다시 던져서 트랜잭션 롤백 확정 & 컨트롤러로 전달
        } catch (Exception e) {
            // DB 에러 등 예상치 못한 에러
            log.error("시스템 에러: {}", e.getMessage());
            throw new RuntimeException(e); // 런타임 예외로 감싸서 던짐
        }
    }
}
