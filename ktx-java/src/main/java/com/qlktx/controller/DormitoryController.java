package com.qlktx.controller;

import com.qlktx.dto.ViewModels.*;
import com.qlktx.entity.AuditLog;
import com.qlktx.entity.Contract;
import com.qlktx.entity.DepositTransaction;
import com.qlktx.repository.AuditLogRepository;
import com.qlktx.service.CustomUserPrincipal;
import com.qlktx.service.DormitoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.ZoneId;

@Controller
@RequestMapping("/Dormitory")
public class DormitoryController {

    private final DormitoryService dormitoryService;
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public DormitoryController(DormitoryService dormitoryService, AuditLogRepository auditLogRepository,
                               ObjectMapper objectMapper) {
        this.dormitoryService = dormitoryService;
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    @GetMapping({"", "/", "/Index"})
    public String index(@AuthenticationPrincipal CustomUserPrincipal user, Model model) {
        DashboardViewModel vm = dormitoryService.buildDashboard(user);
        model.addAttribute("model", vm);
        model.addAttribute("isStudent", user.isStudent());
        model.addAttribute("displayName", user.getFullName());
        return "dormitory/index";
    }

    @GetMapping("/ContractView/{id}")
    public String contractView(@PathVariable Long id,
                               @AuthenticationPrincipal CustomUserPrincipal user,
                               Model model) {
        Contract contract = dormitoryService.getContractForView(id, user);
        List<DepositTransaction> deposits = dormitoryService.getContractDeposits(id);
        BigDecimal depositNet = deposits.stream()
                .filter(d -> "completed".equals(d.getStatus()))
                .map(d -> "collected".equals(d.getTransactionType()) ? d.getAmount() : d.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal pendingSettlement = deposits.stream()
                .filter(d -> "pending".equals(d.getStatus()))
                .filter(d -> "refunded".equals(d.getTransactionType()) || "deducted".equals(d.getTransactionType()))
                .map(DepositTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        boolean pendingDepositCollection = deposits.stream()
                .anyMatch(d -> "pending".equals(d.getStatus()) && "collected".equals(d.getTransactionType()));
        model.addAttribute("contract", contract);
        model.addAttribute("depositTransactions", deposits);
        model.addAttribute("depositNet", depositNet);
        model.addAttribute("depositRemaining", contract.getDepositAmount().subtract(depositNet).max(BigDecimal.ZERO));
        model.addAttribute("pendingDepositCollection", pendingDepositCollection);
        model.addAttribute("depositAvailableToSettle", depositNet.subtract(pendingSettlement).max(BigDecimal.ZERO));
        model.addAttribute("canManagePayments", !user.isStudent() && user.hasPermission("payments.manage"));
        model.addAttribute("today", LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")));
        model.addAttribute("isStudent", user.isStudent());
        return "dormitory/contract";
    }

    @GetMapping("/InvoiceView/{id}")
    public String invoiceView(@PathVariable Long id,
                              @AuthenticationPrincipal CustomUserPrincipal user,
                              Model model) {
        Map<String, Object> data = dormitoryService.getInvoiceForView(id, user);
        model.addAllAttributes(data);
        model.addAttribute("isStudent", user.isStudent());
        model.addAttribute("displayName", user.getFullName());
        return "dormitory/invoice";
    }

    @GetMapping("/Workspace")
    public String workspace(@RequestParam(defaultValue = "rooms") String section,
                            @RequestParam(required = false) String station,
                            @RequestParam(defaultValue = "1") int page,
                            @RequestParam(required = false) String search,
                            @RequestParam(required = false) String statusFilter,
                            @RequestParam(required = false) String buildingFilter,
                            @RequestParam(required = false) String floorFilter,
                            @RequestParam(required = false) String priorityFilter,
                            @AuthenticationPrincipal CustomUserPrincipal user,
                            Model model) {
        String cleanSection = section.toLowerCase();
        if ("guests".equals(cleanSection)) {
            return "redirect:/Dormitory/Workspace?section=rooms";
        }
        ModuleViewModel vm = dormitoryService.buildWorkspace(cleanSection, station, user, page,
                search, statusFilter, buildingFilter, floorFilter, priorityFilter);
        model.addAttribute("model", vm);
        model.addAttribute("isStudent", user.isStudent());
        model.addAttribute("displayName", user.getFullName());
        return "dormitory/workspace";
    }

    @GetMapping("/DownloadProof/{id}")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> downloadProof(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal user) throws java.io.IOException {
        var file = dormitoryService.getRegistrationProof(id, user);
        return org.springframework.http.ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.parseMediaType(file.contentType()))
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                        org.springframework.http.ContentDisposition.inline().filename(file.path().getFileName().toString(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
                .body(new org.springframework.core.io.FileSystemResource(file.path()));
    }

    @GetMapping("/DownloadUtilityReadingPhoto/{id}")
    public org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> downloadUtilityReadingPhoto(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserPrincipal user) throws java.io.IOException {
        var file = dormitoryService.getUtilityReadingPhoto(id, user);
        return org.springframework.http.ResponseEntity.ok()
                .contentType(org.springframework.http.MediaType.parseMediaType(file.contentType()))
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,
                        org.springframework.http.ContentDisposition.attachment().filename(file.originalName(), java.nio.charset.StandardCharsets.UTF_8).build().toString())
                .body(new org.springframework.core.io.FileSystemResource(file.path()));
    }

    @PostMapping("/Create")
    public String create(@RequestParam String section,
                         @RequestParam Map<String, String> form,
                         @RequestParam(value = "proofFile", required = false) MultipartFile proofFile,
                         @RequestParam(value = "readingPhoto", required = false) MultipartFile readingPhoto,
                         @AuthenticationPrincipal CustomUserPrincipal user,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        String cleanSection = section.toLowerCase();
        try {
            String message = dormitoryService.create(cleanSection, form, proofFile, readingPhoto, user);
            audit("create", cleanSection, null, Map.of("section", cleanSection), user, request);
            redirectAttributes.addFlashAttribute("notice", message);
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        String station = form.get("station");
        if (station != null && !station.isBlank()) {
            return "redirect:/Dormitory/Workspace?section=" + cleanSection + "&station=" + station;
        }
        return "redirect:/Dormitory/Workspace?section=" + cleanSection;
    }

    @PostMapping("/Process")
    public String process(@RequestParam String section,
                          @RequestParam Long id,
                          @RequestParam String operation,
                          @RequestParam Map<String, String> form,
                          @AuthenticationPrincipal CustomUserPrincipal user,
                          HttpServletRequest request,
                          RedirectAttributes redirectAttributes) {
        String cleanSection = section.toLowerCase();
        if ("view-contract".equals(operation)) {
            return "redirect:/Dormitory/ContractView/" + id;
        }
        if ("view-invoice".equals(operation)) {
            return "redirect:/Dormitory/InvoiceView/" + id;
        }
        if ("open-deposits".equals(operation)) {
            return "redirect:/Dormitory/Workspace?section=deposits";
        }
        try {
            String message = dormitoryService.process(cleanSection, id, operation, form, user);
            audit(operation, entityForSection(cleanSection), id,
                    Map.of("section", cleanSection, "operation", operation), user, request);
            redirectAttributes.addFlashAttribute("notice", message);
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        String station = form.get("station");
        if (station != null && !station.isBlank()) {
            return "redirect:/Dormitory/Workspace?section=" + cleanSection + "&station=" + station;
        }
        return "redirect:/Dormitory/Workspace?section=" + cleanSection;
    }

    private void audit(String action, String entityType, Long entityId, Map<String, String> values,
                       CustomUserPrincipal user, HttpServletRequest request) {
        AuditLog entry = new AuditLog();
        entry.setUserId(user.getUserId());
        entry.setAction(action.length() > 100 ? action.substring(0, 100) : action);
        entry.setEntityType(entityType.length() > 80 ? entityType.substring(0, 80) : entityType);
        entry.setEntityId(entityId);
        try {
            entry.setNewValues(objectMapper.writeValueAsString(values));
        } catch (JsonProcessingException ignored) {
            entry.setNewValues(null);
        }
        entry.setIpAddress(request.getRemoteAddr());
        String agent = request.getHeader("User-Agent");
        entry.setUserAgent(agent == null ? null : agent.substring(0, Math.min(500, agent.length())));
        entry.setCreatedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
        auditLogRepository.save(entry);
    }

    private String entityForSection(String section) {
        return switch (section) {
            case "buildings" -> "building";
            case "rooms" -> "room";
            case "beds" -> "bed";
            case "registrations" -> "room_registration";
            case "contracts" -> "contract";
            case "services" -> "service";
            case "repairs" -> "repair_request";
            case "rules" -> "dormitory_rule";
            case "payments" -> "payment";
            case "deposits" -> "deposit_transaction";
            case "refunds" -> "payment_refund";
            case "assets" -> "room_asset";
            case "meters" -> "utility_meter";
            case "utilities" -> "utility_reading";
            case "violations" -> "student_violation";
            case "notifications" -> "notification";
            case "users" -> "user";
            case "roles" -> "role";
            default -> section;
        };
    }
}
