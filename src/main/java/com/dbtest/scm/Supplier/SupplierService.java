package com.dbtest.scm.Supplier;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository repository;

    @Transactional(readOnly = true)
    public List<SupplierStatsDto> searchSuppliers(List<String> esgGrades, Double min, Double max) {
        log.info("공급업체 목록 조회 트랜잭션 시작");
        List<SupplierStatsDto> supplierStatsDtos = repository.findSuppliers(esgGrades, min, max);
        log.info("공급업체 목록 조회 트랜잭션 완료");
        return supplierStatsDtos;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getRecentOrders(int supplierId) {
        log.info("상세 발주 내역 조회 트랜잭션 시작");
        List<Map<String, Object>> order = repository.findRecentOrders(supplierId, 5); // 최근 5개 고정
        log.info("상세 발주 내역 조회 트랜잭션 완료");
        return order;
    }

    @Transactional(readOnly = true)
    public String getSupplierName(int id) {
        log.info("공급업체 조회 트랜잭션 시작");
        String name = repository.findSupplierNameById(id);
        log.info("공급업체 조회 트랜잭션 완료");
        return name;
    }
}
