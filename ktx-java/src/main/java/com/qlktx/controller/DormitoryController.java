package com.qlktx.controller;

import com.qlktx.dto.ViewModels.*;
import com.qlktx.entity.Contract;
import com.qlktx.service.CustomUserPrincipal;
import com.qlktx.service.DormitoryService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/Dormitory")
public class DormitoryController {

    private final DormitoryService dormitoryService;

    public DormitoryController(DormitoryService dormitoryService) {
        this.dormitoryService = dormitoryService;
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
        model.addAttribute("contract", contract);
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
                            @AuthenticationPrincipal CustomUserPrincipal user,
                            Model model) {
        String cleanSection = section.toLowerCase();
        if ("guests".equals(cleanSection) || "refunds".equals(cleanSection)) {
            return "redirect:/Dormitory/Workspace?section=rooms";
        }
        ModuleViewModel vm = dormitoryService.buildWorkspace(cleanSection, station, user);
        model.addAttribute("model", vm);
        model.addAttribute("isStudent", user.isStudent());
        model.addAttribute("displayName", user.getFullName());
        return "dormitory/workspace";
    }

    @PostMapping("/Create")
    public String create(@RequestParam String section,
                         @RequestParam Map<String, String> form,
                         @RequestParam(value = "proofFile", required = false) MultipartFile proofFile,
                         @AuthenticationPrincipal CustomUserPrincipal user,
                         RedirectAttributes redirectAttributes) {
        String cleanSection = section.toLowerCase();
        try {
            String message = dormitoryService.create(cleanSection, form, proofFile, user);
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
}
