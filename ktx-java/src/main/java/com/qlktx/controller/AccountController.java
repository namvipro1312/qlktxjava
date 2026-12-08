package com.qlktx.controller;

import com.qlktx.entity.Role;
import com.qlktx.entity.Student;
import com.qlktx.entity.User;
import com.qlktx.entity.UserRole;
import com.qlktx.repository.RoleRepository;
import com.qlktx.repository.StudentRepository;
import com.qlktx.repository.UserRepository;
import com.qlktx.repository.UserRoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/Account")
public class AccountController {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final UserRoleRepository userRoleRepo;
    private final StudentRepository studentRepo;
    private final PasswordEncoder passwordEncoder;

    public AccountController(UserRepository userRepo, RoleRepository roleRepo,
                             UserRoleRepository userRoleRepo, StudentRepository studentRepo,
                             PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.userRoleRepo = userRoleRepo;
        this.studentRepo = studentRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/Login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        @RequestParam(required = false) String registered,
                        Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Tên đăng nhập hoặc mật khẩu chưa chính xác (hoặc tài khoản tạm khóa do thử sai quá 8 lần).");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "Bạn đã đăng xuất thành công.");
        }
        if (registered != null) {
            model.addAttribute("registeredMessage", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        }
        model.addAttribute("showDemoCredentials", true);
        return "account/login";
    }

    @GetMapping("/Register")
    public String registerPage() {
        return "account/register";
    }

    @PostMapping("/Register")
    @Transactional
    public String register(@RequestParam String username,
                           @RequestParam String fullName,
                           @RequestParam String studentCode,
                           @RequestParam(defaultValue = "male") String gender,
                           @RequestParam(required = false) String faculty,
                           @RequestParam(required = false) String email,
                           @RequestParam(required = false) String phone,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           Model model) {
        String cleanUser = username == null ? "" : username.trim();
        String cleanName = fullName == null ? "" : fullName.trim();
        String cleanCode = studentCode == null ? "" : studentCode.trim().toUpperCase();

        if (cleanUser.length() < 3 || cleanUser.length() > 50) {
            model.addAttribute("errorMessage", "Tên đăng nhập phải từ 3 đến 50 ký tự.");
            return "account/register";
        }
        if (userRepo.existsByUsername(cleanUser)) {
            model.addAttribute("errorMessage", "Tên đăng nhập '" + cleanUser + "' đã tồn tại.");
            return "account/register";
        }
        if (studentRepo.findByStudentCode(cleanCode).isPresent()) {
            model.addAttribute("errorMessage", "Mã sinh viên '" + cleanCode + "' đã được đăng ký.");
            return "account/register";
        }
        if (password == null || password.length() < 6) {
            model.addAttribute("errorMessage", "Mật khẩu phải có ít nhất 6 ký tự.");
            return "account/register";
        }
        if (!password.equals(confirmPassword)) {
            model.addAttribute("errorMessage", "Mật khẩu xác nhận không khớp.");
            return "account/register";
        }

        User u = new User();
        u.setUsername(cleanUser);
        u.setFullName(cleanName);
        u.setEmail(email != null && !email.isBlank() ? email.trim() : null);
        u.setPhone(phone != null && !phone.isBlank() ? phone.trim() : null);
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setActive(true);
        u = userRepo.save(u);

        Role studentRole = roleRepo.findByCode("student").orElseGet(() -> {
            Role r = new Role();
            r.setCode("student");
            r.setName("Sinh viên");
            return roleRepo.save(r);
        });

        UserRole ur = new UserRole();
        ur.setUserId(u.getId());
        ur.setRoleId(studentRole.getId());
        ur.setAssignedAt(LocalDateTime.now());
        userRoleRepo.save(ur);

        Student s = new Student();
        s.setUserId(u.getId());
        s.setStudentCode(cleanCode);
        s.setGender("female".equals(gender) ? "female" : "male");
        s.setFaculty(faculty != null && !faculty.isBlank() ? faculty.trim() : "Công nghệ thông tin");
        s.setCourseYear(1);
        studentRepo.save(s);

        return "redirect:/Account/Login?registered=true";
    }

    @GetMapping("/Denied")
    public String denied() {
        return "account/denied";
    }
}
