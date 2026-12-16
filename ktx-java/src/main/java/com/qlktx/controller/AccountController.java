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
import java.time.ZoneId;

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
                           @RequestParam(required = false) Integer courseYear,
                           @RequestParam(required = false) String email,
                           @RequestParam(required = false) String phone,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           Model model) {
        String cleanUser = username == null ? "" : username.trim();
        String cleanName = fullName == null ? "" : fullName.trim();
        String cleanCode = studentCode == null ? "" : studentCode.trim().toUpperCase();
        String cleanEmail = email == null || email.isBlank() ? null : email.trim();
        String cleanPhone = phone == null || phone.isBlank() ? null : phone.trim();
        String cleanFaculty = faculty == null || faculty.isBlank() ? null : faculty.trim();

        String error = null;
        if (cleanUser.length() < 3 || cleanUser.length() > 100) error = "Tên đăng nhập phải từ 3 đến 100 ký tự.";
        else if (cleanName.isBlank() || cleanName.length() > 200) error = "Họ và tên không hợp lệ.";
        else if (cleanCode.isBlank() || cleanCode.length() > 50) error = "Mã sinh viên không hợp lệ.";
        else if (password == null || password.length() < 6) error = "Mật khẩu cần ít nhất 6 ký tự.";
        else if (!password.equals(confirmPassword)) error = "Mật khẩu xác nhận không khớp.";
        else if (userRepo.existsByUsername(cleanUser)) error = "Tên đăng nhập này đã tồn tại.";
        else if (studentRepo.findByStudentCode(cleanCode).isPresent()) error = "Mã sinh viên này đã được đăng ký.";
        else if (cleanEmail != null && userRepo.existsByEmail(cleanEmail)) error = "Email này đã được sử dụng.";

        if (error != null) {
            model.addAttribute("errorMessage", error);
            model.addAttribute("username", cleanUser);
            model.addAttribute("fullName", cleanName);
            model.addAttribute("studentCode", cleanCode);
            model.addAttribute("email", cleanEmail);
            model.addAttribute("phone", cleanPhone);
            model.addAttribute("gender", gender);
            model.addAttribute("faculty", cleanFaculty);
            model.addAttribute("courseYear", courseYear == null ? 1 : courseYear);
            return "account/register";
        }

        Role studentRole = roleRepo.findByCode("student").orElse(null);
        if (studentRole == null) {
            model.addAttribute("errorMessage", "Hệ thống chưa cấu hình vai trò sinh viên.");
            return "account/register";
        }

        User u = new User();
        u.setUsername(cleanUser);
        u.setFullName(cleanName);
        u.setEmail(cleanEmail);
        u.setPhone(cleanPhone);
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setActive(true);
        u = userRepo.save(u);

        UserRole ur = new UserRole();
        ur.setUserId(u.getId());
        ur.setRoleId(studentRole.getId());
        ur.setAssignedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
        userRoleRepo.save(ur);

        Student s = new Student();
        s.setUserId(u.getId());
        s.setStudentCode(cleanCode);
        s.setGender("male".equals(gender) || "female".equals(gender) ? gender : "unspecified");
        s.setFaculty(cleanFaculty);
        s.setCourseYear(courseYear != null && courseYear >= 1 && courseYear <= 8 ? courseYear : 1);
        studentRepo.save(s);

        return "redirect:/Account/Login?registered=true";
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
