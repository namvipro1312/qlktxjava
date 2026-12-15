package com.qlktx.controller;

import com.qlktx.entity.Role;
import com.qlktx.entity.Student;
import com.qlktx.entity.User;
import com.qlktx.entity.UserRole;
import com.qlktx.repository.RoleRepository;
import com.qlktx.repository.StudentRepository;
import com.qlktx.repository.UserRepository;
import com.qlktx.repository.UserRoleRepository;
import com.qlktx.service.CustomUserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
        String cleanEmail = (email != null && !email.isBlank()) ? email.trim() : null;
        String cleanPhone = (phone != null && !phone.isBlank()) ? phone.trim() : null;

        model.addAttribute("username", cleanUser);
        model.addAttribute("fullName", cleanName);
        model.addAttribute("studentCode", cleanCode);
        model.addAttribute("gender", gender);
        model.addAttribute("faculty", faculty);
        model.addAttribute("email", email);
        model.addAttribute("phone", phone);

        if (cleanUser.length() < 3 || cleanUser.length() > 50 || cleanUser.contains(" ")) {
            model.addAttribute("errorMessage", "Tên đăng nhập phải từ 3 đến 50 ký tự và không chứa khoảng trắng.");
            return "account/register";
        }
        if (userRepo.existsByUsername(cleanUser)) {
            model.addAttribute("errorMessage", "Tên đăng nhập '" + cleanUser + "' đã tồn tại.");
            return "account/register";
        }
        if (cleanEmail != null && userRepo.existsByEmail(cleanEmail)) {
            model.addAttribute("errorMessage", "Email '" + cleanEmail + "' đã được sử dụng cho tài khoản khác.");
            return "account/register";
        }
        if (cleanCode.isEmpty() || studentRepo.findByStudentCode(cleanCode).isPresent()) {
            model.addAttribute("errorMessage", "Mã sinh viên '" + cleanCode + "' không hợp lệ hoặc đã được đăng ký.");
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

        try {
            User u = new User();
            u.setUsername(cleanUser);
            u.setFullName(cleanName);
            u.setEmail(cleanEmail);
            u.setPhone(cleanPhone);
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
        } catch (Exception ex) {
            model.addAttribute("errorMessage", "Không thể đăng ký tài khoản (dữ liệu bị trùng hoặc lỗi CSDL): " + ex.getMessage());
            return "account/register";
        }
    }

    @GetMapping("/Profile")
    public String profile(@AuthenticationPrincipal CustomUserPrincipal principal, Model model) {
        User u = userRepo.findById(principal.getUserId()).orElseThrow();
        Student st = studentRepo.findByUserId(u.getId()).orElse(null);
        model.addAttribute("user", u);
        model.addAttribute("student", st);
        model.addAttribute("isStudent", principal.isStudent());
        model.addAttribute("displayName", u.getFullName());
        return "account/profile";
    }

    @PostMapping("/Profile")
    @Transactional
    public String updateProfile(@AuthenticationPrincipal CustomUserPrincipal principal,
                                @RequestParam String fullName,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String faculty,
                                @RequestParam(required = false) Integer courseYear,
                                @RequestParam(required = false) String emergencyContactName,
                                @RequestParam(required = false) String emergencyContactPhone,
                                RedirectAttributes redirectAttributes) {
        User u = userRepo.findById(principal.getUserId()).orElseThrow();
        if (fullName != null && !fullName.isBlank()) u.setFullName(fullName.trim());
        u.setEmail(email != null && !email.isBlank() ? email.trim() : null);
        u.setPhone(phone != null && !phone.isBlank() ? phone.trim() : null);
        u.setUpdatedAt(LocalDateTime.now());
        userRepo.save(u);

        studentRepo.findByUserId(u.getId()).ifPresent(st -> {
            if (faculty != null && !faculty.isBlank()) st.setFaculty(faculty.trim());
            if (courseYear != null && courseYear > 0) st.setCourseYear(courseYear);
            st.setEmergencyContactName(emergencyContactName);
            st.setEmergencyContactPhone(emergencyContactPhone);
            studentRepo.save(st);
        });

        redirectAttributes.addFlashAttribute("notice", "Đã cập nhật thông tin hồ sơ cá nhân.");
        return "redirect:/Account/Profile";
    }

    @PostMapping("/ChangePassword")
    @Transactional
    public String changePassword(@AuthenticationPrincipal CustomUserPrincipal principal,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        User u = userRepo.findById(principal.getUserId()).orElseThrow();
        if (!passwordEncoder.matches(currentPassword, u.getPasswordHash())) {
            redirectAttributes.addFlashAttribute("error", "Mật khẩu hiện tại không đúng.");
            return "redirect:/Account/Profile";
        }
        if (newPassword == null || newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("error", "Mật khẩu mới phải có ít nhất 6 ký tự.");
            return "redirect:/Account/Profile";
        }
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Mật khẩu xác nhận không khớp.");
            return "redirect:/Account/Profile";
        }
        u.setPasswordHash(passwordEncoder.encode(newPassword));
        u.setUpdatedAt(LocalDateTime.now());
        userRepo.save(u);
        redirectAttributes.addFlashAttribute("notice", "Đã đổi mật khẩu thành công.");
        return "redirect:/Account/Profile";
    }

    @GetMapping("/Denied")
    public String denied() {
        return "account/denied";
    }
}
