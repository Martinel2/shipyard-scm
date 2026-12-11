package com.dbtest.scm.DashBoard;

import com.dbtest.scm.User.UserDto;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardRepository repository;
    private final DashboardService service;

    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        UserDto user = (UserDto) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }

        List<Map<String, Object>> projects = null;
        String userType = "";

        // 조선소 직원: 내 조선소 프로젝트만
        if ("조선소".equals(user.getAffiliation()) && user.getShipyardId() != null) {
            projects = repository.findProjectsByShipyardId(user.getShipyardId());
            userType = "SHIPYARD";
        }
        // 공급업체 직원: 내가 참여한 프로젝트만
        else if ("공급사".equals(user.getAffiliation()) && user.getSupplierId() != null) {
            projects = repository.findProjectsBySupplierId(user.getSupplierId());
            userType = "SUPPLIER";
        }
        // 외부기관/관리자: 모든 프로젝트
        else {
            projects = repository.findAllProjects();
            userType = "EXTERNAL";
        }

        model.addAttribute("projectList", projects);
        model.addAttribute("userType", userType);

        return "home";
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam String keyword,
                            Model model,
                            HttpSession session) {

        UserDto user = (UserDto) session.getAttribute("user");
        if (user == null) {
            return "redirect:/";
        }

        // 데이터 조회
        DashboardDto project = service.getDashboardData(keyword);

        // 결과 처리 및 보안 검증
        if (project == null) {
            // 검색 결과 없음 -> 다시 홈으로 보내면서 에러 메시지 전달
            model.addAttribute("errorMessage", "'" + keyword + "'에 대한 검색 결과가 없습니다.");

            // 홈으로 돌아갈 때도 자동완성 목록은 다시 줘야 함
            if (user.getShipyardId() != 0) {
                model.addAttribute("projectList", repository.findProjectsByShipyardId(user.getShipyardId()));
            }
            return "home";
        }

        // 조선소: 내 조선소 프로젝트인지 확인
        if ("조선소".equals(user.getAffiliation())) {
            if (user.getShipyardId() != 0 && project.getShipyardId() != user.getShipyardId()) {
                model.addAttribute("errorMessage", "보안 경고: 타 조선소 프로젝트 접근 불가");
                return home(session, model);
            }
        }

        // CASE 1: 외부기관 (감사관 제외) -> 싹 다 가림
        boolean isExternal = "External".equals(user.getAffiliation()) || "외부기관".equals(user.getAffiliation());
        boolean isAuditor = "Auditor".equals(user.getRole());

        if (isExternal && !isAuditor) {
            maskFinancialData(project);
            model.addAttribute("isMaskedMode", true);
        }

        // CASE 2: 공급업체 -> 총액은 가리고, 리스트 중 '내 것'만 보여줌
        else if ("공급사".equals(user.getAffiliation()) && user.getSupplierId() != null) {
            // 프로젝트 총 발주 금액은 영업비밀이므로 가림
            project.setTotalOrderAmount(-1L);

            // 리스트 마스킹 (내 ID만 살리고 나머지는 가림)
            maskCompetitorData(project, user.getSupplierId());
        }

        model.addAttribute("p", project);
        return "dashboard";
    }

    // 금액 정보 마스킹 헬퍼 메서드
    private void maskCompetitorData(DashboardDto project, int mySupplierId) {
        if (project.getTopSuppliers() != null) {
            for (Map<String, Object> supplier : project.getTopSuppliers()) {
                // DB에서 가져온 ID
                Number dbId = (Number) supplier.get("supplier_id");

                // 내 ID와 다르면 -> 마스킹 처리
                if (dbId == null || dbId.intValue() != mySupplierId) {
                    supplier.put("total_amount", "********");
                }
                // 내 ID와 같으면 아무것도 안 함
            }
        }
    }

    // 전체 마스킹
    private void maskFinancialData(DashboardDto project) {
        project.setTotalOrderAmount(-1L);
        if (project.getTopSuppliers() != null) {
            for (Map<String, Object> supplier : project.getTopSuppliers()) {
                supplier.put("total_amount", "********");
            }
        }
    }
}
