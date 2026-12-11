package com.dbtest.scm.DashBoard;

import lombok.Data;

import java.sql.Date;
import java.util.List;
import java.util.Map;

@Data
public class DashboardDto {

    // 프로젝트 기본 정보
    private int projectId;
    private String projectName;
    private String shipType;
    private Date contractDate;
    private Date deliveryDueDate;
    private String status;
    private int shipyardId;

    // 비용 정보
    private long totalOrderAmount; // 총 발주 금액
    private List<Map<String, Object>> topSuppliers; // 상위 3개 공급업체

    // 탄소 정보
    private double transportEmission; // 운송 배출
    private double storageEmission;   // 보관 배출
    private double totalEmission;     // 전체 배출

    // 지표 (KPI)
    private double carbonIntensity;   // 탄소 집약도
}
