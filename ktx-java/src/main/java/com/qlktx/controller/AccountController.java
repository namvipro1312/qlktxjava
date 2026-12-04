package com.qlktx.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/Account")
public class AccountController {

    @GetMapping("/Login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Tên đăng nhập hoặc mật khẩu chưa chính xác (hoặc tài khoản tạm khóa do thử sai quá 8 lần).");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "Bạn đã đăng xuất thành công.");
        }
        model.addAttribute("showDemoCredentials", true);
        return "account/login";
    }

    @GetMapping("/Denied")
    public String denied() {
        return "account/denied";
    }
}
