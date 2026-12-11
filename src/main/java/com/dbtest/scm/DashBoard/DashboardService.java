package com.dbtest.scm.DashBoard;

import com.dbtest.scm.Util.Exception.CustomException.ProjectNotExistException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardRepository repository;

    @Transactional(readOnly = true)
    public DashboardDto getDashboardData(String keyword) {
        log.info("대시보드 구성 트랜잭션 시작");
        // 1. 프로젝트 기본 정보 조회
        log.info("프로젝트 정보 조회 시작");
        DashboardDto dto = repository.findProject(keyword);
        log.info("프로젝트 정보 조회 완료");
        if (dto == null) throw new ProjectNotExistException();

        int pid = dto.getProjectId();

        // 2. 비용 정보 채우기
        log.info("비용 정보 조회 시작");
        dto.setTotalOrderAmount(repository.getTotalOrderAmount(pid));
        log.info("비용 정보 조회 완료");

        log.info("공급업체 TOP3 조회 시작");
        dto.setTopSuppliers(repository.getTopSuppliers(pid));
        log.info("공급업체 TOP3 조회 완료");

        // 3. 탄소 정보 채우기
        log.info("탄소 정보 조회 시작");
        Map<String, Object> carbonStats = repository.getCarbonEmissionStats(pid);
        log.info("탄소 정보 조회 완료");
        dto.setTransportEmission(((Number) carbonStats.get("transport")).doubleValue());
        dto.setStorageEmission(((Number) carbonStats.get("storage")).doubleValue());
        dto.setTotalEmission(((Number) carbonStats.get("total")).doubleValue());

        // 4. 지표 계산: 탄소 집약도 (kgCO2e / 백만원)
        if (dto.getTotalOrderAmount() > 0) {
            double amountInMillions = dto.getTotalOrderAmount() / 1_000_000.0;
            dto.setCarbonIntensity(dto.getTotalEmission() / amountInMillions);
        } else {
            dto.setCarbonIntensity(0);
        }
        log.info("대시보드 구성 트랜잭션 커밋");
        return dto;
    }
}
