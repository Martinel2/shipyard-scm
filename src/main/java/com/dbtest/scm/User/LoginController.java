package com.dbtest.scm.User;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final UserRepository userRepository;

    @PostMapping("/login")
    public String login(@RequestParam String email, HttpSession session) {
        UserDto user = userRepository.findByEmail(email);

        if (user != null) {
            session.setAttribute("user", user); // 세션에 사용자 정보 저장
            return "redirect:/"; // 메인으로 복귀
        } else {
            return "redirect:/?error=login_fail"; // 실패 시 에러 파라미터 전달
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // 세션 삭제
        return "redirect:/";
    }
}