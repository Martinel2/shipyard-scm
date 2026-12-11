package com.dbtest.scm.Supplier;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    // 목록 페이지 (필터 포함)
    @GetMapping("/suppliers")
    public String list(@RequestParam(required = false) List<String> esg,
                       @RequestParam(required = false) Double minRatio,
                       @RequestParam(required = false) Double maxRatio,
                       Model model) {

        var list = supplierService.searchSuppliers(esg, minRatio, maxRatio);
        model.addAttribute("suppliers", list);
        return "suppliers";
    }

    // 상세 페이지
    @GetMapping("/suppliers/{id}")
    public String detail(@PathVariable int id, Model model) {
        var orders = supplierService.getRecentOrders(id);
        String name = supplierService.getSupplierName(id);

        model.addAttribute("orders", orders);
        model.addAttribute("supplierId", id);
        model.addAttribute("supplierName", name);

        return "supplier_detail";
    }
}