package com.dbtest.scm.Order;

import com.dbtest.scm.DashBoard.DashboardRepository;
import com.dbtest.scm.Part.PartRepository;
import com.dbtest.scm.Supplier.SupplierRepository;
import com.dbtest.scm.User.UserDto;
import com.dbtest.scm.Warehouse.WarehouseRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;
    private final PartRepository partRepository;
    private final WarehouseRepository warehouseRepository;
    private final DashboardRepository dashboardRepository;
    private final SupplierRepository supplierRepository;

    // 발주 입력 페이지 보여주기
    @GetMapping("/order")
    public String orderPage(Model model, HttpSession session) {
        // 로그인 사용자 정보 가져오기
        UserDto user = (UserDto) session.getAttribute("user");

        // 로그인 체크
        if (user == null) {
            return "redirect:/?error=need_login";
        }

        // 소속 체크 (조선소 사람만 발주 가능)
        if (!"조선소".equals(user.getAffiliation())) {
            return "redirect:/?error=wrong_affiliation";
        }

        List<Map<String, Object>> projects;

        if (user.getShipyardId() != 0) {
            // 조선소 소속 직원이면 -> 자기네 조선소 프로젝트만 표시
            projects = dashboardRepository.findProjectsByShipyardId(user.getShipyardId());
        } else {
            // 소속이 없거나(관리자 등) 비로그인이면 -> 전체 표시 (또는 빈 목록)
            projects = dashboardRepository.findAllProjects();
        }

        // DB에서 목록 조회
        var parts = partRepository.findAll();
        var warehouses = warehouseRepository.findAll();
        var supplier = supplierRepository.findAllSuppliers();

        // HTML로 전달
        model.addAttribute("projects", projects);
        model.addAttribute("suppliers", supplier);
        model.addAttribute("parts", parts);
        model.addAttribute("warehouses", warehouses);

        return "order"; // order.html
    }

    // 발주 처리 (JSON 데이터 수신)
    @PostMapping("/api/order")
    @ResponseBody
    public String createOrder(@RequestBody OrderRequest req, HttpSession session) {
        try {
            // 로그인 여부 확인
            UserDto user = (UserDto) session.getAttribute("user");

            if (user != null) {
                // 로그인한 사용자 이름으로 설정
                req.setEngineerName(user.getName());
            } else {
                throw new Exception();
            }

            service.placeOrder(req,user);
            return "success";
        } catch (Exception e) {
            e.printStackTrace();
            return "fail: " + e.getMessage();
        }
    }
}
