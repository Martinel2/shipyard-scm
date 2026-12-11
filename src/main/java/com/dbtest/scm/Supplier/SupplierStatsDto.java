package com.dbtest.scm.Supplier;

import lombok.Data;

@Data
public class SupplierStatsDto {
    private int id;
    private String name;
    private String country;
    private String esgGrade;

    private long totalOrderAmount; // 총 발주 금액
    private int totalDeliveries;   // 총 납품 건수
    private int lateDeliveries;    // 지연 건수

    // 지연율
    public double getLateRatio() {
        if (totalDeliveries == 0) return 0.0;
        return (double) lateDeliveries / totalDeliveries * 100.0;
    }
}
