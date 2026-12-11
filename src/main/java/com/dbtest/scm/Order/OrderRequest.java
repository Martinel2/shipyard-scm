package com.dbtest.scm.Order;

import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {

    private String engineerName;
    private Integer projectId;
    private Integer supplierId;
    private Integer warehouseId; // 입고할 창고 ID
    private List<OrderItem> items; // 여러 부품을 주문할 수 있음

    @Data
    public static class OrderItem {
        private Integer partId;
        private Integer quantity;
        private Integer unitPrice;
    }
}