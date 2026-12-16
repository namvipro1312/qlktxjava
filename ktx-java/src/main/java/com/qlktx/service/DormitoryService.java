package com.qlktx.service;

import com.qlktx.dto.ViewModels.*;
import com.qlktx.entity.*;
import com.qlktx.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DormitoryService {

    private final StudentRepository studentRepo;
    private final BuildingRepository buildingRepo;
    private final RoomRepository roomRepo;
    private final BedRepository bedRepo;
    private final RoomRegistrationRepository registrationRepo;
    private final RegistrationReviewRepository reviewRepo;
    private final ContractRepository contractRepo;
    private final ContractAmendmentRepository amendmentRepo;
    private final OccupancyRecordRepository occupancyRepo;
    private final DepositTransactionRepository depositRepo;
    private final ServiceRepository serviceRepo;
    private final ServiceSubscriptionRepository subscriptionRepo;
    private final ServiceUsageRepository usageRepo;
    private final UtilityMeterRepository meterRepo;
    private final UtilityReadingRepository readingRepo;
    private final RepairRequestRepository repairRepo;
    private final RepairRequestUpdateRepository repairUpdateRepo;
    private final AssetTypeRepository assetTypeRepo;
    private final RoomAssetRepository assetRepo;
    private final DormitoryRuleRepository ruleRepo;
    private final RuleAcknowledgementRepository ackRepo;
    private final InvoiceRepository invoiceRepo;
    private final InvoiceItemRepository invoiceItemRepo;
    private final PaymentRepository paymentRepo;
    private final StudentViolationRepository violationRepo;
    private final ViolationInvoiceItemRepository violationInvoiceRepo;
    private final NotificationRepository notificationRepo;
    private final AuditLogRepository auditRepo;
    private final DocumentRepository documentRepo;
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final UserRoleRepository userRoleRepo;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public DormitoryService(
            StudentRepository studentRepo, BuildingRepository buildingRepo, RoomRepository roomRepo,
            BedRepository bedRepo, RoomRegistrationRepository registrationRepo, RegistrationReviewRepository reviewRepo,
            ContractRepository contractRepo, ContractAmendmentRepository amendmentRepo,
            OccupancyRecordRepository occupancyRepo, DepositTransactionRepository depositRepo,
            ServiceRepository serviceRepo, ServiceSubscriptionRepository subscriptionRepo,
            ServiceUsageRepository usageRepo, UtilityMeterRepository meterRepo, UtilityReadingRepository readingRepo,
            RepairRequestRepository repairRepo, RepairRequestUpdateRepository repairUpdateRepo,
            AssetTypeRepository assetTypeRepo, RoomAssetRepository assetRepo, DormitoryRuleRepository ruleRepo,
            RuleAcknowledgementRepository ackRepo, InvoiceRepository invoiceRepo, InvoiceItemRepository invoiceItemRepo,
            PaymentRepository paymentRepo, StudentViolationRepository violationRepo,
            ViolationInvoiceItemRepository violationInvoiceRepo, NotificationRepository notificationRepo,
            AuditLogRepository auditRepo, DocumentRepository documentRepo, UserRepository userRepo, RoleRepository roleRepo,
            UserRoleRepository userRoleRepo, PasswordEncoder passwordEncoder, JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper) {
        this.studentRepo = studentRepo;
        this.buildingRepo = buildingRepo;
        this.roomRepo = roomRepo;
        this.bedRepo = bedRepo;
        this.registrationRepo = registrationRepo;
        this.reviewRepo = reviewRepo;
        this.contractRepo = contractRepo;
        this.amendmentRepo = amendmentRepo;
        this.occupancyRepo = occupancyRepo;
        this.depositRepo = depositRepo;
        this.serviceRepo = serviceRepo;
        this.subscriptionRepo = subscriptionRepo;
        this.usageRepo = usageRepo;
        this.meterRepo = meterRepo;
        this.readingRepo = readingRepo;
        this.repairRepo = repairRepo;
        this.repairUpdateRepo = repairUpdateRepo;
        this.assetTypeRepo = assetTypeRepo;
        this.assetRepo = assetRepo;
        this.ruleRepo = ruleRepo;
        this.ackRepo = ackRepo;
        this.invoiceRepo = invoiceRepo;
        this.invoiceItemRepo = invoiceItemRepo;
        this.paymentRepo = paymentRepo;
        this.violationRepo = violationRepo;
        this.violationInvoiceRepo = violationInvoiceRepo;
        this.notificationRepo = notificationRepo;
        this.auditRepo = auditRepo;
        this.documentRepo = documentRepo;
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.userRoleRepo = userRoleRepo;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    private Student ensureStudent(CustomUserPrincipal user) {
        return studentRepo.findByUserId(user.getUserId()).orElseGet(() -> {
            Student s = new Student();
            s.setUserId(user.getUserId());
            s.setStudentCode("SV" + String.format("%05d", user.getUserId()));
            s.setGender("male");
            s.setFaculty("Công nghệ thông tin");
            s.setCourseYear(1);
            s.setEmergencyContactName("Người thân");
            s.setEmergencyContactPhone("0900000000");
            return studentRepo.save(s);
        });
    }

    private Contract activeStudentContract(Long studentId) {
        return contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(studentId, "active")
                .stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("Bạn chưa có hợp đồng lưu trú đang hoạt động."));
    }

    private void requireSectionAccess(String section, CustomUserPrincipal user) {
        if (user.isStudent()) {
            if (!Set.of("rooms", "registrations", "contracts", "services", "repairs", "rules",
                    "payments", "deposits", "refunds", "violations", "notifications").contains(section)) {
                throw new AccessDeniedException("Bạn không có quyền truy cập mục này.");
            }
            return;
        }
        if ("rooms".equals(section)) {
            if (!user.hasPermission("rooms.manage") && !user.hasPermission("beds.manage")
                    && !user.hasPermission("assets.manage") && !user.hasPermission("utilities.manage")
                    && !user.hasPermission("repairs.manage")) {
                throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền truy cập mục này.");
            }
            return;
        }
        if ("beds".equals(section)) {
            if (!user.hasPermission("beds.manage"))
                throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền quản lý giường.");
            return;
        }
        if ("contracts".equals(section)) {
            if (!user.hasPermission("contracts.manage") && !user.hasPermission("checkin.manage")
                    && !user.hasPermission("payments.manage")) {
                throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền truy cập mục này.");
            }
            return;
        }
        if (Set.of("payments", "deposits", "refunds").contains(section)) {
            if (!user.hasPermission("payments.manage") && !user.hasPermission("reports.view")) {
                throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền truy cập mục này.");
            }
            return;
        }
        if ("users".equals(section)) {
            if (!user.hasPermission("users.manage") && !user.hasPermission("roles.manage")) {
                throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền truy cập mục này.");
            }
            return;
        }
        String permission = switch (section) {
            case "rooms" -> "rooms.manage";
            case "beds" -> "beds.manage";
            case "buildings" -> "buildings.manage";
            case "registrations", "waitlist" -> "registrations.review";
            case "contracts", "checkin" -> "contracts.manage";
            case "services" -> "services.manage";
            case "repairs" -> "repairs.manage";
            case "rules" -> "rules.manage";
            case "payments", "deposits", "refunds" -> "payments.manage";
            case "assets" -> "assets.manage";
            case "meters", "utilities" -> "utilities.manage";
            case "violations" -> "violations.manage";
            case "reports" -> "reports.view";
            case "users" -> null;
            case "roles" -> "roles.manage";
            case "notifications" -> "users.manage";
            default -> throw new IllegalArgumentException("Không tìm thấy chức năng: " + section);
        };
        if (permission != null && !user.hasPermission(permission)
                && !(Set.of("contracts", "checkin").contains(section) && user.hasPermission("checkin.manage"))
                && !(Set.of("payments", "deposits", "refunds").contains(section) && user.hasPermission("reports.view"))) {
            throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền truy cập mục này.");
        }
    }

    private void requireOperationAccess(String operation, CustomUserPrincipal user) {
        if (user.isStudent()) {
            if (Set.of("approve", "reject", "request-changes", "waitlist", "revoke-expired", "sign", "cancel-contract",
                    "checkin", "checkout", "room-maintenance", "room-open", "room-close", "room-deactivate", "room-delete",
                    "room-edit", "bed-add", "bed-edit", "bed-open", "bed-maintenance", "bed-deactivate", "bed-delete",
                    "bed-toggle", "bed-remove", "building-edit", "building-toggle", "building-delete", "payment-confirm",
                    "deposit-confirm", "refund-confirm", "refund-reject", "user-toggle", "user-edit-role", "user-reset-pwd",
                    "role-permissions-save", "repair-accept", "repair-progress", "repair-complete", "repair-reject", "asset-check",
                    "meter-toggle", "meter-edit", "service-toggle", "service-price-up", "service-price-down", "violation-review",
                    "violation-resolve", "violation-invoice", "auto-allocate-all", "priority-verify", "service-delete",
                    "asset-delete", "meter-delete").contains(operation)) {
                throw new AccessDeniedException("Tài khoản sinh viên không có quyền thực hiện thao tác này.");
            }
            if (Set.of("student-sign", "student-checkin", "acknowledge", "subscribe", "unsubscribe", "payment-request", "violation-appeal").contains(operation)) return;
        } else if (Set.of("student-sign", "student-checkin", "violation-appeal", "acknowledge", "subscribe", "unsubscribe").contains(operation)) {
            throw new AccessDeniedException("Thao tác này chỉ dành cho sinh viên.");
        }
        String permission = permissionForOperation(operation);
        if (permission != null && !user.hasPermission(permission)) {
            throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền thực hiện thao tác này.");
        }
    }

    private String permissionForOperation(String operation) {
        return switch (operation) {
            case "approve", "reject", "request-changes", "waitlist", "revoke-expired",
                    "auto-allocate-all", "priority-verify" -> "registrations.review";
            case "sign", "cancel-contract", "contract-amend" -> "contracts.manage";
            case "checkin", "checkout" -> "checkin.manage";
            case "repair-accept", "repair-progress", "repair-complete", "repair-reject" -> "repairs.manage";
            case "subscribe", "unsubscribe", "service-toggle", "service-price-up", "service-price-down",
                    "sub-qty-up", "sub-qty-down", "service-delete" -> "services.manage";
            case "acknowledge" -> "rules.manage";
            case "payment-request", "payment-confirm", "deposit-confirm", "refund-confirm", "refund-reject" -> "payments.manage";
            case "room-edit", "room-open", "room-close", "room-maintenance", "room-deactivate", "room-delete" -> "rooms.manage";
            case "bed-add", "bed-edit", "bed-open", "bed-maintenance", "bed-deactivate", "bed-delete", "bed-toggle", "bed-remove" -> "beds.manage";
            case "building-edit", "building-toggle", "building-delete" -> "buildings.manage";
            case "meter-edit", "meter-toggle", "meter-delete" -> "utilities.manage";
            case "asset-check", "asset-delete" -> "assets.manage";
            case "violation-review", "violation-resolve", "violation-invoice" -> "violations.manage";
            case "user-toggle", "user-reset-pwd" -> "users.manage";
            case "user-edit-role" -> "roles.manage";
            case "role-permissions-save" -> "roles.manage";
            case "notification-read", "open-deposits", "view-contract", "view-invoice", "invoice-view" -> null;
            default -> null;
        };
    }

    private Map<Long, BigDecimal[]> invoiceBalancesMap() {
        Map<Long, BigDecimal[]> map = new HashMap<>();
        jdbcTemplate.query(
                "SELECT invoice_id, total_amount, paid_amount, balance_amount FROM v_invoice_balances",
                rs -> {
                    map.put(rs.getLong("invoice_id"), new BigDecimal[]{
                            rs.getBigDecimal("total_amount"),
                            rs.getBigDecimal("paid_amount"),
                            rs.getBigDecimal("balance_amount")
                    });
                }
        );
        return map;
    }

    public DashboardViewModel buildDashboard(CustomUserPrincipal user) {
        DashboardViewModel vm = new DashboardViewModel();
        vm.isStudent = user.isStudent();
        vm.displayName = user.getFullName();
        vm.canManageRooms = !vm.isStudent && user.hasPermission("rooms.manage");
        vm.canReviewRegistrations = !vm.isStudent && user.hasPermission("registrations.review");
        vm.canManageContracts = !vm.isStudent
                && (user.hasPermission("contracts.manage") || user.hasPermission("checkin.manage"));
        vm.canManageRepairs = !vm.isStudent && user.hasPermission("repairs.manage");
        vm.canSeePayments = !vm.isStudent
                && (user.hasPermission("payments.manage") || user.hasPermission("reports.view"));
        vm.canManageUsers = !vm.isStudent && user.hasPermission("users.manage");
        vm.canManageRoles = !vm.isStudent && user.hasPermission("roles.manage");

        Long studentId = vm.isStudent ? ensureStudent(user).getId() : null;
        Map<Long, BigDecimal[]> balances = invoiceBalancesMap();

        if (studentId != null) {
            vm.pendingRegistrations = (int) registrationRepo.findByStudentIdOrderBySubmittedAtDesc(studentId).stream()
                    .filter(r -> Set.of("pending", "needs_info", "waiting_list").contains(r.getStatus())).count();
            vm.activeContracts = (int) contractRepo.countByStudentIdAndStatus(studentId, "active");
            List<Invoice> studentInvoices = invoiceRepo.findByContractStudentIdOrderByIssuedAtDesc(studentId);
            BigDecimal sumOut = BigDecimal.ZERO;
            int unpaidCount = 0;
            for (Invoice inv : studentInvoices) {
                BigDecimal bal = balances.getOrDefault(inv.getId(), new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO})[2];
                sumOut = sumOut.add(bal);
                if (bal.compareTo(BigDecimal.ZERO) > 0) unpaidCount++;
            }
            vm.outstanding = sumOut;
            int activeServices = (int) subscriptionRepo.countByContractStudentIdAndStatus(studentId, "active");
            vm.stations = List.of(
                    new StationViewModel("registrations", "Đăng ký", vm.pendingRegistrations, "red"),
                    new StationViewModel("contracts", "Hợp đồng", vm.activeContracts, "blue"),
                    new StationViewModel("services", "Dịch vụ", activeServices, "amber"),
                    new StationViewModel("payments", "Thanh toán", unpaidCount, "green")
            );

            registrationRepo.findByStudentIdOrderBySubmittedAtDesc(studentId).stream().findFirst().ifPresent(r ->
                    vm.tasks.add(new DashboardTaskViewModel(
                            r.getRegistrationCode(),
                            "Đơn đăng ký phòng · " + KtxUtil.statusText(r.getStatus()),
                            KtxUtil.statusText(r.getStatus()),
                            "/Dormitory/Workspace?section=registrations")));

            repairRepo.findByStudentIdOrderByReportedAtDesc(studentId).stream().limit(3).forEach(rp ->
                    vm.tasks.add(new DashboardTaskViewModel(
                            rp.getTitle(),
                            rp.getRequestCode() + " · " + KtxUtil.statusText(rp.getPriority()),
                            KtxUtil.statusText(rp.getStatus()),
                            "/Dormitory/Workspace?section=repairs")));

            vm.tasks.add(new DashboardTaskViewModel(
                    "Khoản cần thanh toán",
                    "Số dư hiện tại " + KtxUtil.formatMoney(vm.outstanding) + " ₫",
                    vm.outstanding.compareTo(BigDecimal.ZERO) > 0 ? "Cần nộp" : "Đã thanh toán",
                    "/Dormitory/Workspace?section=payments"));

            contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(studentId, "active").stream().findFirst().ifPresent(c -> {
                if (c.getBed() != null && c.getBed().getRoom() != null) {
                    Student st = studentRepo.findById(studentId).orElse(null);
                    StudentRoomInfoViewModel sr = new StudentRoomInfoViewModel();
                    sr.buildingName = c.getBed().getRoom().getBuilding().getName();
                    sr.roomNumber = c.getBed().getRoom().getRoomNumber();
                    sr.bedNumber = c.getBed().getBedNumber();
                    sr.roomType = c.getBed().getRoom().getRoomType() != null ? c.getBed().getRoom().getRoomType() : "Tiêu chuẩn";
                    sr.monthlyPrice = c.getMonthlyPrice();
                    sr.contractCode = c.getContractCode();
                    sr.startDate = c.getStartDate();
                    sr.endDate = c.getEndDate();
                    sr.studentName = st != null && st.getUser() != null ? st.getUser().getFullName() : user.getFullName();
                    sr.studentCode = st != null ? st.getStudentCode() : "SV00001";
                    sr.faculty = st != null && st.getFaculty() != null ? st.getFaculty() : "Công nghệ thông tin";
                    sr.courseYear = st != null && st.getCourseYear() != null ? st.getCourseYear() : 2;
                    sr.gender = st != null && "female".equals(st.getGender()) ? "Nữ" : "Nam";
                    sr.passCode = String.format("DORM-PASS:%s:%s:%s:%s:%s",
                            sr.studentCode, c.getBed().getRoom().getBuilding().getCode(),
                            sr.roomNumber, sr.bedNumber,
                            c.getEndDate().format(DateTimeFormatter.BASIC_ISO_DATE));

                    Long roomId = c.getBed().getRoomId();
                    Set<Long> checkedInContracts = occupancyRepo.findAll().stream()
                            .filter(o -> o.getCheckedInAt() != null && o.getCheckedOutAt() == null)
                            .map(OccupancyRecord::getContractId).collect(Collectors.toSet());
                    sr.roommates = contractRepo.findByStatus("active").stream()
                            .filter(oc -> checkedInContracts.contains(oc.getId()))
                            .filter(oc -> oc.getBed() != null && roomId.equals(oc.getBed().getRoomId()) && !studentId.equals(oc.getStudentId()))
                            .map(oc -> new StudentRoommateViewModel(
                                    oc.getStudent().getUser().getFullName(),
                                    oc.getStudent().getStudentCode(),
                                    oc.getBed().getBedNumber()))
                            .toList();
                    vm.studentRoom = sr;
                }
            });
        } else {
            vm.pendingRegistrations = (int) registrationRepo.countByStatus("pending");
            vm.activeContracts = (int) contractRepo.countByStatus("active");
            int openRepairs = vm.canManageRepairs
                    ? (int) repairRepo.countByStatusIn(List.of("submitted", "accepted", "in_progress")) : 0;
            vm.openRepairs = openRepairs;
            vm.currentResidents = vm.canManageContracts
                    ? (int) occupancyRepo.countByContract_StatusAndCheckedInAtIsNotNullAndCheckedOutAtIsNull("active") : 0;
            BigDecimal sumOut = BigDecimal.ZERO;
            int unpaidCount = 0;
            if (vm.canSeePayments) {
                for (BigDecimal[] vals : balances.values()) {
                    sumOut = sumOut.add(vals[2]);
                    if (vals[2].compareTo(BigDecimal.ZERO) > 0) unpaidCount++;
                }
            }
            vm.outstanding = sumOut;
            List<StationViewModel> staffStations = new ArrayList<>();
            if (vm.canReviewRegistrations) staffStations.add(new StationViewModel("registrations", "Chờ duyệt", vm.pendingRegistrations, "red"));
            if (vm.canManageContracts) staffStations.add(new StationViewModel("contracts", "Hợp đồng", vm.activeContracts, "blue"));
            if (vm.canManageRepairs) staffStations.add(new StationViewModel("repairs", "Sửa chữa", openRepairs, "amber"));
            if (vm.canSeePayments) staffStations.add(new StationViewModel("payments", "Công nợ", unpaidCount, "green"));
            vm.stations = List.copyOf(staffStations);

            if (vm.canReviewRegistrations) {
                registrationRepo.findAllByOrderBySubmittedAtDesc().stream()
                        .filter(r -> "pending".equals(r.getStatus())).limit(4)
                        .forEach(r -> vm.tasks.add(new DashboardTaskViewModel(
                                r.getStudent().getUser().getFullName(),
                                r.getRegistrationCode() + " · " + (r.getPreferredRoomType() != null ? r.getPreferredRoomType() : "Chưa chọn loại phòng"),
                                "Chờ duyệt", "/Dormitory/Workspace?section=registrations")));
            }
            if (vm.canManageRepairs) {
                repairRepo.findAllByOrderByReportedAtDesc().stream()
                        .filter(rp -> "submitted".equals(rp.getStatus()) || "accepted".equals(rp.getStatus())).limit(2)
                        .forEach(rp -> vm.tasks.add(new DashboardTaskViewModel(
                                rp.getTitle(), rp.getRequestCode() + " · " + KtxUtil.statusText(rp.getPriority()),
                                KtxUtil.statusText(rp.getStatus()), "/Dormitory/Workspace?section=repairs")));
            }
            if (vm.canSeePayments) vm.tasks.add(new DashboardTaskViewModel(
                    "Đối soát hóa đơn", "Số dư chưa thu " + KtxUtil.formatMoney(vm.outstanding) + " ₫",
                    vm.outstanding.compareTo(BigDecimal.ZERO) > 0 ? "Cần theo dõi" : "Đã cân đối",
                    "/Dormitory/Workspace?section=payments"));
        }

        if (vm.canManageRooms || vm.isStudent) {
            List<Contract> reservingContracts = contractRepo.findAll().stream()
                    .filter(c -> Set.of("active", "draft").contains(c.getStatus()))
                    .toList();
            Set<Long> reservedBedIds = reservingContracts.stream().map(Contract::getBedId).collect(Collectors.toSet());
            vm.availableBeds = (int) bedRepo.findByStatus("available").stream()
                    .filter(b -> b.getRoom() != null && "available".equals(b.getRoom().getStatus()))
                    .filter(b -> b.getRoom().getBuilding() != null && b.getRoom().getBuilding().isActive())
                    .filter(b -> !reservedBedIds.contains(b.getId())).count();
        }
        if (!vm.isStudent && vm.canManageRooms) {
            List<Room> rooms = roomRepo.findAll();
            List<Bed> beds = bedRepo.findAll();
            List<Contract> contracts = contractRepo.findAll();
            Map<Long, Contract> contractByBed = contracts.stream()
                    .filter(c -> c.getBedId() != null && Set.of("active", "draft").contains(c.getStatus()))
                    .collect(Collectors.toMap(Contract::getBedId, c -> c, (first, ignored) -> first));
            for (Building building : buildingRepo.findAllByOrderByCodeAsc()) {
                List<Room> buildingRooms = rooms.stream().filter(r -> building.getId().equals(r.getBuildingId())).toList();
                Set<Long> roomIds = buildingRooms.stream().map(Room::getId).collect(Collectors.toSet());
                List<Bed> buildingBeds = beds.stream().filter(b -> roomIds.contains(b.getRoomId())).toList();
                BuildingOccupancyStat stat = new BuildingOccupancyStat();
                stat.buildingName = building.getName();
                stat.buildingCode = building.getCode();
                stat.totalRooms = buildingRooms.size();
                stat.capacity = buildingRooms.stream().filter(r -> r.getCapacity() != null).mapToInt(Room::getCapacity).sum();
                stat.occupants = (int) buildingBeds.stream().map(b -> contractByBed.get(b.getId()))
                        .filter(Objects::nonNull).filter(c -> "active".equals(c.getStatus()))
                        .filter(c -> occupancyRepo.findByContractId(c.getId()).map(o -> o.getCheckedInAt() != null && o.getCheckedOutAt() == null).orElse(false)).count();
                stat.reserved = (int) buildingBeds.stream().map(b -> contractByBed.get(b.getId()))
                        .filter(Objects::nonNull).filter(c -> "draft".equals(c.getStatus())).count();
                stat.available = (int) buildingBeds.stream().filter(b -> "available".equals(b.getStatus()))
                        .filter(b -> !contractByBed.containsKey(b.getId()))
                        .filter(b -> "available".equals(rooms.stream().filter(r -> r.getId().equals(b.getRoomId())).findFirst().map(Room::getStatus).orElse("inactive")))
                        .count();
                stat.rate = stat.capacity > 0 ? Math.round((stat.occupants * 1000.0) / stat.capacity) / 10.0 : 0;
                vm.buildingStats.add(stat);
            }
        }
        return vm;
    }

    public Contract getContractForView(Long id, CustomUserPrincipal user) {
        Contract contract = contractRepo.findById(id)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy hợp đồng."));
        if (!user.isStudent() && !user.hasPermission("contracts.manage") && !user.hasPermission("checkin.manage")
                && !user.hasPermission("payments.manage")) throw new AccessDeniedException("Bạn không có quyền xem hợp đồng này.");
        if (user.isStudent() && !contract.getStudent().getUserId().equals(user.getUserId())) {
            throw new AccessDeniedException("Bạn không có quyền xem hợp đồng này.");
        }
        return contract;
    }

    public List<DepositTransaction> getContractDeposits(Long contractId) {
        return depositRepo.findByContractId(contractId).stream()
                .sorted(Comparator.comparing(DepositTransaction::getTransactionDate,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();
    }

    public record ProtectedFile(Path path, String contentType) {}
    public record ProtectedDocument(Path path, String contentType, String originalName) {}

    public ProtectedFile getRegistrationProof(Long id, CustomUserPrincipal user) {
        RoomRegistration registration = registrationRepo.findById(id).orElseThrow();
        if (user.isStudent()) {
            if (!registration.getStudent().getUserId().equals(user.getUserId())) throw new AccessDeniedException("Không có quyền xem minh chứng này.");
        } else if (!user.hasPermission("registrations.review")) {
            throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền xem minh chứng.");
        }
        String saved = KtxUtil.extractNoteField(registration.getNote(), "[Minh chứng:");
        String filename = saved == null ? "" : Paths.get(saved.replace('\\', '/')).getFileName().toString();
        String extension = filename.contains(".") ? filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        String contentType = switch (extension) {
            case "pdf" -> "application/pdf";
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            default -> throw new IllegalStateException("Không tìm thấy file minh chứng hợp lệ.");
        };
        Path root = Paths.get("App_Data", "uploads", "proofs").toAbsolutePath().normalize();
        Path file = root.resolve(filename).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            Path legacy = Paths.get("src", "main", "resources", "static", "uploads", "proofs").toAbsolutePath().normalize();
            file = legacy.resolve(filename).normalize();
            if (!file.startsWith(legacy) || !Files.isRegularFile(file)) throw new IllegalStateException("Không tìm thấy file minh chứng.");
        }
        return new ProtectedFile(file, contentType);
    }

    public ProtectedDocument getUtilityReadingPhoto(Long id, CustomUserPrincipal user) throws IOException {
        if (user.isStudent()) {
            Long allowed = hasColumn("service_usages", "utility_reading_id")
                    ? jdbcTemplate.queryForObject("""
                        SELECT COUNT(*) FROM service_usages su JOIN contracts c ON c.id=su.contract_id
                        JOIN students s ON s.id=c.student_id WHERE su.utility_reading_id=? AND s.user_id=?
                        """, Long.class, id, user.getUserId())
                    : jdbcTemplate.queryForObject("""
                        SELECT COUNT(*) FROM utility_readings ur JOIN service_usages su ON su.id=ur.service_usage_id
                        JOIN contracts c ON c.id=su.contract_id JOIN students s ON s.id=c.student_id
                        WHERE ur.id=? AND s.user_id=?
                        """, Long.class, id, user.getUserId());
            if (allowed == null || allowed == 0) throw new AccessDeniedException("Bạn không có quyền xem ảnh công tơ này.");
        } else if (!user.hasPermission("utilities.manage")) {
            throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền xem ảnh công tơ.");
        }
        Document document = documentRepo.findByEntityTypeAndEntityId("utility_reading", id)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy ảnh chốt công tơ."));
        Path root = Paths.get("App_Data", "uploads", "utility-readings").toAbsolutePath().normalize();
        Path file = root.resolve(Paths.get(document.getStorageKey().replace('\\', '/')).getFileName()).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) throw new IllegalStateException("Không tìm thấy tệp ảnh công tơ.");
        return new ProtectedDocument(file, document.getMimeType() == null ? "application/octet-stream" : document.getMimeType(), document.getOriginalName());
    }

    private boolean hasColumn(String table, String column) {
        try {
            return jdbcTemplate.execute((org.springframework.jdbc.core.ConnectionCallback<Boolean>) connection -> {
                try (var columns = connection.getMetaData().getColumns(connection.getCatalog(), null, table, column)) {
                    if (columns.next()) return true;
                }
                try (var columns = connection.getMetaData().getColumns(connection.getCatalog(), null, table.toUpperCase(Locale.ROOT), column.toUpperCase(Locale.ROOT))) {
                    return columns.next();
                }
            });
        } catch (Exception ex) {
            return false;
        }
    }

    public Map<String, Object> getInvoiceForView(Long id, CustomUserPrincipal user) {
        if (!user.isStudent() && !user.hasPermission("payments.manage") && !user.hasPermission("reports.view"))
            throw new AccessDeniedException("Bạn không có quyền xem hóa đơn này.");
        Invoice inv = invoiceRepo.findById(id)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy hóa đơn."));
        if (user.isStudent() && !inv.getContract().getStudent().getUserId().equals(user.getUserId())) {
            throw new AccessDeniedException("Bạn không có quyền xem hóa đơn này.");
        }
        List<InvoiceItem> items = invoiceItemRepo.findByInvoiceId(id);
        boolean modernReadingLink = hasColumn("service_usages", "utility_reading_id");
        Set<Long> utilityPhotoReadingIds = new HashSet<>();
        for (InvoiceItem item : items) {
            if (item.getServiceUsageId() == null) continue;
            Long readingId = modernReadingLink
                    ? jdbcTemplate.query("SELECT utility_reading_id FROM service_usages WHERE id=? AND utility_reading_id IS NOT NULL", rs -> rs.next() ? rs.getLong(1) : null, item.getServiceUsageId())
                    : jdbcTemplate.query("SELECT id FROM utility_readings WHERE service_usage_id=?", rs -> rs.next() ? rs.getLong(1) : null, item.getServiceUsageId());
            item.setUtilityReadingId(readingId);
            if (readingId != null && documentRepo.existsByEntityTypeAndEntityId("utility_reading", readingId)) utilityPhotoReadingIds.add(readingId);
        }
        List<Payment> payments = paymentRepo.findByInvoiceId(id);
        BigDecimal[] bal = invoiceBalancesMap().getOrDefault(id, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
        boolean hasPending = payments.stream().anyMatch(p -> "pending".equals(p.getStatus()));

        Map<String, Object> map = new HashMap<>();
        map.put("invoice", inv);
        map.put("items", items);
        map.put("payments", payments);
        map.put("totalAmount", bal[0]);
        map.put("paidAmount", bal[1]);
        map.put("balanceAmount", bal[2]);
        map.put("hasPendingPayment", hasPending);
        map.put("utilityPhotoReadingIds", utilityPhotoReadingIds);
        return map;
    }

    @Transactional
    public ModuleViewModel buildWorkspace(String section, String station, CustomUserPrincipal user, int page,
                                          String search, String statusFilter, String buildingFilter,
                                          String floorFilter, String priorityFilter) {
        boolean isStudent = user.isStudent();
        boolean isAdmin = !isStudent;
        requireSectionAccess(section, user);
        if (isStudent && !Set.of("rooms", "registrations", "contracts", "services", "repairs",
                "rules", "payments", "deposits", "violations", "notifications").contains(section)) {
            throw new AccessDeniedException("Sinh viên không có quyền truy cập mục này.");
        }
        if ("users".equals(section) && !isAdmin) {
            throw new AccessDeniedException("Chỉ quản trị hệ thống mới có quyền truy cập.");
        }
        if ("users".equals(section)) {
            if (!user.hasPermission("users.manage") && !user.hasPermission("roles.manage"))
                throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền quản lý người dùng hoặc vai trò.");
            if ("roles".equals(station) && !user.hasPermission("roles.manage"))
                throw new AccessDeniedException("Tài khoản của bạn không được cấp quyền quản lý vai trò.");
            if (!user.hasPermission("users.manage") && user.hasPermission("roles.manage")) station = "roles";
        }

        Long studentId = isStudent ? ensureStudent(user).getId() : null;
        ModuleViewModel model;

        switch (section) {
            case "rooms" -> model = buildRoomsSection(isStudent, user, page, search, statusFilter, buildingFilter, floorFilter);
            case "beds" -> model = buildBedsSection();
            case "buildings" -> model = buildBuildingsSection();
            case "registrations" -> model = buildRegistrationsSection(studentId, isStudent, isAdmin, page, search, statusFilter, priorityFilter);
            case "contracts" -> model = buildContractsSection(studentId, isStudent, isAdmin);
            case "services" -> model = buildServicesSection(studentId, isStudent, isAdmin);
            case "repairs" -> model = buildRepairsSection(studentId, isStudent, isAdmin);
            case "rules" -> model = buildRulesSection(studentId, isStudent, isAdmin);
            case "payments" -> model = buildPaymentsSection(studentId, isStudent, isAdmin);
            case "deposits" -> model = buildDepositsSection(studentId, isStudent, isAdmin);
            case "refunds" -> model = buildRefundsSection(studentId, isStudent, isAdmin);
            case "assets" -> model = buildAssetsSection();
            case "meters" -> model = buildMetersSection();
            case "utilities" -> model = buildUtilitiesSection();
            case "violations" -> model = buildViolationsSection(studentId, isStudent, isAdmin);
            case "notifications" -> model = buildNotificationsSection(user.getUserId(), isAdmin);
            case "reports" -> model = buildReportsSection();
            case "users" -> model = buildUsersSection(station, user);
            default -> throw new IllegalStateException("Mục không tồn tại.");
        }

        model.section = section;
        model.activeStation = station;
        model.canManageContracts = !isStudent && user.hasPermission("contracts.manage");
        if (!isStudent) {
            model.rows.forEach(r -> {
                r.actions = r.actions == null ? new ArrayList<>() : new ArrayList<>(r.actions);
                r.actions.removeIf(action -> {
                String permission = permissionForOperation(action.operation);
                return permission != null && !user.hasPermission(permission);
                });
            });
            if ("payments".equals(section) && !user.hasPermission("payments.manage")) {
                model.formTitle = null;
                model.fields.clear();
            }
        }
        if (!Set.of("rooms", "registrations").contains(section)
                && !("users".equals(section) && "roles".equals(station))) {
            applyGenericFilters(model, page, search, statusFilter);
        }
        return model;
    }

    private void applyGenericFilters(ModuleViewModel model, int requestedPage, String search, String statusFilter) {
        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        String selectedStatus = statusFilter == null || "all".equalsIgnoreCase(statusFilter)
                ? "" : statusFilter.trim();
        List<ModuleRowViewModel> allRows = model.rows == null ? List.of() : model.rows;
        model.filterStatusOptions = allRows.stream().map(r -> r.state).filter(Objects::nonNull).filter(s -> !s.isBlank())
                .distinct().sorted(String.CASE_INSENSITIVE_ORDER)
                .map(s -> new SelectOptionViewModel(s, KtxUtil.statusText(s))).toList();
        List<ModuleRowViewModel> filtered = allRows.stream()
                .filter(r -> query.isEmpty() || (String.join(" ", r.cells) + " " + Objects.toString(r.state, ""))
                        .toLowerCase(Locale.ROOT).contains(query))
                .filter(r -> selectedStatus.isEmpty() || selectedStatus.equalsIgnoreCase(Objects.toString(r.state, "")))
                .toList();
        int size = 25;
        int pageCount = Math.max(1, (int) Math.ceil(filtered.size() / (double) size));
        int page = Math.max(1, Math.min(requestedPage, pageCount));
        int from = Math.min((page - 1) * size, filtered.size());
        model.rows = new ArrayList<>(filtered.subList(from, Math.min(from + size, filtered.size())));
        model.filterQuery = search == null ? "" : search;
        model.filterStatus = selectedStatus;
        model.totalCount = filtered.size();
        model.page = page;
        model.pageCount = pageCount;
        model.countLabel = filtered.size() + " mục";
    }

    private ModuleViewModel build(String section, String title, String desc, List<String> cols, List<ModuleRowViewModel> rows,
                                  String formTitle, String formHelp, List<FormFieldViewModel> fields) {
        ModuleViewModel m = new ModuleViewModel();
        m.section = section;
        m.title = title;
        m.description = desc;
        m.countLabel = rows.size() + " mục";
        m.columns = new ArrayList<>(cols);
        m.rows = rows;
        int cellCount = rows == null || rows.isEmpty() ? -1 : rows.stream().mapToInt(r -> r.cells == null ? 0 : r.cells.size()).max().orElse(0);
        if (cellCount >= 0 && m.columns.size() == cellCount + 1) {
            String lastHeader = m.columns.get(m.columns.size() - 1).trim().toLowerCase(Locale.ROOT);
            if (Set.of("trạng thái", "tình trạng").contains(lastHeader)) m.columns.remove(m.columns.size() - 1);
        }
        m.formTitle = formTitle;
        m.formHelp = formHelp;
        m.fields = fields != null ? fields : new ArrayList<>();
        return m;
    }

    private ModuleRowViewModel row(long id, List<String> cells, String state, List<RowActionViewModel> actions) {
        ModuleRowViewModel r = new ModuleRowViewModel();
        r.id = id;
        r.cells = cells;
        r.state = state;
        r.actions = actions != null ? actions : new ArrayList<>();
        return r;
    }

    private ModuleViewModel buildRoomsSection(boolean isStudent, CustomUserPrincipal user, int requestedPage,
                                               String search, String statusFilter, String buildingFilter,
                                               String floorFilter) {
        List<Room> allRooms = roomRepo.findAllByOrderByBuildingIdAscFloorNumberAscRoomNumberAsc();
        if (isStudent) {
            allRooms = allRooms.stream().filter(r -> "available".equals(r.getStatus())
                    && r.getBuilding() != null && r.getBuilding().isActive()).toList();
        }

        boolean canManageRooms = !isStudent && user.hasPermission("rooms.manage");
        boolean canManageBeds = !isStudent && user.hasPermission("beds.manage");
        boolean canViewResidentDetails = !isStudent
                && (user.hasPermission("contracts.manage") || user.hasPermission("checkin.manage"));
        Map<Long, Contract> checkedInContractByBed = new HashMap<>();
        if (canViewResidentDetails) {
            Map<Long, OccupancyRecord> occupancyByContract = occupancyRepo.findAll().stream()
                    .collect(Collectors.toMap(OccupancyRecord::getContractId, o -> o, (a, b) -> a));
            contractRepo.findByStatus("active").stream().filter(c -> {
                OccupancyRecord occupancy = occupancyByContract.get(c.getId());
                return occupancy != null && occupancy.getCheckedInAt() != null && occupancy.getCheckedOutAt() == null;
            }).forEach(c -> checkedInContractByBed.putIfAbsent(c.getBedId(), c));
        }
        Set<Long> reservedBedIds = contractRepo.findAll().stream()
                .filter(c -> Set.of("active", "draft").contains(c.getStatus()))
                .map(Contract::getBedId).collect(Collectors.toSet());

        String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        String selectedBuilding = buildingFilter == null || "all".equalsIgnoreCase(buildingFilter)
                ? "" : buildingFilter.trim();
        String selectedFloor = floorFilter == null || "all".equalsIgnoreCase(floorFilter)
                ? "" : floorFilter.trim();
        String selectedStatus = statusFilter == null || "all".equalsIgnoreCase(statusFilter)
                ? "" : statusFilter.trim().toLowerCase(Locale.ROOT);

        List<SelectOptionViewModel> roomBuildings = buildingRepo.findAllByOrderByCodeAsc().stream()
                .map(b -> new SelectOptionViewModel(b.getCode(), b.getName())).toList();
        List<SelectOptionViewModel> roomFloors = allRooms.stream().map(Room::getFloorNumber).filter(Objects::nonNull)
                .distinct().sorted().map(f -> new SelectOptionViewModel(f.toString(), f.toString())).toList();

        List<Room> filteredRooms = allRooms.stream()
                .filter(r -> selectedBuilding.isEmpty() || (r.getBuilding() != null && selectedBuilding.equals(r.getBuilding().getCode())))
                .filter(r -> selectedFloor.isEmpty() || (r.getFloorNumber() != null && selectedFloor.equals(r.getFloorNumber().toString())))
                .filter(r -> query.isEmpty() || ((r.getRoomNumber() != null && r.getRoomNumber().toLowerCase(Locale.ROOT).contains(query))
                        || (r.getBuilding() != null && ((r.getBuilding().getCode() != null && r.getBuilding().getCode().toLowerCase(Locale.ROOT).contains(query))
                        || (r.getBuilding().getName() != null && r.getBuilding().getName().toLowerCase(Locale.ROOT).contains(query))))))
                .filter(r -> switch (selectedStatus) {
                    case "avail" -> "available".equals(r.getStatus()) && r.getBuilding() != null && r.getBuilding().isActive()
                            && r.getBeds().stream().anyMatch(b -> "available".equals(b.getStatus()) && !reservedBedIds.contains(b.getId()));
                    case "full" -> !Set.of("closed", "maintenance", "inactive").contains(r.getStatus())
                            && r.getBeds().stream().noneMatch(b -> "available".equals(b.getStatus()) && !reservedBedIds.contains(b.getId()));
                    case "closed" -> "closed".equals(r.getStatus()) || r.getBuilding() == null || !r.getBuilding().isActive();
                    case "maint" -> "maintenance".equals(r.getStatus());
                    case "inactive" -> "inactive".equals(r.getStatus());
                    default -> true;
                })
                .sorted(Comparator.comparing((Room r) -> r.getBuilding() != null ? r.getBuilding().getCode() : "")
                        .thenComparing(r -> r.getFloorNumber() != null ? r.getFloorNumber() : 0)
                        .thenComparing(Room::getRoomNumber, Comparator.nullsLast(String::compareTo)))
                .toList();

        int roomTotalCount = filteredRooms.size();
        int roomPageSize = 25;
        int roomPageCount = Math.max(1, (int) Math.ceil(roomTotalCount / (double) roomPageSize));
        int roomPage = Math.max(1, Math.min(requestedPage, roomPageCount));
        int roomFrom = Math.min((roomPage - 1) * roomPageSize, roomTotalCount);
        allRooms = filteredRooms.subList(roomFrom, Math.min(roomFrom + roomPageSize, roomTotalCount));

        Map<Building, List<Room>> byBuilding = allRooms.stream()
                .collect(Collectors.groupingBy(Room::getBuilding, LinkedHashMap::new, Collectors.toList()));

        List<RoomMatrixGroupViewModel> groups = new ArrayList<>();
        for (Map.Entry<Building, List<Room>> bg : byBuilding.entrySet()) {
            RoomMatrixGroupViewModel g = new RoomMatrixGroupViewModel();
            g.buildingName = bg.getKey().getName();
            g.buildingCode = bg.getKey().getCode();
            g.buildingActive = bg.getKey().isActive();

            Map<Integer, List<Room>> byFloor = bg.getValue().stream()
                    .collect(Collectors.groupingBy(r -> r.getFloorNumber() != null ? r.getFloorNumber() : 1,
                            TreeMap::new, Collectors.toList()));

            for (Map.Entry<Integer, List<Room>> fg : byFloor.entrySet()) {
                FloorMatrixViewModel f = new FloorMatrixViewModel();
                f.floorNumber = fg.getKey();
                for (Room r : fg.getValue()) {
                    RoomCardViewModel rc = new RoomCardViewModel();
                    rc.id = r.getId();
                    rc.buildingId = r.getBuildingId();
                    rc.roomNumber = r.getRoomNumber();
                    rc.floorNumber = r.getFloorNumber();
                    rc.roomType = r.getRoomType() != null ? r.getRoomType() : "Tiêu chuẩn";
                    rc.capacity = r.getCapacity();
                    rc.buildingActive = bg.getKey().isActive();
                    rc.availableBeds = (int) r.getBeds().stream()
                            .filter(b -> "available".equals(b.getStatus()) && !reservedBedIds.contains(b.getId())).count();
                    rc.monthlyPrice = r.getMonthlyPrice();
                    rc.status = r.getStatus();
                    if (!bg.getKey().isActive() && !"inactive".equals(rc.status) && !"maintenance".equals(rc.status)) rc.status = "closed";
                    else if ("available".equals(rc.status) && rc.availableBeds == 0) rc.status = "full";
                    rc.hasAssignedBeds = r.getBeds().stream().anyMatch(b -> "occupied".equals(b.getStatus())
                            || reservedBedIds.contains(b.getId()));
                    rc.canOpenRoom = bg.getKey().isActive() && !"inactive".equals(rc.status)
                            && Set.of("closed", "maintenance").contains(rc.status)
                            && r.getBeds().stream().anyMatch(b -> "available".equals(b.getStatus()) && !reservedBedIds.contains(b.getId()));
                    rc.canCloseRoom = Set.of("available", "full").contains(rc.status);
                    rc.canSetMaintenance = !Set.of("inactive", "maintenance").contains(rc.status) && !rc.hasAssignedBeds;
                    rc.canAddBed = bg.getKey().isActive() && !"inactive".equals(rc.status) && r.getCapacity() < 16;
                    rc.genderTarget = "B".equals(bg.getKey().getCode()) ? "Nữ" : "Nam";
                    rc.amenities = r.getCapacity() <= 4
                            ? List.of("Điều hòa", "Nóng lạnh", "Wifi", "Bàn học", "Tủ đồ")
                            : List.of("Quạt trần", "Wifi", "Tủ cá nhân");

                    List<Bed> sortedBeds = r.getBeds().stream()
                            .sorted(Comparator.comparing(Bed::getBedNumber)).toList();
                    int idx = 0;
                    for (Bed b : sortedBeds) {
                        BedCardViewModel bc = new BedCardViewModel();
                        bc.id = b.getId();
                        bc.bedNumber = b.getBedNumber();
                        bc.status = b.getStatus();
                        if ("available".equals(bc.status) && reservedBedIds.contains(b.getId())) bc.status = "reserved";
                        bc.position = (idx % 2 == 0) ? "Tầng 1 (Dưới)" : "Tầng 2 (Trên)";
                        bc.proximity = idx < 2 ? "Gần cửa sổ" : "Khu vực giữa";
                        Contract c = canViewResidentDetails ? checkedInContractByBed.get(b.getId()) : null;
                        if (c != null) {
                            bc.occupantName = c.getStudent().getUser().getFullName();
                            bc.occupantCode = c.getStudent().getStudentCode();
                            bc.occupantFaculty = c.getStudent().getFaculty() != null ? c.getStudent().getFaculty() : "Sinh viên nội trú";
                            bc.occupantPhone = c.getStudent().getUser().getPhone() != null ? c.getStudent().getUser().getPhone() : "Đang cập nhật";
                            bc.occupantEmail = c.getStudent().getUser().getEmail() != null ? c.getStudent().getUser().getEmail() : "—";
                            bc.occupantContract = c.getContractCode();
                            bc.startDate = c.getStartDate().toString();
                            bc.endDate = c.getEndDate().toString();

                            ResidentStudentViewModel rs = new ResidentStudentViewModel();
                            rs.studentId = c.getStudentId();
                            rs.studentCode = c.getStudent().getStudentCode();
                            rs.fullName = c.getStudent().getUser().getFullName();
                            rs.bedNumber = b.getBedNumber();
                            rs.gender = "female".equals(c.getStudent().getGender()) ? "Nữ" : "Nam";
                            rs.faculty = c.getStudent().getFaculty();
                            rs.courseYear = c.getStudent().getCourseYear();
                            rs.phone = c.getStudent().getUser().getPhone();
                            rs.email = c.getStudent().getUser().getEmail();
                            rs.contractCode = c.getContractCode();
                            rs.startDate = c.getStartDate().toString();
                            rs.endDate = c.getEndDate().toString();
                            rc.students.add(rs);
                        }
                        rc.beds.add(bc);
                        idx++;
                    }
                    f.rooms.add(rc);
                }
                g.floors.add(f);
            }
            groups.add(g);
        }

        List<SelectOptionViewModel> bOpts = buildingRepo.findAllByOrderByCodeAsc().stream()
                .map(b -> new SelectOptionViewModel(b.getId().toString(), b.getName())).toList();

        List<FormFieldViewModel> fields = canManageRooms ? List.of(
                new FormFieldViewModel("buildingId", "Tòa nhà", "select", true, bOpts),
                new FormFieldViewModel("roomNumber", "Số phòng (tự tăng)", "text", false, null, nextRoomNumber()),
                new FormFieldViewModel("floor", "Tầng", "number", true, null, "1"),
                new FormFieldViewModel("roomType", "Loại phòng (chọn hoặc tự nhập)", "datalist", true, List.of(
                        new SelectOptionViewModel("4 người", "4 người"),
                        new SelectOptionViewModel("6 người", "6 người"),
                        new SelectOptionViewModel("2 người VIP", "2 người VIP"),
                        new SelectOptionViewModel("8 người", "8 người")
                ), "4 người"),
                new FormFieldViewModel("capacity", "Số giường (1-16)", "number", true, null, "4"),
                new FormFieldViewModel("price", "Giá/tháng (₫)", "number", true, null, "650000")
        ) : List.of();

        ModuleViewModel vm = build("rooms", "Ma trận Phòng & Giường",
                "Sơ đồ trực quan từng tòa nhà, tầng, phòng và chi tiết trạng thái giường",
                List.of(), List.of(),
                canManageRooms ? "Thêm phòng mới" : null,
                canManageRooms ? "Mã phòng được gợi ý tự động (có thể bỏ trống để tự sinh theo tòa/tầng). Hệ thống tự sinh giường G01..Gnn." : null,
                fields);
        vm.roomGroups = groups;
        vm.countLabel = roomTotalCount + " phòng";
        vm.totalCount = roomTotalCount;
        vm.page = roomPage;
        vm.pageCount = roomPageCount;
        vm.filterQuery = search == null ? "" : search;
        vm.filterStatus = selectedStatus;
        vm.filterBuilding = selectedBuilding;
        vm.filterFloor = selectedFloor;
        vm.roomFilterBuildings = roomBuildings;
        vm.roomFilterFloors = roomFloors;
        vm.buildingOptions = bOpts;
        vm.canManageRooms = canManageRooms;
        vm.canManageBeds = canManageBeds;
        vm.canViewResidentDetails = canViewResidentDetails;
        return vm;
    }

    private ModuleViewModel buildBedsSection() {
        List<Contract> contracts = contractRepo.findAll();
        List<ModuleRowViewModel> rows = bedRepo.findAll().stream()
                .sorted(Comparator.comparing((Bed bed) -> bed.getRoom().getBuilding().getCode(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(bed -> bed.getRoom().getRoomNumber(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Bed::getBedNumber, String.CASE_INSENSITIVE_ORDER))
                .map(bed -> {
                    Long bedId = bed.getId();
                    boolean reserved = contracts.stream().anyMatch(c -> bedId.equals(c.getBedId())
                            && Set.of("active", "draft").contains(c.getStatus()));
                    boolean hasHistory = contracts.stream().anyMatch(c -> bedId.equals(c.getBedId())) || hasAnyBedOffer(bedId);
                    boolean hasOpenOffer = hasOpenBedOffer(bedId);
                    List<RowActionViewModel> actions = new ArrayList<>();
                    if (!hasHistory) actions.add(new RowActionViewModel("Sửa mã", "bed-edit", true));
                    if (!reserved && !hasOpenOffer) {
                        if ("available".equals(bed.getStatus())) {
                            actions.add(new RowActionViewModel("Bảo trì", "bed-maintenance", false));
                            actions.add(new RowActionViewModel("Ngừng sử dụng", "bed-deactivate", false));
                        } else if ("maintenance".equals(bed.getStatus())) {
                            actions.add(new RowActionViewModel("Mở giường", "bed-open", true));
                            actions.add(new RowActionViewModel("Ngừng sử dụng", "bed-deactivate", false));
                        } else if ("inactive".equals(bed.getStatus()) || "occupied".equals(bed.getStatus())) {
                            actions.add(new RowActionViewModel("Mở giường", "bed-open", true));
                        }
                        if ("inactive".equals(bed.getStatus()) && !hasHistory)
                            actions.add(new RowActionViewModel("Xóa", "bed-delete", false));
                    }
                    String contractState = reserved ? "Đang được giữ / có hợp đồng"
                            : hasOpenOffer ? "Có đề nghị giường đang chờ" : "Không có hợp đồng hoặc đề nghị đang chờ";
                    ModuleRowViewModel result = row(bedId,
                            List.of(bed.getBedNumber(), bed.getRoom().getBuilding().getName() + " · " + bed.getRoom().getRoomNumber(),
                                    bed.getRoom().getFloorNumber() == null ? "—" : bed.getRoom().getFloorNumber().toString(), contractState),
                            KtxUtil.statusText(bed.getStatus()), actions);
                    result.bedNumber = bed.getBedNumber();
                    return result;
                }).toList();
        List<SelectOptionViewModel> roomOptions = roomRepo.findAllByOrderByBuildingIdAscFloorNumberAscRoomNumberAsc().stream()
                .filter(room -> !"inactive".equals(room.getStatus()) && room.getBuilding() != null && room.getBuilding().isActive())
                .map(room -> new SelectOptionViewModel(room.getId().toString(), room.getBuilding().getCode() + " · "
                        + room.getRoomNumber() + " (" + bedRepo.findByRoomId(room.getId()).size() + "/" + room.getCapacity() + " giường)"))
                .toList();
        return build("beds", "Quản lý giường", "Thêm, sửa mã, bảo trì, mở lại hoặc ngừng giường; lịch sử hợp đồng và đề nghị được giữ nguyên.",
                List.of("Mã giường", "Tòa / phòng", "Tầng", "Hợp đồng"), rows,
                "Thêm giường", "Chọn phòng đang hoạt động và đặt mã duy nhất cho giường mới.",
                List.of(new FormFieldViewModel("roomId", "Phòng", "select", true, roomOptions),
                        new FormFieldViewModel("bedNumber", "Mã giường", "text", true, null)));
    }

    private ModuleViewModel buildBuildingsSection() {
        List<ModuleRowViewModel> rows = buildingRepo.findAllByOrderByCodeAsc().stream()
                .map(b -> row(b.getId(), List.of(b.getCode(), b.getName(), b.getAddress() != null ? b.getAddress() : "—"),
                        b.isActive() ? "Đang hoạt động" : "Ngưng", List.of(
                                new RowActionViewModel(b.isActive() ? "Khóa" : "Mở lại", "building-toggle", false),
                                new RowActionViewModel("Sửa", "building-edit", false),
                                new RowActionViewModel("Xóa", "building-delete", false))))
                .toList();
        return build("buildings", "Tòa nhà", "Danh sách tòa nhà KTX",
                List.of("Mã tòa", "Tên tòa", "Địa chỉ", "Trạng thái"), rows,
                "Thêm tòa nhà mới", "Mã tòa được tự động gợi ý tăng/giảm theo danh sách hiện có.",
                List.of(
                        new FormFieldViewModel("code", "Mã tòa (tự tăng)", "text", true, null, nextBuildingCode()),
                        new FormFieldViewModel("name", "Tên tòa", "text", true, null, "Nhà " + nextBuildingCode()),
                        new FormFieldViewModel("address", "Địa chỉ", "text", false, null, "Khu nội trú · Cơ sở chính"),
                        new FormFieldViewModel("description", "Mô tả", "textarea", false, null)
                ));
    }

    private ModuleViewModel buildRegistrationsSection(Long studentId, boolean isStudent, boolean isAdmin,
                                                       int requestedPage, String search, String statusFilter,
                                                       String priorityFilter) {
        List<RoomRegistration> list = isStudent
                ? registrationRepo.findByStudentIdOrderBySubmittedAtDesc(studentId)
                : registrationRepo.findAllByOrderBySubmittedAtDesc();

        RegistrationStatsViewModel stats = new RegistrationStatsViewModel();
        stats.totalCount = list.size();

        List<RegistrationItemViewModel> items = new ArrayList<>();
        for (RoomRegistration r : list) {
            switch (r.getStatus()) {
                case "pending" -> stats.pendingCount++;
                case "needs_info" -> stats.needsInfoCount++;
                case "waiting_list" -> stats.waitingListCount++;
                case "contracted" -> stats.contractedCount++;
                case "rejected" -> stats.rejectedCount++;
            }
            RegistrationItemViewModel item = new RegistrationItemViewModel();
            item.id = r.getId();
            item.registrationCode = r.getRegistrationCode();
            item.studentId = r.getStudentId();
            item.preferredBuildingId = r.getPreferredBuildingId();
            item.registrationType = r.getRegistrationType();
            item.studentName = r.getStudent().getUser().getFullName();
            item.studentCode = r.getStudent().getStudentCode();
            item.gender = "female".equals(r.getStudent().getGender()) ? "Nữ"
                    : "male".equals(r.getStudent().getGender()) ? "Nam" : "Chưa xác minh";
            item.faculty = r.getStudent().getFaculty() != null ? r.getStudent().getFaculty() : "—";
            item.phone = r.getStudent().getUser().getPhone() != null ? r.getStudent().getUser().getPhone() : "—";
            item.preferredBuildingName = r.getPreferredBuilding() != null ? r.getPreferredBuilding().getName() : "Mọi tòa";
            item.preferredRoomType = r.getPreferredRoomType() != null && !r.getPreferredRoomType().isBlank() ? r.getPreferredRoomType() : "Mọi loại";
            item.startDate = r.getRequestedStartDate();
            item.endDate = r.getRequestedEndDate();
            item.submittedAt = r.getSubmittedAt();
            item.status = r.getStatus();
            item.note = r.getNote();
            item.priorityVerified = r.isPriorityVerified();
            item.score = KtxUtil.calculatePriorityScore(r.getNote(), r.isPriorityVerified());
            item.priorityTag = KtxUtil.calculatePriorityTag(r.getNote());
            item.priorityType = KtxUtil.extractNoteField(r.getNote(), "[Ưu tiên:");
            item.proofUrl = KtxUtil.extractNoteField(r.getNote(), "[Minh chứng:");
            item.bedPositionPref = KtxUtil.extractNoteField(r.getNote(), "[Vị trí:");
            item.floorPref = KtxUtil.extractNoteField(r.getNote(), "[Tầng:");
            item.vehicleInfo = KtxUtil.extractNoteField(r.getNote(), "[Gửi xe:");
            item.emergencyContact = KtxUtil.extractNoteField(r.getNote(), "[Khẩn cấp:");
            item.emergencyContactName = r.getStudent().getEmergencyContactName();
            item.emergencyContactPhone = r.getStudent().getEmergencyContactPhone();
            item.additionalNote = Optional.ofNullable(r.getNote()).orElse("")
                    .replaceAll("\\[[^\\]]*]", "").replaceAll("\\s*·\\s*", " ").trim();
            item.violationsCount = (int) violationRepo.countByStudentId(r.getStudentId());

            reviewRepo.findByRegistrationIdOrderByReviewedAtDesc(r.getId()).stream().findFirst().ifPresent(rv -> {
                item.reviewDecision = rv.getDecision();
                item.reviewComment = rv.getComment();
                item.reviewedAt = rv.getReviewedAt();
                item.reviewerName = rv.getReviewerUser().getFullName();
            });
            contractRepo.findByRegistrationId(r.getId()).ifPresent(c -> {
                item.contractId = c.getId();
                item.contractCode = c.getContractCode();
                if (c.getBed() != null && c.getBed().getRoom() != null) {
                    item.assignedBedInfo = c.getBed().getRoom().getBuilding().getName()
                            + " · P." + c.getBed().getRoom().getRoomNumber() + " · " + c.getBed().getBedNumber();
                }
            });
            items.add(item);
        }

        List<RegistrationAvailableBedOption> availBeds = new ArrayList<>();
        if (isAdmin) {
            Set<Long> reservedBedIds = contractRepo.findAll().stream()
                    .filter(c -> Set.of("active", "draft").contains(c.getStatus()))
                    .map(Contract::getBedId).collect(Collectors.toSet());
            bedRepo.findByStatus("available").stream()
                    .filter(b -> b.getRoom() != null && "available".equals(b.getRoom().getStatus()))
                    .filter(b -> !reservedBedIds.contains(b.getId()))
                    .sorted(Comparator.comparing((Bed b) -> b.getRoom().getBuilding().getCode())
                            .thenComparing(b -> b.getRoom().getRoomNumber())
                            .thenComparing(Bed::getBedNumber))
                    .forEach(b -> {
                        RegistrationAvailableBedOption opt = new RegistrationAvailableBedOption();
                        opt.bedId = b.getId();
                        opt.buildingName = b.getRoom().getBuilding().getName();
                        opt.roomNumber = b.getRoom().getRoomNumber();
                        opt.bedNumber = b.getBedNumber();
                        opt.roomType = b.getRoom().getRoomType() != null ? b.getRoom().getRoomType() : "";
                        opt.monthlyPrice = b.getRoom().getMonthlyPrice();
                        opt.displayLabel = b.getRoom().getBuilding().getCode() + " · P." + b.getRoom().getRoomNumber()
                                + " · " + b.getBedNumber() + " (" + opt.roomType + " - " + KtxUtil.formatMoney(opt.monthlyPrice) + "₫)";
                        availBeds.add(opt);
                    });
        }

        List<SelectOptionViewModel> bOpts = new ArrayList<>();
        bOpts.add(new SelectOptionViewModel("", "Mọi tòa"));
        buildingRepo.findAllByOrderByCodeAsc().stream().filter(Building::isActive)
                .forEach(b -> bOpts.add(new SelectOptionViewModel(b.getId().toString(), b.getName())));

        String query = isStudent || search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        String selectedStatus = isStudent || statusFilter == null || "all".equalsIgnoreCase(statusFilter)
                ? "" : statusFilter.trim().toLowerCase(Locale.ROOT);
        String selectedPriority = isStudent || priorityFilter == null || "all".equalsIgnoreCase(priorityFilter)
                ? "" : priorityFilter.trim().toLowerCase(Locale.ROOT);
        List<RegistrationItemViewModel> filteredItems = items.stream()
                .filter(item -> selectedStatus.isEmpty() || selectedStatus.equalsIgnoreCase(item.status))
                .filter(item -> selectedPriority.isEmpty()
                        || ("priority".equals(selectedPriority) ? !"Tiêu chuẩn".equalsIgnoreCase(item.priorityTag)
                        : selectedPriority.equalsIgnoreCase(item.priorityTag) || selectedPriority.equalsIgnoreCase(item.priorityType)))
                .filter(item -> query.isEmpty() || String.join(" ", item.registrationCode, item.studentCode,
                        item.studentName, item.phone, item.faculty, item.preferredBuildingName,
                        item.preferredRoomType, item.priorityTag, item.priorityType == null ? "" : item.priorityType)
                        .toLowerCase(Locale.ROOT).contains(query))
                .toList();
        int registrationTotalCount = filteredItems.size();
        int registrationPageSize = 25;
        int registrationPageCount = Math.max(1, (int) Math.ceil(registrationTotalCount / (double) registrationPageSize));
        int registrationPage = isStudent ? 1 : Math.max(1, Math.min(requestedPage, registrationPageCount));
        int registrationFrom = Math.min((registrationPage - 1) * registrationPageSize, registrationTotalCount);
        List<RegistrationItemViewModel> pageItems = filteredItems.subList(registrationFrom,
                Math.min(registrationFrom + registrationPageSize, registrationTotalCount));

        ModuleViewModel vm = build("registrations", "Đăng ký & Xét duyệt phòng",
                isStudent ? "Nộp đơn đăng ký ở KTX hoặc gửi đơn đề nghị đổi phòng" : "Thẩm định hồ sơ, chấm điểm ưu tiên và phân bổ giường",
                List.of(), List.of(),
                isStudent ? "Nộp đơn đăng ký phòng" : null,
                null,
                List.of(
                        new FormFieldViewModel("buildingId", "Tòa nhà mong muốn", "select", false, bOpts),
                        new FormFieldViewModel("roomType", "Loại phòng", "select", false, List.of(
                                new SelectOptionViewModel("2 người", "Phòng 2 người"),
                                new SelectOptionViewModel("4 người", "Phòng 4 người"),
                                new SelectOptionViewModel("6 người", "Phòng 6 người"),
                                new SelectOptionViewModel("8 người", "Phòng 8 người")
                        )),
                        new FormFieldViewModel("startDate", "Từ ngày", "date", true, null),
                        new FormFieldViewModel("endDate", "Đến ngày", "date", true, null),
                        new FormFieldViewModel("note", "Ghi chú / Nguyện vọng", "textarea", false, null)
                ));
        vm.registrationStats = stats;
        vm.registrations = pageItems;
        if (isStudent && !pageItems.isEmpty()) vm.myRegistration = pageItems.getFirst();
        vm.availableBedsList = availBeds;
        vm.countLabel = registrationTotalCount + " hồ sơ";
        vm.totalCount = registrationTotalCount;
        vm.page = registrationPage;
        vm.pageCount = registrationPageCount;
        vm.filterQuery = search == null ? "" : search;
        vm.filterStatus = selectedStatus;
        vm.filterPriority = selectedPriority;

        if (isStudent && studentId != null) {
            Contract activeC = contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(studentId, "active").stream().findFirst().orElse(null);
            if (activeC != null && activeC.getBed() != null && activeC.getBed().getRoom() != null) {
                vm.currentResidentInfo = activeC.getBed().getRoom().getBuilding().getName()
                        + " - P." + activeC.getBed().getRoom().getRoomNumber() + " (" + activeC.getBed().getBedNumber() + ")";
                vm.canRequestRoomTransfer = occupancyRepo.findByContractId(activeC.getId())
                        .map(o -> o.getCheckedInAt() != null && o.getCheckedOutAt() == null).orElse(false);
            }
            vm.hasPendingRegistration = list.stream().anyMatch(r ->
                    "pending".equals(r.getStatus()) || "needs_info".equals(r.getStatus()) || "waiting_list".equals(r.getStatus()));
        }
        return vm;
    }

    private ModuleViewModel buildContractsSection(Long studentId, boolean isStudent, boolean isAdmin) {
        List<Contract> contracts = isStudent
                ? contractRepo.findByStudentIdOrderByCreatedAtDesc(studentId)
                : contractRepo.findAllByOrderByCreatedAtDesc();

        ContractStatsViewModel stats = new ContractStatsViewModel();
        stats.totalCount = contracts.size();
        Map<Long, List<RoomAsset>> assetsByRoomId = assetRepo.findAll().stream()
                .collect(Collectors.groupingBy(RoomAsset::getRoomId));
        Map<Long, BigDecimal[]> balances = invoiceBalancesMap();

        List<ModuleRowViewModel> rows = new ArrayList<>();
        for (Contract c : contracts) {
            switch (c.getStatus()) {
                case "active" -> stats.activeCount++;
                case "draft" -> stats.draftCount++;
                case "expired", "terminated", "cancelled" -> stats.expiredCount++;
            }
            List<RowActionViewModel> actions = new ArrayList<>();
            actions.add(new RowActionViewModel("Xem hợp đồng", "view-contract", false));
            OccupancyRecord occupancy = c.getOccupancyRecord();
            boolean checkedIn = occupancy != null && occupancy.getCheckedInAt() != null && occupancy.getCheckedOutAt() == null;
            boolean notCheckedIn = occupancy == null || occupancy.getCheckedInAt() == null;
            if (isStudent) {
                if ("draft".equals(c.getStatus()) && c.getSignedAt() == null) {
                    actions.add(new RowActionViewModel("Ký điện tử", "student-sign", true));
                }
                if ("draft".equals(c.getStatus())) {
                    actions.add(new RowActionViewModel("Nộp tiền cọc", "open-deposits", true));
                }
                if ("active".equals(c.getStatus()) && notCheckedIn) {
                    actions.add(new RowActionViewModel("Xác nhận nhận phòng", "student-checkin", true));
                }
            } else {
                if ("draft".equals(c.getStatus())) {
                    actions.add(new RowActionViewModel("Kích hoạt HĐ", "sign", true));
                    actions.add(new RowActionViewModel("Hủy HĐ", "cancel-contract", false));
                }
                if ("active".equals(c.getStatus()) && notCheckedIn) {
                    actions.add(new RowActionViewModel("Nhận phòng", "checkin", true));
                }
                if ("active".equals(c.getStatus()) && checkedIn) {
                    actions.add(new RowActionViewModel("Trả phòng", "checkout", false));
                }
            }

            String roomInfo = c.getBed() != null && c.getBed().getRoom() != null
                    ? c.getBed().getRoom().getBuilding().getCode() + " · P." + c.getBed().getRoom().getRoomNumber() + " · " + c.getBed().getBedNumber()
                    : "—";
            ModuleRowViewModel contractRow = row(c.getId(), List.of(
                    c.getContractCode(),
                    c.getStudent().getUser().getFullName() + " (" + c.getStudent().getStudentCode() + ")",
                    roomInfo,
                    c.getStartDate() + " → " + c.getEndDate(),
                    KtxUtil.formatMoney(c.getMonthlyPrice()) + " ₫/tháng"
            ), KtxUtil.statusText(c.getStatus()), actions);
            if (c.getBed() != null && c.getBed().getRoom() != null) {
                List<RoomAsset> assets = assetsByRoomId.getOrDefault(c.getBed().getRoomId(), List.of());
                contractRow.roomAssets = assets.stream().map(asset -> {
                    AssetChecklistItemViewModel item = new AssetChecklistItemViewModel();
                    item.id = asset.getId();
                    item.name = asset.getName();
                    item.assetTag = asset.getAssetTag();
                    item.quantity = asset.getQuantity() == null ? 0 : asset.getQuantity();
                    return item;
                }).toList();
            }
            contractRow.depositBalance = c.getDepositTransactions().stream()
                    .filter(d -> "completed".equals(d.getStatus()))
                    .map(d -> "collected".equals(d.getTransactionType()) ? d.getAmount() : d.getAmount().negate())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            contractRow.checkinBaseline = occupancy == null ? null : KtxUtil.conditionSummary(occupancy.getCheckinCondition());
            rows.add(contractRow);
        }

        ModuleViewModel vm = build("contracts", "Hợp đồng & Lưu trú",
                "Quản lý vòng đời hợp đồng: nháp, ký quỹ tiền cọc, nhận phòng và thanh lý",
                List.of("Mã HĐ", "Sinh viên", "Phòng / Giường", "Thời hạn", "Đơn giá", "Trạng thái"),
                rows, null, null, List.of());
        vm.contractStats = stats;
        return vm;
    }

    private ModuleViewModel buildServicesSection(Long studentId, boolean isStudent, boolean isAdmin) {
        if (isStudent) {
            Contract active = contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(studentId, "active").stream().findFirst().orElse(null);
            Map<Long, ServiceSubscription> subByService = active != null
                    ? subscriptionRepo.findByContractId(active.getId()).stream()
                    .filter(s -> "active".equals(s.getStatus()))
                    .collect(Collectors.toMap(ServiceSubscription::getServiceId, s -> s, (a, b) -> a))
                    : Map.of();

            List<ModuleRowViewModel> rows = new ArrayList<>();
            for (ServiceEntity s : serviceRepo.findAllByOrderByNameAsc()) {
                if (!s.isActive() || s.isMetered()) continue;
                ServiceSubscription sub = subByService.get(s.getId());
                List<RowActionViewModel> actions = sub != null
                        ? List.of(new RowActionViewModel("− Số lượng", "sub-qty-down", false),
                                  new RowActionViewModel("+ Số lượng", "sub-qty-up", false),
                                  new RowActionViewModel("Hủy gói", "unsubscribe", false))
                        : List.of(new RowActionViewModel("Đăng ký gói", "subscribe", true));
                rows.add(row(sub != null ? sub.getId() : s.getId(),
                        List.of(s.getCode(), s.getName(), KtxUtil.formatMoney(s.getUnitPrice()) + " ₫/" + s.getUnit()),
                        sub != null ? "Đang sử dụng" : "Chưa đăng ký", actions));
            }
            return build("services", "Dịch vụ KTX", "Đăng ký hoặc hủy các gói dịch vụ đi kèm hợp đồng",
                    List.of("Mã DV", "Tên dịch vụ", "Đơn giá", "Trạng thái"), rows, null, null, List.of());
        } else {
            List<ModuleRowViewModel> rows = serviceRepo.findAllByOrderByNameAsc().stream()
                    .map(s -> row(s.getId(),
                            List.of(s.getCode(), s.getName(), KtxUtil.formatMoney(s.getUnitPrice()) + " ₫/" + s.getUnit(),
                                    s.isMetered() ? "Theo chỉ số công tơ" : "Trọn gói tháng"),
                            s.isActive() ? "Đang cung cấp" : "Tạm ngưng", List.of(
                                    new RowActionViewModel(s.isActive() ? "Tạm ngưng" : "Mở lại", "service-toggle", false),
                                    new RowActionViewModel("+10.000 ₫", "service-price-up", false),
                                    new RowActionViewModel("−10.000 ₫", "service-price-down", false),
                                    new RowActionViewModel("Xóa", "service-delete", false))))
                    .toList();
            return build("services", "Danh mục Dịch vụ", "Quản lý bảng giá và loại hình dịch vụ KTX",
                    List.of("Mã DV", "Tên dịch vụ", "Đơn giá", "Hình thức", "Trạng thái"), rows,
                    "Thêm dịch vụ mới", "Chọn nhanh từ mẫu dịch vụ có sẵn ở trên hoặc tự nhập; mã dịch vụ tự động tăng/giảm khi xóa.",
                    List.of(
                            new FormFieldViewModel("code", "Mã dịch vụ (tự tăng)", "text", true, null, nextServiceCode()),
                            new FormFieldViewModel("name", "Tên dịch vụ (chọn hoặc tự nhập)", "datalist", true, List.of(
                                    new SelectOptionViewModel("Gửi xe đạp", "Gửi xe đạp"),
                                    new SelectOptionViewModel("Gửi xe điện", "Gửi xe điện"),
                                    new SelectOptionViewModel("Điều hòa bổ sung", "Điều hòa bổ sung"),
                                    new SelectOptionViewModel("Tủ lạnh mini", "Tủ lạnh mini"),
                                    new SelectOptionViewModel("Vệ sinh phòng định kỳ", "Vệ sinh phòng định kỳ"),
                                    new SelectOptionViewModel("Nước uống bình 20L", "Nước uống bình 20L")
                            )),
                            new FormFieldViewModel("unit", "Đơn vị tính", "select", true, List.of(
                                    new SelectOptionViewModel("tháng", "tháng"),
                                    new SelectOptionViewModel("kWh", "kWh"),
                                    new SelectOptionViewModel("m³", "m³"),
                                    new SelectOptionViewModel("lượt", "lượt"),
                                    new SelectOptionViewModel("bình", "bình"),
                                    new SelectOptionViewModel("học kỳ", "học kỳ")
                            )),
                            new FormFieldViewModel("price", "Đơn giá (₫)", "number", true, null, "50000"),
                            new FormFieldViewModel("metered", "Tính theo đồng hồ", "select", true, List.of(
                                    new SelectOptionViewModel("false", "Không (cố định tháng)"),
                                    new SelectOptionViewModel("true", "Có (theo chỉ số)")
                            ))
                    ));
        }
    }

    private ModuleViewModel buildRepairsSection(Long studentId, boolean isStudent, boolean isAdmin) {
        List<RepairRequest> list = isStudent
                ? repairRepo.findByStudentIdOrderByReportedAtDesc(studentId)
                : repairRepo.findAllByOrderByReportedAtDesc();

        List<ModuleRowViewModel> rows = list.stream().map(rp -> {
            List<RowActionViewModel> actions = new ArrayList<>();
            if (isAdmin) {
                if ("submitted".equals(rp.getStatus())) {
                    actions.add(new RowActionViewModel("Tiếp nhận", "repair-accept", true));
                    actions.add(new RowActionViewModel("Từ chối", "repair-reject", false));
                } else if ("accepted".equals(rp.getStatus())) {
                    actions.add(new RowActionViewModel("Đang sửa", "repair-progress", true));
                } else if ("in_progress".equals(rp.getStatus())) {
                    actions.add(new RowActionViewModel("Hoàn tất", "repair-complete", true));
                }
            }
            return row(rp.getId(), List.of(
                    rp.getRequestCode(),
                    rp.getRoom() != null ? rp.getRoom().getRoomNumber() : "—",
                    rp.getTitle(),
                    KtxUtil.statusText(rp.getPriority())
            ), KtxUtil.statusText(rp.getStatus()), actions);
        }).toList();

        return build("repairs", "Yêu cầu Sửa chữa", "Tiếp nhận và theo dõi tiến độ bảo trì thiết bị phòng",
                List.of("Mã phiếu", "Phòng", "Nội dung sự cố", "Mức độ", "Trạng thái"), rows,
                isStudent ? "Báo hỏng thiết bị phòng" : null, null,
                isStudent ? List.of(
                        new FormFieldViewModel("title", "Tiêu đề sự cố", "text", true, null),
                        new FormFieldViewModel("priority", "Mức độ ưu tiên", "select", true, List.of(
                                new SelectOptionViewModel("normal", "Tiêu chuẩn"),
                                new SelectOptionViewModel("high", "Cao"),
                                new SelectOptionViewModel("urgent", "Khẩn cấp")
                        )),
                        new FormFieldViewModel("description", "Mô tả chi tiết", "textarea", true, null)
                ) : List.of());
    }

    private ModuleViewModel buildRulesSection(Long studentId, boolean isStudent, boolean isAdmin) {
        List<ModuleRowViewModel> rows = ruleRepo.findAllByOrderByEffectiveFromDesc().stream().map(r -> {
            boolean acked = studentId != null && ackRepo.existsByRuleIdAndStudentId(r.getId(), studentId);
            List<RowActionViewModel> actions = (isStudent && !acked)
                    ? List.of(new RowActionViewModel("Xác nhận đã đọc", "acknowledge", true))
                    : List.of();
            return row(r.getId(), List.of(
                    r.getTitle() + " (v" + r.getVersion() + ")",
                    r.getContent(),
                    r.getEffectiveFrom().toString()
            ), isStudent ? (acked ? "Đã cam kết" : "Chưa xác nhận") : (r.isActive() ? "Đang hiệu lực" : "Hết hiệu lực"), actions);
        }).toList();

        return build("rules", "Nội quy KTX", "Quy định sinh hoạt và an toàn phòng cháy chữa cháy",
                List.of("Quy định", "Nội dung", "Hiệu lực từ", "Trạng thái"), rows,
                isAdmin ? "Ban hành nội quy mới" : null, null,
                isAdmin ? List.of(
                        new FormFieldViewModel("title", "Tiêu đề", "text", true, null),
                        new FormFieldViewModel("version", "Phiên bản", "text", true, null),
                        new FormFieldViewModel("effectiveFrom", "Hiệu lực từ", "date", true, null),
                        new FormFieldViewModel("content", "Nội dung", "textarea", true, null)
                ) : List.of());
    }

    private ModuleViewModel buildPaymentsSection(Long studentId, boolean isStudent, boolean isAdmin) {
        List<Invoice> invoices = isStudent
                ? invoiceRepo.findByContractStudentIdOrderByIssuedAtDesc(studentId)
                : invoiceRepo.findAllByOrderByIssuedAtDesc();
        Map<Long, BigDecimal[]> balances = invoiceBalancesMap();
        Set<Long> pendingPaymentInvoices = paymentRepo.findAllByOrderByPaidAtDesc().stream()
                .filter(p -> "pending".equals(p.getStatus()))
                .map(Payment::getInvoiceId).collect(Collectors.toSet());

        PaymentStatsViewModel stats = new PaymentStatsViewModel();
        stats.totalInvoices = invoices.size();

        List<ModuleRowViewModel> rows = new ArrayList<>();
        for (Invoice inv : invoices) {
            BigDecimal[] vals = balances.getOrDefault(inv.getId(), new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
            stats.totalBilled = stats.totalBilled.add(vals[0]);
            stats.totalCollected = stats.totalCollected.add(vals[1]);
            stats.totalOutstanding = stats.totalOutstanding.add(vals[2]);
            if (vals[2].compareTo(BigDecimal.ZERO) <= 0) stats.paidCount++;
            else stats.unpaidCount++;

            List<RowActionViewModel> actions = new ArrayList<>();
            actions.add(new RowActionViewModel("Chi tiết / QR", "view-invoice", false));
            boolean hasPending = pendingPaymentInvoices.contains(inv.getId());
            if (isStudent && vals[2].compareTo(BigDecimal.ZERO) > 0 && !hasPending) {
                actions.add(new RowActionViewModel("Thanh toán / Báo chuyển khoản", "payment-request", true));
            }
            if (isAdmin && hasPending) {
                actions.add(new RowActionViewModel("Xác nhận đã thu", "payment-confirm", true));
            }

            rows.add(row(inv.getId(), List.of(
                    inv.getInvoiceCode(),
                    inv.getContract().getStudent().getUser().getFullName(),
                    inv.getPeriodStart() + " → " + inv.getPeriodEnd(),
                    KtxUtil.formatMoney(vals[0]) + " ₫",
                    KtxUtil.formatMoney(vals[2]) + " ₫"
            ), hasPending ? "Chờ kế toán xác nhận" : KtxUtil.statusText(inv.getStatus()), actions));
        }

        List<SelectOptionViewModel> cOpts = isAdmin ? contractRepo.findByStatus("active").stream()
                .map(c -> new SelectOptionViewModel(c.getId().toString(),
                        c.getContractCode() + " - " + c.getStudent().getUser().getFullName()))
                .toList() : List.of();

        ModuleViewModel vm = build("payments", "Hóa đơn & Thanh toán",
                "Theo dõi hóa đơn tiền phòng, điện nước, dịch vụ và đối soát thanh toán",
                List.of("Mã HĐ", "Sinh viên", "Kỳ thanh toán", "Tổng tiền", "Còn nợ", "Trạng thái"), rows,
                isAdmin ? "Phát hành hóa đơn mới" : null, null,
                isAdmin ? List.of(
                        new FormFieldViewModel("contractId", "Hợp đồng", "select", true, cOpts),
                        new FormFieldViewModel("periodStart", "Từ ngày", "date", true, null),
                        new FormFieldViewModel("periodEnd", "Đến ngày", "date", true, null),
                        new FormFieldViewModel("dueDate", "Hạn thanh toán", "date", true, null)
                ) : List.of());
        vm.paymentStats = stats;
        return vm;
    }

    private ModuleViewModel buildDepositsSection(Long studentId, boolean isStudent, boolean isAdmin) {
        List<DepositTransaction> list = depositRepo.findAllByOrderByTransactionDateDesc().stream()
                .filter(d -> !isStudent || d.getContract().getStudentId().equals(studentId))
                .toList();

        List<ModuleRowViewModel> rows = list.stream().map(d -> {
            List<RowActionViewModel> actions = (isAdmin && "pending".equals(d.getStatus()) && "collected".equals(d.getTransactionType()))
                    ? List.of(new RowActionViewModel("Xác nhận đã thu cọc", "deposit-confirm", true))
                    : List.of();
            return row(d.getId(), List.of(
                    d.getTransactionCode(),
                    d.getContract().getContractCode(),
                    d.getContract().getStudent().getUser().getFullName(),
                    KtxUtil.statusText(d.getTransactionType()),
                    KtxUtil.formatMoney(d.getAmount()) + " ₫",
                    KtxUtil.statusText(d.getMethod()),
                    d.getTransactionDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
            ), d.getStatus(), actions);
        }).toList();

        List<SelectOptionViewModel> draftContracts = isStudent ? contractRepo.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .filter(c -> "draft".equals(c.getStatus()) || "active".equals(c.getStatus()))
                .map(c -> new SelectOptionViewModel(c.getId().toString(), c.getContractCode() + " (" + KtxUtil.formatMoney(c.getDepositAmount()) + " ₫)"))
                .toList() : List.of();

        List<Contract> settlementContracts = isStudent ? List.of() : contractRepo.findAll().stream()
                .filter(c -> Set.of("expired", "terminated", "cancelled").contains(c.getStatus()))
                .filter(c -> depositRepo.findByContractId(c.getId()).stream().anyMatch(d -> "completed".equals(d.getStatus()) && "collected".equals(d.getTransactionType())))
                .toList();
        List<SelectOptionViewModel> settlementOptions = settlementContracts.stream().filter(c -> {
            List<DepositTransaction> txs = depositRepo.findByContractId(c.getId());
            BigDecimal net = txs.stream().filter(d -> "completed".equals(d.getStatus()))
                    .map(d -> "collected".equals(d.getTransactionType()) ? d.getAmount() : d.getAmount().negate())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal reserved = txs.stream().filter(d -> "pending".equals(d.getStatus())
                            && Set.of("refunded", "deducted").contains(d.getTransactionType()))
                    .map(DepositTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            return net.subtract(reserved).signum() > 0;
        }).map(c -> {
            List<DepositTransaction> txs = depositRepo.findByContractId(c.getId());
            BigDecimal net = txs.stream().filter(d -> "completed".equals(d.getStatus()))
                    .map(d -> "collected".equals(d.getTransactionType()) ? d.getAmount() : d.getAmount().negate())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal reserved = txs.stream().filter(d -> "pending".equals(d.getStatus())
                            && Set.of("refunded", "deducted").contains(d.getTransactionType()))
                    .map(DepositTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            return new SelectOptionViewModel(c.getId().toString(), c.getContractCode() + " · "
                    + c.getStudent().getUser().getFullName() + " · Còn cọc " + KtxUtil.formatMoney(net.subtract(reserved)) + " ₫");
        }).toList();

        return build("deposits", "Tiền đặt cọc", "Quản lý ký quỹ và đối soát tiền cọc hợp đồng",
                List.of("Mã giao dịch", "Hợp đồng", "Sinh viên", "Nghiệp vụ", "Số tiền", "Hình thức", "Ngày ghi nhận", "Trạng thái"), rows,
                isStudent ? (!draftContracts.isEmpty() ? "Tạo yêu cầu nộp tiền cọc" : null) : "Lập khoản hoàn / khấu trừ cọc",
                isStudent ? "Yêu cầu sẽ ở trạng thái chờ đến khi Ban Quản lý đối chiếu tiền thực nhận."
                        : "Chỉ quyết toán sau khi hợp đồng kết thúc; khoản chờ được tính giữ chỗ trong số dư cọc.",
                isStudent && !draftContracts.isEmpty() ? List.of(
                        new FormFieldViewModel("contractId", "Hợp đồng cần nộp cọc", "select", true, draftContracts)
                ) : !isStudent && !settlementOptions.isEmpty() ? List.of(
                        new FormFieldViewModel("contractId", "Hợp đồng đã kết thúc", "select", true, settlementOptions),
                        new FormFieldViewModel("transactionType", "Nghiệp vụ", "select", true, List.of(
                                new SelectOptionViewModel("refunded", "Hoàn trả cho sinh viên"), new SelectOptionViewModel("deducted", "Khấu trừ hư hỏng / công nợ"))),
                        new FormFieldViewModel("amount", "Số tiền (₫)", "number", true, null),
                        new FormFieldViewModel("method", "Hình thức", "select", true, List.of(
                                new SelectOptionViewModel("bank_transfer", "Chuyển khoản"), new SelectOptionViewModel("cash", "Tiền mặt"),
                                new SelectOptionViewModel("online", "Trực tuyến"), new SelectOptionViewModel("other", "Khác"))),
                        new FormFieldViewModel("reason", "Biên bản / lý do", "textarea", true, null))
                : List.of());
    }

    private ModuleViewModel buildRefundsSection(Long studentId, boolean isStudent, boolean isAdmin) {
        String sql = """
                SELECT pr.id, pr.refund_code, u.full_name, i.invoice_code, pr.amount,
                       COALESCE(pr.reason, ''), pr.status, pr.method, pr.created_at
                FROM payment_refunds pr
                JOIN payments p ON p.id = pr.payment_id
                JOIN invoices i ON i.id = p.invoice_id
                JOIN contracts c ON c.id = i.contract_id
                JOIN students s ON s.id = c.student_id
                JOIN users u ON u.id = s.user_id
                """ + (isStudent ? " WHERE s.id = ? " : "") + " ORDER BY pr.created_at DESC";
        List<ModuleRowViewModel> rows = isStudent
                ? jdbcTemplate.query(sql, (rs, n) -> refundRow(rs), studentId)
                : jdbcTemplate.query(sql, (rs, n) -> refundRow(rs));
        String paymentSql = """
                SELECT p.id, p.payment_code, i.invoice_code, p.amount - COALESCE(SUM(CASE WHEN pr.status IN ('pending','completed') THEN pr.amount ELSE 0 END),0) AS available
                FROM payments p JOIN invoices i ON i.id=p.invoice_id JOIN contracts c ON c.id=i.contract_id
                JOIN students s ON s.id=c.student_id LEFT JOIN payment_refunds pr ON pr.payment_id=p.id
                WHERE p.status='completed'
                """ + (isStudent ? " AND s.id=? " : "")
                + " GROUP BY p.id,p.payment_code,i.invoice_code,p.amount HAVING available > 0 ORDER BY p.paid_at DESC";
        List<SelectOptionViewModel> paymentOptions = isStudent
                ? jdbcTemplate.query(paymentSql, (rs, n) -> new SelectOptionViewModel(rs.getString("id"),
                    rs.getString("payment_code") + " · " + rs.getString("invoice_code") + " · còn " + rs.getBigDecimal("available").toPlainString() + " ₫"), studentId)
                : jdbcTemplate.query(paymentSql, (rs, n) -> new SelectOptionViewModel(rs.getString("id"),
                    rs.getString("payment_code") + " · " + rs.getString("invoice_code") + " · còn " + rs.getBigDecimal("available").toPlainString() + " ₫"));
        return build("refunds", "Yêu cầu hoàn tiền", "Theo dõi và xử lý hoàn các khoản thanh toán đã đối soát",
                List.of("Mã hoàn", "Sinh viên", "Hóa đơn", "Số tiền", "Lý do", "Phương thức", "Ngày tạo"),
                rows, "Tạo yêu cầu hoàn tiền", "Số tiền hoàn không được vượt số tiền thanh toán còn có thể hoàn.",
                paymentOptions.isEmpty() ? List.of() : List.of(
                        new FormFieldViewModel("paymentId", "Khoản thanh toán", "select", true, paymentOptions),
                        new FormFieldViewModel("amount", "Số tiền hoàn (₫)", "number", true, null),
                        new FormFieldViewModel("method", "Phương thức", "select", true, List.of(
                                new SelectOptionViewModel("bank_transfer", "Chuyển khoản"),
                                new SelectOptionViewModel("cash", "Tiền mặt"),
                                new SelectOptionViewModel("online", "Trực tuyến"),
                                new SelectOptionViewModel("other", "Khác"))),
                        new FormFieldViewModel("reason", "Lý do hoàn tiền", "textarea", true, null)));
    }

    private ModuleRowViewModel refundRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        long id = rs.getLong("id");
        String status = rs.getString("status");
        List<RowActionViewModel> actions = "pending".equals(status)
                ? List.of(new RowActionViewModel("Xác nhận đã hoàn", "refund-confirm", true),
                          new RowActionViewModel("Từ chối", "refund-reject", false))
                : List.of();
        return row(id, List.of(rs.getString("refund_code"), rs.getString("full_name"),
                rs.getString("invoice_code"), rs.getBigDecimal("amount").toPlainString() + " ₫",
                rs.getString(6), rs.getString("method"), rs.getTimestamp("created_at").toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))), status, actions);
    }

    private ModuleViewModel buildAssetsSection() {
        List<ModuleRowViewModel> rows = assetRepo.findAllByOrderByIdDesc().stream().map(a -> {
            ModuleRowViewModel r = row(a.getId(), List.of(
                    a.getAssetTag() != null ? a.getAssetTag() : "—",
                    a.getRoom().getRoomNumber(),
                    a.getName(),
                    String.valueOf(a.getQuantity())
            ), KtxUtil.statusText(a.getConditionStatus()), List.of(
                    new RowActionViewModel("Kiểm kê", "asset-check", true),
                    new RowActionViewModel("Xóa", "asset-delete", false)));
            r.assetQuantity = a.getQuantity();
            r.assetCondition = a.getConditionStatus();
            r.assetNote = a.getNote();
            return r;
        }).toList();

        List<SelectOptionViewModel> rOpts = roomRepo.findAllByOrderByBuildingIdAscFloorNumberAscRoomNumberAsc().stream()
                .map(r -> new SelectOptionViewModel(r.getId().toString(), r.getRoomNumber())).toList();
        List<SelectOptionViewModel> tOpts = assetTypeRepo.findAll().stream()
                .map(t -> new SelectOptionViewModel(t.getId().toString(), t.getName())).toList();

        return build("assets", "Tài sản phòng", "Kiểm kê trang thiết bị tại các phòng KTX",
                List.of("Mã TS", "Phòng", "Tên tài sản", "Số lượng", "Tình trạng"), rows,
                "Thêm tài sản phòng", "Mã kiểm kê tự động tăng/giảm khi thêm hoặc xóa tài sản.",
                List.of(
                        new FormFieldViewModel("roomId", "Phòng", "select", true, rOpts),
                        new FormFieldViewModel("assetTypeId", "Nhóm tài sản", "select", true, tOpts),
                        new FormFieldViewModel("assetTag", "Mã kiểm kê (tự tăng)", "text", false, null, nextAssetTag()),
                        new FormFieldViewModel("name", "Tên tài sản (chọn hoặc tự nhập)", "datalist", true, List.of(
                                new SelectOptionViewModel("Giường tầng sắt", "Giường tầng sắt"),
                                new SelectOptionViewModel("Nệm bông ép", "Nệm bông ép"),
                                new SelectOptionViewModel("Bàn học gỗ", "Bàn học gỗ"),
                                new SelectOptionViewModel("Ghế nhựa", "Ghế nhựa"),
                                new SelectOptionViewModel("Tủ quần áo cá nhân", "Tủ quần áo cá nhân"),
                                new SelectOptionViewModel("Quạt trần", "Quạt trần"),
                                new SelectOptionViewModel("Điều hòa 12000BTU", "Điều hòa 12000BTU"),
                                new SelectOptionViewModel("Bình nóng lạnh", "Bình nóng lạnh"),
                                new SelectOptionViewModel("Đèn tuýp LED", "Đèn tuýp LED")
                        )),
                        new FormFieldViewModel("quantity", "Số lượng", "number", true, null, "1"),
                        new FormFieldViewModel("condition", "Tình trạng", "select", true, List.of(
                                new SelectOptionViewModel("new", "Mới 100%"),
                                new SelectOptionViewModel("good", "Tốt"),
                                new SelectOptionViewModel("worn", "Hao mòn"),
                                new SelectOptionViewModel("damaged", "Hư hỏng"),
                                new SelectOptionViewModel("disposed", "Đã thanh lý")
                        )),
                        new FormFieldViewModel("acquiredAt", "Ngày mua / nhận", "date", false, null),
                        new FormFieldViewModel("note", "Ghi chú", "textarea", false, null)
                ));
    }

    private ModuleViewModel buildMetersSection() {
        List<UtilityMeter> meters = meterRepo.findAllByOrderByMeterCodeAsc();
        List<ModuleRowViewModel> rows = meters.stream().map(m -> {
            ModuleRowViewModel r = row(m.getId(), List.of(
                        m.getMeterCode(),
                        m.getRoom().getRoomNumber(),
                        m.getService().getName()
                ), m.isActive() ? "Đang hoạt động" : "Tạm ngưng",
                List.of(new RowActionViewModel("Bật/Tắt", "meter-toggle", false),
                        new RowActionViewModel("Sửa", "meter-edit", false),
                        new RowActionViewModel("Xóa", "meter-delete", false)));
            r.meterRoomId = m.getRoomId();
            r.meterServiceId = m.getServiceId();
            r.meterInstalledAt = m.getInstalledAt() == null ? "" : m.getInstalledAt().toString();
            r.meterNote = m.getNote();
            return r;
        }).toList();

        List<SelectOptionViewModel> rOpts = roomRepo.findAllByOrderByBuildingIdAscFloorNumberAscRoomNumberAsc().stream()
                .map(r -> new SelectOptionViewModel(r.getId().toString(), r.getRoomNumber())).toList();
        List<SelectOptionViewModel> sOpts = serviceRepo.findAllByOrderByNameAsc().stream()
                .filter(s -> s.isActive() && s.isMetered())
                .map(s -> new SelectOptionViewModel(s.getId().toString(), s.getName())).toList();

        ModuleViewModel vm = build("meters", "Đồng hồ Điện / Nước", "Quản lý công tơ đo lường theo phòng",
                List.of("Mã đồng hồ", "Phòng", "Dịch vụ", "Trạng thái"), rows,
                "Gắn đồng hồ mới", "Mã đồng hồ tự động tăng/giảm khi thêm hoặc xóa.",
                List.of(
                        new FormFieldViewModel("roomId", "Phòng", "select", true, rOpts),
                        new FormFieldViewModel("serviceId", "Dịch vụ đo", "select", true, sOpts),
                        new FormFieldViewModel("meterCode", "Mã đồng hồ (tự tăng)", "text", true, null, nextMeterCode()),
                        new FormFieldViewModel("installedAt", "Ngày lắp đặt", "date", false, null),
                        new FormFieldViewModel("note", "Ghi chú", "textarea", false, null)
                ));
        vm.meterRoomOptions = rOpts;
        vm.meterServiceOptions = sOpts;
        return vm;
    }

    private ModuleViewModel buildUtilitiesSection() {
        List<ModuleRowViewModel> rows = new ArrayList<>();
        for (UtilityReading r : readingRepo.findAllByOrderByReadingDateDesc()) {
            ModuleRowViewModel readingRow = row(r.getId(), List.of(
                        r.getMeter().getMeterCode() + " (P." + r.getMeter().getRoom().getRoomNumber() + ")",
                        r.getReadingDate().toString(),
                        r.getPreviousValue() + " → " + r.getCurrentValue(),
                        r.getConsumption() + " " + r.getMeter().getService().getUnit(),
                        KtxUtil.formatMoney(r.getTotalAmount()) + " ₫"
                ), "Đã ghi nhận", List.of());
            if (documentRepo.existsByEntityTypeAndEntityId("utility_reading", r.getId()))
                readingRow.detailLinkUrl = "/Dormitory/DownloadUtilityReadingPhoto/" + r.getId();
            rows.add(readingRow);
        }

        List<SelectOptionViewModel> mOpts = meterRepo.findAllByOrderByMeterCodeAsc().stream()
                .filter(UtilityMeter::isActive)
                .map(m -> new SelectOptionViewModel(m.getId().toString(),
                        m.getMeterCode() + " - P." + m.getRoom().getRoomNumber() + " (" + m.getService().getName() + ")"))
                .toList();

        return build("utilities", "Chỉ số Điện Nước", "Ghi nhận chỉ số công tơ và tự động phân bổ cho sinh viên",
                List.of("Đồng hồ", "Ngày ghi", "Chỉ số cũ → mới", "Tiêu thụ", "Thành tiền", "Trạng thái"), rows,
                "Ghi chỉ số mới", null,
                List.of(
                        new FormFieldViewModel("meterId", "Đồng hồ", "select", true, mOpts),
                        new FormFieldViewModel("readingDate", "Ngày ghi chỉ số", "date", true, null),
                        new FormFieldViewModel("currentValue", "Chỉ số mới", "number", true, null),
                        new FormFieldViewModel("note", "Ghi chú", "text", false, null),
                        new FormFieldViewModel("readingPhoto", "Ảnh chốt công tơ (JPG/PNG, tối đa 8 MB)", "file", true, null)
                ));
    }

    private ModuleViewModel buildViolationsSection(Long studentId, boolean isStudent, boolean isAdmin) {
        List<StudentViolation> list = isStudent
                ? violationRepo.findByStudentIdOrderByOccurredAtDesc(studentId)
                : violationRepo.findAllByOrderByOccurredAtDesc();

        List<ModuleRowViewModel> rows = list.stream().map(v -> {
            List<RowActionViewModel> actions = new ArrayList<>();
            if (isStudent && Set.of("recorded", "under_review").contains(v.getStatus())) {
                actions.add(new RowActionViewModel("Gửi khiếu nại", "violation-appeal", false));
            }
            if (isAdmin) {
                if ("recorded".equals(v.getStatus())) actions.add(new RowActionViewModel("Thẩm tra", "violation-review", false));
                if ("recorded".equals(v.getStatus()) || "under_review".equals(v.getStatus())) {
                    actions.add(new RowActionViewModel("Đóng xử lý", "violation-resolve", true));
                }
                if (v.getFineAmount().compareTo(BigDecimal.ZERO) > 0 && violationInvoiceRepo.findById(v.getId()).isEmpty()) {
                    actions.add(new RowActionViewModel("Đưa vào hóa đơn", "violation-invoice", false));
                }
            }
            return row(v.getId(), List.of(
                    v.getViolationCode(),
                    v.getStudent().getUser().getFullName(),
                    v.getTitle(),
                    KtxUtil.formatMoney(v.getFineAmount()) + " ₫"
            ), KtxUtil.statusText(v.getStatus()), actions);
        }).toList();

        List<SelectOptionViewModel> stOpts = isAdmin ? studentRepo.findAll().stream()
                .map(s -> new SelectOptionViewModel(s.getId().toString(), s.getStudentCode() + " - " + s.getUser().getFullName()))
                .toList() : List.of();
        List<SelectOptionViewModel> activeRules = isAdmin ? ruleRepo.findAll().stream()
                .filter(DormitoryRule::isActive)
                .map(rule -> new SelectOptionViewModel(rule.getId().toString(), rule.getTitle() + " · " + rule.getVersion()))
                .toList() : List.of();

        return build("violations", "Vi phạm & Kỷ luật", "Theo dõi biên bản vi phạm nội quy và mức phạt",
                List.of("Mã BB", "Sinh viên", "Nội dung", "Tiền phạt", "Trạng thái"), rows,
                isAdmin ? "Lập biên bản vi phạm" : null, null,
                isAdmin ? List.of(
                        new FormFieldViewModel("studentId", "Sinh viên", "select", true, stOpts),
                        new FormFieldViewModel("ruleId", "Nội quy liên quan", "select", false, activeRules),
                        new FormFieldViewModel("title", "Lỗi vi phạm", "text", true, null),
                        new FormFieldViewModel("occurredAt", "Ngày xảy ra", "date", true, null),
                        new FormFieldViewModel("fineAmount", "Mức phạt (₫)", "number", true, null),
                        new FormFieldViewModel("description", "Chi tiết", "textarea", false, null)
                ) : List.of());
    }

    private ModuleViewModel buildNotificationsSection(Long userId, boolean isAdmin) {
        List<Notification> list = isAdmin
                ? notificationRepo.findAllByOrderByCreatedAtDesc()
                : notificationRepo.findByUserIdOrderByCreatedAtDesc(userId);

        List<ModuleRowViewModel> rows = list.stream().map(n -> {
            List<RowActionViewModel> actions = (n.getUserId().equals(userId) && n.getReadAt() == null)
                    ? List.of(new RowActionViewModel("Đánh dấu đã đọc", "notification-read", true))
                    : List.of();
            return row(n.getId(), List.of(
                    n.getUser().getFullName(),
                    n.getTitle(),
                    n.getMessage(),
                    n.getCreatedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
            ), n.getReadAt() == null ? "Chưa đọc" : "Đã đọc", actions);
        }).toList();

        List<SelectOptionViewModel> uOpts = isAdmin ? userRepo.findAll().stream()
                .filter(User::isActive)
                .map(u -> new SelectOptionViewModel(u.getId().toString(), u.getUsername() + " - " + u.getFullName()))
                .toList() : List.of();
        List<SelectOptionViewModel> targetOptions = new ArrayList<>();
        if (isAdmin) {
            userRepo.findAll().stream().filter(User::isActive).forEach(u -> targetOptions.add(new SelectOptionViewModel(
                    "user:" + u.getId(), "Tài khoản · " + u.getUsername() + " — " + u.getFullName())));
            roleRepo.findAll().forEach(role -> targetOptions.add(new SelectOptionViewModel(
                    "role:" + role.getCode(), "Vai trò · " + role.getName())));
            buildingRepo.findAll().stream().filter(Building::isActive).forEach(building -> targetOptions.add(new SelectOptionViewModel(
                    "building:" + building.getId(), "Tòa · " + building.getName() + " (" + building.getCode() + ")")));
            roomRepo.findAllByOrderByBuildingIdAscFloorNumberAscRoomNumberAsc().stream()
                    .filter(room -> !"inactive".equals(room.getStatus()))
                    .forEach(room -> targetOptions.add(new SelectOptionViewModel("room:" + room.getId(),
                            "Phòng · " + room.getBuilding().getCode() + " — " + room.getRoomNumber())));
        }

        return build("notifications", "Thông báo", "Hộp thư thông báo hệ thống",
                List.of("Người nhận", "Tiêu đề", "Nội dung", "Thời gian", "Trạng thái"), rows,
                isAdmin ? "Gửi thông báo mới" : null, null,
                isAdmin ? List.of(
                        new FormFieldViewModel("target", "Đối tượng nhận", "select", true, targetOptions),
                        new FormFieldViewModel("title", "Tiêu đề", "text", true, null),
                        new FormFieldViewModel("notificationType", "Loại", "select", true, List.of(
                                new SelectOptionViewModel("general", "Thông báo chung"),
                                new SelectOptionViewModel("billing", "Học phí / Công nợ"),
                                new SelectOptionViewModel("operation", "Vận hành KTX")
                        )),
                        new FormFieldViewModel("message", "Nội dung", "textarea", true, null)
                ) : List.of());
    }

    private ModuleViewModel buildReportsSection() {
        AnalyticsReportViewModel analytics = new AnalyticsReportViewModel();
        analytics.totalRooms = (int) roomRepo.count();
        analytics.totalBeds = (int) bedRepo.count();
        analytics.occupiedBeds = (int) bedRepo.countByStatus("occupied");
        analytics.availableBeds = (int) bedRepo.countByStatus("available");
        analytics.occupancyRate = analytics.totalBeds > 0
                ? Math.round((analytics.occupiedBeds * 1000.0) / analytics.totalBeds) / 10.0 : 0;

        jdbcTemplate.query("SELECT building_name, building_code, room_count, nominal_capacity, current_occupants, available_slots FROM v_building_occupancy", rs -> {
            BuildingOccupancyStat st = new BuildingOccupancyStat();
            st.buildingName = rs.getString("building_name");
            st.buildingCode = rs.getString("building_code");
            st.totalRooms = rs.getInt("room_count");
            st.capacity = rs.getInt("nominal_capacity");
            st.occupants = rs.getInt("current_occupants");
            st.available = rs.getInt("available_slots");
            st.rate = st.capacity > 0 ? Math.round((st.occupants * 1000.0) / st.capacity) / 10.0 : 0;
            analytics.buildingStats.add(st);
        });

        for (BigDecimal[] vals : invoiceBalancesMap().values()) {
            analytics.totalBilled = analytics.totalBilled.add(vals[0]);
            analytics.totalCollected = analytics.totalCollected.add(vals[1]);
            analytics.totalOutstanding = analytics.totalOutstanding.add(vals[2]);
        }

        List<RepairRequest> allRepairs = repairRepo.findAll();
        analytics.totalRepairs = allRepairs.size();
        analytics.resolvedRepairs = (int) allRepairs.stream().filter(r -> "completed".equals(r.getStatus())).count();
        analytics.repairResolutionRate = analytics.totalRepairs > 0
                ? Math.round((analytics.resolvedRepairs * 1000.0) / analytics.totalRepairs) / 10.0 : 0;

        ModuleViewModel vm = build("reports", "Báo cáo & Thống kê",
                "Tổng hợp công suất phòng, tình hình thu chi và vận hành KTX",
                List.of(), List.of(), null, null, List.of());
        vm.analytics = analytics;
        return vm;
    }

    private ModuleViewModel buildUsersSection(String station, CustomUserPrincipal currentUser) {
        String active = station == null || station.isBlank() ? "staff" : station.toLowerCase(Locale.ROOT);
        if ("roles".equals(active)) {
            List<Map<String, Object>> permissions = jdbcTemplate.queryForList("SELECT id,code,name,module FROM permissions ORDER BY module,name");
            List<RolePermissionViewModel> roleRows = new ArrayList<>();
            for (Role role : roleRepo.findAll()) {
                RolePermissionViewModel roleVm = new RolePermissionViewModel();
                roleVm.roleId = role.getId(); roleVm.roleCode = role.getCode();
                roleVm.name = roleLabel(role.getCode(), role.getName());
                roleVm.description = roleDescription(role.getCode(), role.getDescription());
                Set<Long> assigned = new HashSet<>(jdbcTemplate.query("SELECT permission_id FROM role_permissions WHERE role_id=?",
                        (rs, n) -> rs.getLong(1), role.getId()));
                Map<String, PermissionGroupViewModel> groups = new LinkedHashMap<>();
                for (Map<String, Object> permission : permissions) {
                    String module = String.valueOf(permission.get("module"));
                    PermissionGroupViewModel group = groups.computeIfAbsent(module, key -> new PermissionGroupViewModel(moduleLabel(key)));
                    PermissionOptionViewModel option = new PermissionOptionViewModel();
                    option.id = ((Number) permission.get("id")).longValue(); option.code = String.valueOf(permission.get("code"));
                    option.name = permissionLabel(option.code, String.valueOf(permission.get("name")));
                    option.assigned = assigned.contains(option.id);
                    group.permissions.add(option);
                }
                roleVm.groups.addAll(groups.values()); roleRows.add(roleVm);
            }
            ModuleViewModel vm = build("users", "Vai trò và quyền truy cập",
                    "Gán quyền theo chức năng cho từng vai trò; thay đổi có hiệu lực ở lần đăng nhập kế tiếp.", List.of(), List.of(), null, null, List.of());
            vm.activeStation = active; vm.rolePermissionRows = roleRows; vm.stations = userStations();
            vm.countLabel = roleRows.size() + " vai trò";
            return vm;
        }
        boolean students = "students".equals(active);
        List<User> users = userRepo.findAll().stream()
                .filter(u -> studentRepo.findByUserId(u.getId()).isPresent() == students).toList();
        List<ModuleRowViewModel> rows = users.stream().map(u -> {
            String roleNames = u.getUserRoles().stream().map(ur -> ur.getRole().getName()).collect(Collectors.joining(", "));
            List<RowActionViewModel> actions = new ArrayList<>();
            actions.add(new RowActionViewModel(u.isActive() ? "Khóa" : "Mở khóa", "user-toggle", false));
            actions.add(new RowActionViewModel("Reset MK", "user-reset-pwd", false));
            if (!students) actions.add(new RowActionViewModel("Đổi vai trò", "user-edit-role", false));
            return row(u.getId(), List.of(u.getUsername(), u.getFullName(), u.getEmail() != null ? u.getEmail() : "—",
                    roleNames.isEmpty() ? "Chưa gán" : roleNames), u.isActive() ? "Hoạt động" : "Đã khóa", actions);
        }).toList();
        List<SelectOptionViewModel> roleOpts = roleRepo.findAll().stream().filter(r -> students || !"student".equals(r.getCode()))
                .filter(r -> !"system_admin".equals(r.getCode()) || hasRole(currentUser, "system_admin"))
                .map(r -> new SelectOptionViewModel(r.getId().toString(), r.getName())).toList();
        ModuleViewModel vm = build("users", students ? "Tài khoản sinh viên" : "Tài khoản nhân viên", "Quản trị người dùng và phân quyền hệ thống",
                List.of("Tên đăng nhập", "Họ tên", "Email", "Vai trò", "Trạng thái"), rows,
                students ? null : "Tạo tài khoản mới", "Mật khẩu tối thiểu 12 ký tự, gồm chữ hoa, chữ thường, số và ký tự đặc biệt.",
                students ? List.of() : List.of(new FormFieldViewModel("username", "Tên đăng nhập", "text", true, null),
                        new FormFieldViewModel("fullName", "Họ tên", "text", true, null),
                        new FormFieldViewModel("email", "Email", "email", false, null),
                        new FormFieldViewModel("password", "Mật khẩu", "password", true, null),
                        new FormFieldViewModel("roleId", "Vai trò", "select", true, roleOpts)));
        vm.systemRoles = roleOpts; vm.activeStation = active; vm.stations = userStations();
        return vm;
    }

    private List<StationViewModel> userStations() {
        int students = (int) studentRepo.count();
        int staff = Math.max(0, (int) userRepo.count() - students);
        return List.of(new StationViewModel("staff", "Nhân viên", staff, "blue"),
                new StationViewModel("students", "Sinh viên", students, "green"),
                new StationViewModel("roles", "Vai trò & quyền", (int) roleRepo.count(), "purple"));
    }

    private String roleLabel(String code, String fallback) {
        return switch (code) {
            case "system_admin" -> "Quản trị hệ thống";
            case "dorm_manager" -> "Quản lý ký túc xá";
            case "student" -> "Sinh viên";
            case "maintenance_staff" -> "Nhân viên sửa chữa";
            case "accountant" -> "Kế toán";
            default -> fallback;
        };
    }

    private String roleDescription(String code, String fallback) {
        return switch (code) {
            case "system_admin" -> "Quản lý tài khoản và cấu hình hệ thống";
            case "dorm_manager" -> "Quản lý vận hành ký túc xá";
            case "student" -> "Tài khoản sinh viên nội trú";
            case "maintenance_staff" -> "Tiếp nhận và xử lý yêu cầu sửa chữa";
            case "accountant" -> "Quản lý hóa đơn và thanh toán";
            default -> fallback;
        };
    }

    private String permissionLabel(String code, String fallback) {
        return switch (code) {
            case "users.manage" -> "Quản lý tài khoản";
            case "roles.manage" -> "Quản lý vai trò và quyền";
            case "buildings.manage" -> "Quản lý tòa nhà";
            case "rooms.manage" -> "Quản lý phòng";
            case "beds.manage" -> "Quản lý giường";
            case "registrations.create" -> "Tạo đăng ký phòng";
            case "registrations.review" -> "Duyệt đăng ký phòng";
            case "contracts.manage" -> "Quản lý hợp đồng";
            case "services.manage" -> "Quản lý dịch vụ";
            case "repairs.manage" -> "Quản lý sửa chữa";
            case "rules.manage" -> "Quản lý nội quy";
            case "invoices.manage" -> "Quản lý hóa đơn";
            case "payments.manage" -> "Quản lý thanh toán";
            case "reports.view" -> "Xem thống kê";
            case "checkin.manage" -> "Quản lý nhận và trả phòng";
            case "utilities.manage" -> "Quản lý điện nước";
            case "assets.manage" -> "Quản lý tài sản";
            case "violations.manage" -> "Quản lý vi phạm";
            case "guests.manage" -> "Quản lý khách thăm";
            case "audit.view" -> "Xem nhật ký thao tác";
            case "repairs.create" -> "Gửi yêu cầu sửa chữa";
            case "rules.view" -> "Xem nội quy";
            case "guests.request" -> "Đăng ký khách thăm";
            default -> fallback;
        };
    }

    private String moduleLabel(String code) {
        return switch (code) {
            case "sp1" -> "Tài khoản và hạ tầng";
            case "sp2" -> "Đăng ký phòng";
            case "sp3" -> "Lưu trú và hợp đồng";
            case "sp4" -> "Dịch vụ và vận hành";
            case "sp5" -> "Tài chính và báo cáo";
            default -> code;
        };
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public String create(String section, Map<String, String> form, MultipartFile proofFile,
                         MultipartFile readingPhoto, CustomUserPrincipal user) {
        boolean isStudent = user.isStudent();
        boolean isAdmin = !isStudent;
        if (!isStudent) requireSectionAccess(section, user);
        if ("users".equals(section) && !user.hasPermission("users.manage"))
            throw new AccessDeniedException("Bạn không có quyền tạo tài khoản.");
        if ("rooms".equals(section) && !user.hasPermission("rooms.manage")) {
            throw new AccessDeniedException("Bạn không có quyền tạo phòng mới.");
        }
        if (isStudent && !Set.of("registrations", "deposits", "services", "repairs", "refunds").contains(section)) {
            throw new AccessDeniedException("Sinh viên không có quyền tạo dữ liệu ở mục này.");
        }

        switch (section) {
            case "registrations" -> {
                Student student = ensureStudent(user);
                String formType = form.getOrDefault("formType", "");
                Contract existingActive = contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(student.getId(), "active")
                        .stream().findFirst().orElse(null);
                String priority = form.getOrDefault("priority", "Không").trim();
                String roomType = form.getOrDefault("roomType", "").trim();
                String bedPosition = form.getOrDefault("bedPosition", "none").trim();
                String floorPreference = form.getOrDefault("floorPreference", "none").trim();
                String parking = form.getOrDefault("parkingRegister", "no").trim();
                String vehicle = form.getOrDefault("vehiclePlate", "").trim();
                String emergencyName = form.getOrDefault("emergencyContactName", "").trim();
                String emergencyPhone = form.getOrDefault("emergencyContactPhone", "").trim();
                String freeNote = form.getOrDefault("note", "").trim();
                Set<String> validPriorities = Set.of("Không", "Con thương binh, liệt sĩ / Gia đình có công",
                        "Hộ nghèo, cận nghèo", "Sinh viên khuyết tật", "Vùng sâu, vùng xa, hải đảo",
                        "Tân sinh viên năm nhất ngoại tỉnh", "Cán bộ Đoàn - Hội xuất sắc");
                if (!validPriorities.contains(priority) || roomType.length() > 80 || vehicle.length() > 100
                        || emergencyName.isBlank() || emergencyName.length() > 200
                        || !emergencyPhone.matches("[0-9]{10,11}") || !Set.of("yes", "no").contains(parking)
                        || freeNote.length() > 1000) {
                    throw new IllegalArgumentException("Thông tin nguyện vọng, ưu tiên, liên hệ hoặc phương tiện chưa hợp lệ.");
                }
                Long preferredBuildingId = form.get("buildingId") == null || form.get("buildingId").isBlank()
                        ? null : Long.parseLong(form.get("buildingId"));
                if (preferredBuildingId != null && buildingRepo.findById(preferredBuildingId)
                        .filter(Building::isActive).isEmpty()) {
                    throw new IllegalStateException("Tòa nhà đã chọn không còn tiếp nhận đăng ký.");
                }

                String registrationIdText = form.get("registrationId");
                if (registrationIdText != null && !registrationIdText.isBlank()) {
                    long registrationId = Long.parseLong(registrationIdText);
                    RoomRegistration editable = registrationRepo.findById(registrationId)
                            .filter(r -> r.getStudent().getUserId().equals(user.getUserId())
                                    && Set.of("pending", "needs_info", "waiting_list").contains(r.getStatus()))
                            .orElseThrow(() -> new IllegalStateException("Hồ sơ không còn ở trạng thái được phép chỉnh sửa."));
                    LocalDate editStart = LocalDate.parse(form.get("startDate"));
                    LocalDate editEnd = LocalDate.parse(form.get("endDate"));
                    if (!editEnd.isAfter(editStart)) throw new IllegalArgumentException("Thời gian lưu trú không hợp lệ.");
                    String previousPriority = Optional.ofNullable(KtxUtil.extractNoteField(editable.getNote(), "[Ưu tiên:")).orElse("Không");
                    String previousProof = KtxUtil.extractNoteField(editable.getNote(), "[Minh chứng:");
                    String proof = previousProof;
                    if (proofFile != null && !proofFile.isEmpty()) proof = storeRegistrationProof(proofFile);
                    if (!"Không".equals(priority) && (proof == null || proof.isBlank())) {
                        throw new IllegalArgumentException("Cần có minh chứng cho diện ưu tiên. Nếu không tải file mới, minh chứng cũ sẽ được giữ lại.");
                    }

                    List<String> noteParts = new ArrayList<>();
                    String transferMarker = Arrays.stream(Optional.ofNullable(editable.getNote()).orElse("").split(" · "))
                            .filter(part -> part.startsWith("[Yêu cầu đổi phòng từ ")).findFirst().orElse(null);
                    if (transferMarker != null) noteParts.add(transferMarker);
                    if (!"Không".equals(priority)) noteParts.add("[Ưu tiên: " + priority + "]");
                    if (!"Không".equals(priority) && proof != null && !proof.isBlank()) noteParts.add("[Minh chứng: " + proof + "]");
                    if (!bedPosition.isBlank() && !"none".equals(bedPosition)) noteParts.add("[Vị trí: " + bedPosition + "]");
                    if (!floorPreference.isBlank() && !"none".equals(floorPreference)) noteParts.add("[Tầng: " + floorPreference + "]");
                    if ("yes".equals(parking) && !vehicle.isBlank()) noteParts.add("[Gửi xe: " + vehicle + "]");
                    noteParts.add("[Khẩn cấp: " + emergencyName + " - " + emergencyPhone + "]");
                    if (!freeNote.isBlank()) noteParts.add(freeNote);

                    editable.setPreferredBuildingId(preferredBuildingId);
                    editable.setPreferredRoomType(roomType.isBlank() || "Mọi loại".equals(roomType) ? null : roomType);
                    editable.setRequestedStartDate(editStart);
                    editable.setRequestedEndDate(editEnd);
                    editable.setNote(String.join(" · ", noteParts));
                    editable.setPriorityVerified(priority.equals(previousPriority) && Objects.equals(proof, previousProof)
                            && editable.isPriorityVerified());
                    if ("needs_info".equals(editable.getStatus())) editable.setStatus("pending");
                    editable.setSubmittedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                    student.setEmergencyContactName(emergencyName);
                    student.setEmergencyContactPhone(emergencyPhone);
                    studentRepo.save(student);
                    registrationRepo.save(editable);
                    notifySystemAdmins("Sinh viên đã cập nhật hồ sơ đăng ký",
                            "Hồ sơ " + editable.getRegistrationCode() + " đã được cập nhật và sẵn sàng xét duyệt.",
                            "room_registration", editable.getId());
                    return "Đã cập nhật hồ sơ. Minh chứng cũ được giữ nếu bạn không tải file mới.";
                }

                boolean hasPending = registrationRepo.findByStudentIdOrderBySubmittedAtDesc(student.getId()).stream()
                        .anyMatch(r -> "pending".equals(r.getStatus()) || "needs_info".equals(r.getStatus()) || "waiting_list".equals(r.getStatus()));
                if (hasPending) {
                    throw new IllegalStateException("Bạn hiện đang có một hồ sơ đăng ký hoặc đề nghị đổi phòng đang chờ xử lý.");
                }
                if ("room_transfer".equals(formType)) {
                    if (existingActive == null) throw new IllegalStateException("Bạn chưa có hợp đồng lưu trú hợp lệ để đổi phòng.");
                    boolean checkedIn = occupancyRepo.findByContractId(existingActive.getId())
                            .map(o -> o.getCheckedInAt() != null && o.getCheckedOutAt() == null).orElse(false);
                    if (!checkedIn) throw new IllegalStateException("Bạn cần nhận phòng theo hợp đồng đang hiệu lực trước khi gửi đơn đổi phòng.");
                } else {
                    if (existingActive != null) throw new IllegalStateException("Mỗi sinh viên chỉ được đăng ký 1 phòng. Nếu muốn chuyển, hãy gửi Đơn đề nghị đổi phòng.");
                    if (registrationRepo.findByStudentIdOrderBySubmittedAtDesc(student.getId()).stream()
                            .anyMatch(r -> "contracted".equals(r.getStatus()))) {
                        throw new IllegalStateException("Bạn đã được phân phòng trong hệ thống. Mỗi sinh viên chỉ được đăng ký một phòng.");
                    }
                }

                LocalDate start = "room_transfer".equals(formType) ? LocalDate.now() : LocalDate.parse(form.get("startDate"));
                LocalDate end = "room_transfer".equals(formType)
                        ? (existingActive != null ? existingActive.getEndDate() : LocalDate.now().plusMonths(6))
                        : LocalDate.parse(form.get("endDate"));
                if (!end.isAfter(start)) throw new IllegalStateException("Ngày kết thúc phải sau ngày bắt đầu.");

                String proofPath = proofFile == null || proofFile.isEmpty() ? "" : storeRegistrationProof(proofFile);
                if (!"Không".equals(priority) && proofPath.isBlank())
                    throw new IllegalArgumentException("Cần tải lên minh chứng để đăng ký diện ưu tiên.");

                List<String> noteParts = new ArrayList<>();
                if ("room_transfer".equals(formType) && existingActive != null) {
                    noteParts.add("[Yêu cầu đổi phòng từ " + existingActive.getBed().getRoom().getBuilding().getName()
                            + " - P." + existingActive.getBed().getRoom().getRoomNumber() + " (" + existingActive.getBed().getBedNumber() + ")]");
                }
                addTag(noteParts, "Ưu tiên", priority);
                addTag(noteParts, "Minh chứng", proofPath);
                addTag(noteParts, "Vị trí", bedPosition);
                addTag(noteParts, "Tầng", floorPreference);
                if ("yes".equals(parking)) addTag(noteParts, "Gửi xe", vehicle);
                noteParts.add("[Khẩn cấp: " + emergencyName + " - " + emergencyPhone + "]");
                if (!freeNote.isBlank()) noteParts.add(freeNote);

                RoomRegistration reg = new RoomRegistration();
                reg.setRegistrationCode("PENDING-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
                reg.setStudentId(student.getId());
                reg.setPreferredBuildingId(preferredBuildingId);
                reg.setPreferredRoomType(roomType.isBlank() || "Mọi loại".equals(roomType) ? null : roomType);
                reg.setRequestedStartDate(start);
                reg.setRequestedEndDate(end);
                reg.setSubmittedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                reg.setStatus("pending");
                reg.setRegistrationType("room_transfer".equals(formType) ? "room_transfer" : "new_registration");
                reg.setNote(String.join(" · ", noteParts));
                student.setEmergencyContactName(emergencyName);
                student.setEmergencyContactPhone(emergencyPhone);
                studentRepo.save(student);
                reg = registrationRepo.save(reg);
                reg.setRegistrationCode(("room_transfer".equals(formType) ? "DP-" : "DK-") + String.format("%04d", reg.getId()));
                registrationRepo.save(reg);
                notifySystemAdmins("room_transfer".equals(formType) ? "Có đơn đề nghị đổi phòng mới" : "Có hồ sơ đăng ký phòng mới",
                        reg.getRegistrationCode() + " đang chờ xét duyệt.", "room_registration", reg.getId());
                return "Đã nộp hồ sơ thành công! Ban quản lý sẽ sớm xét duyệt.";
            }
            case "deposits" -> {
                Long contractId = Long.parseLong(form.get("contractId"));
                Contract c = contractRepo.findById(contractId).orElseThrow();
                List<DepositTransaction> transactions = depositRepo.findByContractId(contractId);
                BigDecimal completedNet = transactions.stream().filter(d -> "completed".equals(d.getStatus()))
                        .map(d -> "collected".equals(d.getTransactionType()) ? d.getAmount() : d.getAmount().negate())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                DepositTransaction req = new DepositTransaction();
                req.setContractId(c.getId());
                req.setTransactionCode("DC-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT));
                req.setMethod("bank_transfer");
                req.setStatus("pending");
                req.setTransactionDate(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                if (isStudent) {
                    if (!c.getStudent().getUserId().equals(user.getUserId())) throw new AccessDeniedException("Không hợp lệ.");
                    if (!Set.of("draft", "active").contains(c.getStatus())) throw new IllegalStateException("Chỉ nộp cọc cho hợp đồng nháp hoặc đang hiệu lực.");
                    if (transactions.stream().anyMatch(d -> "pending".equals(d.getStatus()) && "collected".equals(d.getTransactionType())))
                        throw new IllegalStateException("Đã có một yêu cầu nộp cọc đang chờ đối chiếu.");
                    BigDecimal remaining = c.getDepositAmount().subtract(completedNet);
                    if (remaining.signum() <= 0) throw new IllegalStateException("Khoản cọc đã được đối soát đủ.");
                    req.setTransactionType("collected");
                    req.setAmount(remaining);
                    req.setReason("Yêu cầu nộp tiền cọc; chờ đối chiếu giao dịch thực nhận.");
                    req = depositRepo.save(req);
                    req.setTransactionCode(compactCode("DC", req.getId()));
                    depositRepo.save(req);
                    return "Đã tạo yêu cầu nộp cọc. Hợp đồng chỉ được kích hoạt sau khi kế toán xác nhận.";
                }

                if (!Set.of("expired", "terminated", "cancelled").contains(c.getStatus()))
                    throw new IllegalStateException("Chỉ hoàn hoặc khấu trừ cọc cho hợp đồng đã kết thúc.");
                String transactionType = form.getOrDefault("transactionType", "");
                String reason = form.getOrDefault("reason", "").trim();
                String method = form.getOrDefault("method", "");
                BigDecimal amount;
                try { amount = new BigDecimal(form.getOrDefault("amount", "").trim()); }
                catch (RuntimeException ex) { throw new IllegalArgumentException("Số tiền quyết toán chưa hợp lệ."); }
                if (!Set.of("refunded", "deducted").contains(transactionType))
                    throw new IllegalArgumentException("Nghiệp vụ quyết toán cọc không hợp lệ.");
                if (amount.signum() <= 0 || reason.length() < 1 || reason.length() > 500)
                    throw new IllegalArgumentException("Số tiền phải dương và cần ghi rõ biên bản hoặc lý do.");
                if (!Set.of("bank_transfer", "cash", "online", "other").contains(method))
                    throw new IllegalArgumentException("Hình thức quyết toán không hợp lệ.");
                BigDecimal pendingSettlements = transactions.stream().filter(d -> "pending".equals(d.getStatus())
                                && Set.of("refunded", "deducted").contains(d.getTransactionType()))
                        .map(DepositTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal available = completedNet.subtract(pendingSettlements);
                if (amount.compareTo(available) > 0)
                    throw new IllegalStateException("Tiền cọc còn có thể quyết toán tối đa " + KtxUtil.formatMoney(available.max(BigDecimal.ZERO)) + " ₫.");
                if (transactions.stream().anyMatch(d -> "pending".equals(d.getStatus()) && "collected".equals(d.getTransactionType())))
                    throw new IllegalStateException("Còn giao dịch thu cọc chờ đối soát; hãy xử lý trước khi quyết toán.");
                req.setTransactionType(transactionType);
                req.setAmount(amount);
                req.setMethod(method);
                req.setReason(reason);
                req = depositRepo.save(req);
                req.setTransactionCode(compactCode("refunded".equals(transactionType) ? "HT" : "KH", req.getId()));
                depositRepo.save(req);
                notifyUser(c.getStudent().getUserId(), "refunded".equals(transactionType) ? "Đã lập yêu cầu hoàn tiền cọc" : "Đã lập khoản khấu trừ tiền cọc",
                        req.getTransactionCode() + " · " + KtxUtil.formatMoney(amount) + " ₫ đang chờ đối soát.",
                        "billing", "contract", c.getId());
                return "Đã lập khoản quyết toán cọc ở trạng thái chờ đối soát.";
            }
            case "refunds" -> {
                long paymentId = Long.parseLong(form.get("paymentId"));
                BigDecimal amount = new BigDecimal(form.get("amount"));
                String method = form.getOrDefault("method", "bank_transfer");
                String reason = form.getOrDefault("reason", "").trim();
                if (amount.signum() <= 0 || reason.isBlank() || reason.length() > 500
                        || !Set.of("bank_transfer", "cash", "online", "other").contains(method)) {
                    throw new IllegalArgumentException("Cần nhập số tiền dương, lý do tối đa 500 ký tự và phương thức hoàn hợp lệ.");
                }
                Map<String, Object> payment = jdbcTemplate.queryForMap("""
                        SELECT p.amount, p.status, c.student_id, s.user_id
                        FROM payments p JOIN invoices i ON i.id=p.invoice_id
                        JOIN contracts c ON c.id=i.contract_id JOIN students s ON s.id=c.student_id
                        WHERE p.id=? FOR UPDATE
                        """, paymentId);
                if (!"completed".equals(payment.get("status"))) throw new IllegalStateException("Chỉ hoàn khoản thanh toán đã được đối soát.");
                if (isStudent && !Objects.equals(((Number) payment.get("user_id")).longValue(), user.getUserId())) {
                    throw new AccessDeniedException("Không có quyền tạo yêu cầu hoàn cho khoản thanh toán này.");
                }
                BigDecimal alreadyReserved = jdbcTemplate.queryForObject("SELECT COALESCE(SUM(amount),0) FROM payment_refunds WHERE payment_id=? AND status IN ('pending','completed')", BigDecimal.class, paymentId);
                BigDecimal paid = (BigDecimal) payment.get("amount");
                if (alreadyReserved.add(amount).compareTo(paid) > 0) throw new IllegalStateException("Số tiền hoàn vượt quá số tiền thanh toán còn có thể hoàn.");
                jdbcTemplate.update("INSERT INTO payment_refunds(payment_id,refund_code,amount,reason,status,method,created_at) VALUES (?,?,?,?,?,?,?)",
                        paymentId, "HT-PENDING-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT), amount, reason, "pending", method, LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                Long refundId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
                if (refundId != null) {
                    jdbcTemplate.update("UPDATE payment_refunds SET refund_code=? WHERE id=?", compactCode("HT", refundId), refundId);
                    notifyUser(((Number) payment.get("user_id")).longValue(), "Đã tạo yêu cầu hoàn tiền",
                            "Yêu cầu " + compactCode("HT", refundId) + " · " + KtxUtil.formatMoney(amount) + " ₫ đang chờ đối soát.",
                            "billing", "payment_refund", refundId);
                }
                return "Đã tạo yêu cầu hoàn tiền ở trạng thái chờ đối soát.";
            }
            case "services" -> {
                if (isStudent) {
                    Student s = ensureStudent(user);
                    Contract c = activeStudentContract(s.getId());
                    Long serviceId = Long.parseLong(form.get("serviceId"));
                    ServiceEntity svc = serviceRepo.findById(serviceId).filter(ServiceEntity::isActive)
                            .orElseThrow(() -> new IllegalStateException("Dịch vụ không còn được cung cấp."));
                    if (subscriptionRepo.existsByContractIdAndServiceIdAndStatus(c.getId(), serviceId, "active")) {
                        throw new IllegalStateException("Dịch vụ này đã được đăng ký.");
                    }
                    ServiceSubscription sub = new ServiceSubscription();
                    sub.setContractId(c.getId());
                    sub.setServiceId(serviceId);
                    sub.setStartDate(LocalDate.now());
                    sub.setQuantity(BigDecimal.ONE);
                    sub.setAgreedUnitPrice(svc.getUnitPrice());
                    sub.setStatus("active");
                    sub.setNote("Đăng ký từ cổng sinh viên");
                    subscriptionRepo.save(sub);
                    return "Đã đăng ký dịch vụ thành công.";
                } else {
                    String code = form.getOrDefault("code", "").isBlank() ? nextServiceCode() : form.get("code").trim();
                    String name = form.getOrDefault("name", "").trim();
                    String unit = form.getOrDefault("unit", "").trim();
                    BigDecimal price;
                    try { price = new BigDecimal(form.getOrDefault("price", "").trim()); }
                    catch (RuntimeException ex) { throw new IllegalArgumentException("Đơn giá dịch vụ chưa hợp lệ."); }
                    String description = form.getOrDefault("description", "").trim();
                    if (code.length() < 1 || code.length() > 40 || name.length() < 1 || name.length() > 150
                            || unit.length() < 1 || unit.length() > 40 || price.signum() < 0 || description.length() > 1000)
                        throw new IllegalArgumentException("Mã, tên, đơn vị hoặc đơn giá dịch vụ chưa hợp lệ.");
                    if (serviceRepo.findAll().stream().anyMatch(existing -> code.equals(existing.getCode())))
                        throw new IllegalStateException("Mã dịch vụ đã được sử dụng.");
                    ServiceEntity s = new ServiceEntity();
                    s.setCode(code);
                    s.setName(name);
                    s.setUnit(unit);
                    s.setUnitPrice(price);
                    s.setMetered("true".equals(form.get("metered")));
                    s.setActive(true);
                    s.setDescription(description.isBlank() ? null : description);
                    serviceRepo.save(s);
                }
            }
            case "repairs" -> {
                Student s = ensureStudent(user);
                Contract c = activeStudentContract(s.getId());
                RepairRequest rr = new RepairRequest();
                rr.setRequestCode("SC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                rr.setStudentId(s.getId());
                rr.setRoomId(c.getBed().getRoomId());
                rr.setReportedByUserId(user.getUserId());
                rr.setTitle(form.get("title").trim());
                rr.setDescription(form.get("description").trim());
                String pri = form.getOrDefault("priority", "normal");
                rr.setPriority(Set.of("urgent", "high", "normal", "low").contains(pri) ? pri : "normal");
                rr.setStatus("submitted");
                repairRepo.save(rr);
            }
            case "buildings" -> {
                String code = form.getOrDefault("code", "").trim();
                String name = form.getOrDefault("name", "").trim();
                if (code.length() < 1 || code.length() > 30 || name.length() < 1 || name.length() > 150)
                    throw new IllegalArgumentException("Mã tòa cần 1–30 ký tự và tên tòa cần 1–150 ký tự.");
                if (buildingRepo.findByCode(code).isPresent()) throw new IllegalStateException("Mã tòa đã được sử dụng.");
                Building b = new Building();
                b.setCode(code);
                b.setName(name);
                b.setAddress(form.getOrDefault("address", "").isBlank() ? null : form.get("address").trim());
                b.setDescription(form.getOrDefault("description", "").isBlank() ? null : form.get("description").trim());
                buildingRepo.save(b);
            }
            case "rooms" -> {
                int cap;
                long buildingId;
                int floor;
                BigDecimal monthlyPrice;
                try {
                    cap = Integer.parseInt(form.getOrDefault("capacity", "").trim());
                    buildingId = Long.parseLong(form.getOrDefault("buildingId", "").trim());
                    floor = Integer.parseInt(form.getOrDefault("floor", "").trim());
                    monthlyPrice = new BigDecimal(form.getOrDefault("price", "").trim());
                } catch (RuntimeException ex) { throw new IllegalArgumentException("Thông tin phòng chưa đúng định dạng."); }
                if (cap < 1 || cap > 16) throw new IllegalStateException("Sức chứa cần từ 1 đến 16 giường.");
                Building building = buildingRepo.findById(buildingId).filter(Building::isActive)
                        .orElseThrow(() -> new IllegalStateException("Tòa nhà đã khóa hoặc không tồn tại; không thể thêm phòng."));
                String roomNumber = form.getOrDefault("roomNumber", "").trim();
                if (roomNumber.isBlank()) roomNumber = nextRoomNumberFor(buildingId, floor);
                String roomType = form.getOrDefault("roomType", "").trim();
                if (roomNumber.length() < 1 || roomNumber.length() > 30 || floor < 1 || monthlyPrice.signum() < 0
                        || roomType.length() < 1 || roomType.length() > 80)
                    throw new IllegalArgumentException("Mã phòng, tầng hoặc giá tháng chưa hợp lệ.");
                if (roomRepo.findByBuildingIdAndRoomNumber(buildingId, roomNumber).isPresent())
                    throw new IllegalStateException("Mã phòng đã được sử dụng trong tòa nhà này.");
                Room r = new Room();
                r.setBuildingId(building.getId());
                r.setRoomNumber(roomNumber);
                r.setFloorNumber(floor);
                r.setRoomType(roomType);
                r.setCapacity(cap);
                r.setMonthlyPrice(monthlyPrice);
                r.setStatus("available");
                r = roomRepo.save(r);
                for (int i = 1; i <= cap; i++) {
                    Bed bed = new Bed();
                    bed.setRoomId(r.getId());
                    bed.setBedNumber(String.format("G%02d", i));
                    bed.setStatus("available");
                    bedRepo.save(bed);
                }
            }
            case "beds" -> {
                long roomId = Long.parseLong(form.getOrDefault("roomId", ""));
                Room room = roomRepo.findById(roomId).filter(r -> !"inactive".equals(r.getStatus())
                                && r.getBuilding() != null && r.getBuilding().isActive())
                        .orElseThrow(() -> new IllegalStateException("Phòng đã ngừng sử dụng hoặc tòa nhà đã khóa."));
                List<Bed> roomBeds = bedRepo.findByRoomId(roomId);
                if (room.getCapacity() >= 16 || roomBeds.size() != room.getCapacity())
                    throw new IllegalStateException("Phòng đã đạt giới hạn 16 giường hoặc số giường chưa đồng bộ với sức chứa.");
                String bedNumber = form.getOrDefault("bedNumber", "").trim();
                if (bedNumber.isBlank() || bedNumber.length() > 30)
                    throw new IllegalArgumentException("Mã giường cần từ 1 đến 30 ký tự.");
                if (bedRepo.findByRoomIdAndBedNumber(roomId, bedNumber).isPresent())
                    throw new IllegalStateException("Mã giường đã tồn tại trong phòng này.");
                Bed bed = new Bed(); bed.setRoomId(roomId); bed.setBedNumber(bedNumber); bed.setStatus("available");
                bedRepo.save(bed);
                room.setCapacity(room.getCapacity() + 1);
                if ("full".equals(room.getStatus())) room.setStatus("available");
                room.setUpdatedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                roomRepo.save(room);
            }
            case "rules" -> {
                DormitoryRule rule = new DormitoryRule();
                String title = form.getOrDefault("title", "").trim();
                String version = form.getOrDefault("version", "").trim();
                String content = form.getOrDefault("content", "").trim();
                LocalDate effectiveFrom;
                try { effectiveFrom = LocalDate.parse(form.getOrDefault("effectiveFrom", "")); }
                catch (RuntimeException ex) { throw new IllegalArgumentException("Ngày hiệu lực không hợp lệ."); }
                if (title.length() < 1 || title.length() > 200 || version.length() < 1 || version.length() > 30 || content.isEmpty())
                    throw new IllegalArgumentException("Tên nội quy, phiên bản và nội dung không được để trống hoặc vượt độ dài cho phép.");
                if (effectiveFrom.isAfter(LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))))
                    throw new IllegalArgumentException("Ngày hiệu lực không được ở tương lai; hãy tạo phiên bản mới vào đúng ngày áp dụng.");
                if (ruleRepo.findAll().stream().anyMatch(existing -> title.equals(existing.getTitle()) && version.equals(existing.getVersion())))
                    throw new IllegalStateException("Phiên bản nội quy này đã tồn tại.");
                ruleRepo.findAll().stream().filter(existing -> title.equals(existing.getTitle()) && existing.isActive())
                        .forEach(existing -> existing.setActive(false));
                rule.setTitle(title);
                rule.setVersion(version);
                rule.setEffectiveFrom(effectiveFrom);
                rule.setContent(content);
                rule.setCreatedByUserId(user.getUserId());
                ruleRepo.save(rule);
            }
            case "payments" -> {
                Long contractId = Long.parseLong(form.get("contractId"));
                LocalDate ps;
                LocalDate pe;
                LocalDate dueDate;
                try {
                    ps = LocalDate.parse(form.getOrDefault("periodStart", ""));
                    pe = LocalDate.parse(form.getOrDefault("periodEnd", ""));
                    dueDate = LocalDate.parse(form.getOrDefault("dueDate", ""));
                } catch (RuntimeException ex) { throw new IllegalArgumentException("Ngày kỳ hóa đơn hoặc hạn thanh toán không hợp lệ."); }
                if (!pe.isAfter(ps)) throw new IllegalStateException("Kỳ đến phải sau kỳ bắt đầu.");
                Contract c = contractRepo.findById(contractId).filter(contract -> "active".equals(contract.getStatus()))
                        .orElseThrow(() -> new IllegalStateException("Không tìm thấy hợp đồng đang hiệu lực để lập hóa đơn."));
                if (ps.isBefore(c.getStartDate()) || pe.isAfter(c.getEndDate()))
                    throw new IllegalStateException("Kỳ hóa đơn phải nằm trong thời hạn của hợp đồng.");
                LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                if (dueDate.isBefore(today)) throw new IllegalStateException("Hạn thanh toán không được nằm trước ngày lập hóa đơn.");
                List<Invoice> existingInvoices = invoiceRepo.findByContractIdOrderByIssuedAtDesc(contractId);
                boolean overlapsRent = existingInvoices.stream().filter(inv -> !"void".equals(inv.getStatus()))
                        .filter(inv -> inv.getPeriodStart().isBefore(pe) && inv.getPeriodEnd().isAfter(ps))
                        .anyMatch(inv -> invoiceItemRepo.findByInvoiceId(inv.getId()).stream().anyMatch(item -> "room_rent".equals(item.getItemType())));
                if (overlapsRent) throw new IllegalStateException("Kỳ hóa đơn bị trùng hoặc chồng lấn với hóa đơn đã lập.");
                long days = ChronoUnit.DAYS.between(ps, pe);
                BigDecimal cycles = BigDecimal.valueOf(days).divide(new BigDecimal("30"), 3, RoundingMode.HALF_UP);
                BigDecimal rentAmount = c.getMonthlyPrice().multiply(cycles).setScale(0, RoundingMode.HALF_UP);
                LocalDateTime issuedAt = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                Invoice inv = new Invoice();
                inv.setInvoiceCode("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
                inv.setContractId(contractId);
                inv.setPeriodStart(ps);
                inv.setPeriodEnd(pe);
                inv.setIssuedAt(issuedAt);
                inv.setDueDate(dueDate);
                inv.setStatus("issued");
                inv.setNote("Tiền lưu trú và dịch vụ");
                inv = invoiceRepo.save(inv);
                inv.setInvoiceCode(compactCode("INV", inv.getId()));
                invoiceRepo.save(inv);

                InvoiceItem item = new InvoiceItem();
                item.setInvoiceId(inv.getId());
                item.setItemType("room_rent");
                item.setDescription("Tiền phòng · " + cycles.toPlainString() + " chu kỳ 30 ngày ("
                        + ps.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "–" + pe.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")");
                item.setQuantity(cycles);
                item.setUnitPrice(c.getMonthlyPrice());
                item.setAmount(rentAmount);
                invoiceItemRepo.save(item);

                List<ServiceUsage> existingUsages = usageRepo.findAll();
                for (ServiceSubscription subscription : subscriptionRepo.findByContractId(contractId).stream()
                        .filter(s -> "active".equals(s.getStatus()) && s.getService() != null && !s.getService().isMetered())
                        .filter(s -> s.getStartDate().isBefore(pe) && (s.getEndDate() == null || !s.getEndDate().isBefore(ps)))
                        .toList()) {
                    LocalDate usageStart = subscription.getStartDate().isAfter(ps) ? subscription.getStartDate() : ps;
                    LocalDate usageEnd = subscription.getEndDate() != null && subscription.getEndDate().isBefore(pe) ? subscription.getEndDate() : pe;
                    if (!usageEnd.isAfter(usageStart)) continue;
                    boolean exists = existingUsages.stream().anyMatch(usage -> Objects.equals(usage.getContractId(), contractId)
                            && Objects.equals(usage.getServiceId(), subscription.getServiceId())
                            && usageStart.equals(usage.getPeriodStart()) && usageEnd.equals(usage.getPeriodEnd()));
                    if (exists) continue;
                    ServiceUsage usage = new ServiceUsage();
                    usage.setServiceId(subscription.getServiceId()); usage.setContractId(contractId);
                    usage.setPeriodStart(usageStart); usage.setPeriodEnd(usageEnd);
                    usage.setQuantity(subscription.getQuantity()); usage.setUnitPrice(subscription.getAgreedUnitPrice());
                    usage.setRecordedByUserId(user.getUserId());
                    usage.setNote("Phí gói " + subscription.getService().getName() + " theo đăng ký dịch vụ "
                            + usageStart.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "–" + usageEnd.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                    usage = usageRepo.save(usage); existingUsages.add(usage);
                }
                List<InvoiceItem> existingItems = invoiceItemRepo.findAll();
                for (ServiceUsage usage : existingUsages.stream().filter(usage -> Objects.equals(usage.getContractId(), contractId)
                        && usage.getPeriodEnd().isAfter(ps) && !usage.getPeriodEnd().isAfter(pe)
                        && existingItems.stream().noneMatch(existing -> Objects.equals(existing.getServiceUsageId(), usage.getId())))
                        .toList()) {
                    String description = usage.getService().getName() + " · gói dịch vụ "
                            + usage.getPeriodStart().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "–"
                            + usage.getPeriodEnd().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    if (hasColumn("service_usages", "utility_reading_id")) {
                        Long readingId = jdbcTemplate.queryForObject("SELECT utility_reading_id FROM service_usages WHERE id=?", Long.class, usage.getId());
                        if (readingId != null) {
                            UtilityReading reading = readingRepo.findById(readingId).orElse(null);
                            if (reading != null && reading.getMeter() != null) description = usage.getService().getName() + " · công tơ "
                                    + reading.getMeter().getMeterCode() + " · phòng " + reading.getMeter().getRoom().getRoomNumber()
                                    + " · kỳ " + usage.getPeriodStart().format(DateTimeFormatter.ofPattern("dd/MM")) + "–"
                                    + usage.getPeriodEnd().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        }
                    }
                    InvoiceItem serviceItem = new InvoiceItem();
                    serviceItem.setInvoiceId(inv.getId()); serviceItem.setItemType("service");
                    serviceItem.setServiceUsageId(usage.getId()); serviceItem.setDescription(description);
                    serviceItem.setQuantity(usage.getQuantity()); serviceItem.setUnitPrice(usage.getUnitPrice());
                    serviceItem.setAmount(usage.getQuantity().multiply(usage.getUnitPrice()).setScale(2, RoundingMode.HALF_UP));
                    invoiceItemRepo.save(serviceItem);
                }
            }
            case "users" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                String pwd = form.getOrDefault("password", "");
                if (!isStrongPassword(pwd)) throw new IllegalStateException("Mật khẩu cần ít nhất 12 ký tự, gồm chữ hoa, chữ thường, số và ký tự đặc biệt; mật khẩu phổ biến không được dùng.");
                String username = form.getOrDefault("username", "").trim();
                String fullName = form.getOrDefault("fullName", "").trim();
                String email = form.getOrDefault("email", "").trim();
                if (username.length() < 1 || username.length() > 100 || fullName.length() < 1 || fullName.length() > 200
                        || email.length() > 255 || (email.length() > 0 && !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")))
                    throw new IllegalArgumentException("Tên đăng nhập, họ tên hoặc email chưa hợp lệ.");
                if (userRepo.existsByUsername(username) || (!email.isBlank() && userRepo.existsByEmail(email)))
                    throw new IllegalStateException("Tên đăng nhập hoặc email đã được sử dụng.");
                Long roleId = Long.parseLong(form.getOrDefault("roleId", ""));
                Role role = roleRepo.findById(roleId).orElseThrow(() -> new IllegalArgumentException("Vai trò không tồn tại."));
                if (!"student".equals(role.getCode()) && !user.hasPermission("roles.manage"))
                    throw new AccessDeniedException("Bạn không có quyền tạo tài khoản cho vai trò nhân viên.");
                if ("system_admin".equals(role.getCode()) && !hasRole(user, "system_admin"))
                    throw new AccessDeniedException("Chỉ Quản trị hệ thống mới được tạo tài khoản mang vai trò Quản trị hệ thống.");
                User u = new User();
                u.setUsername(username);
                u.setFullName(fullName);
                u.setEmail(email.isBlank() ? null : email);
                u.setPasswordHash(passwordEncoder.encode(pwd));
                u.setActive(true);
                u = userRepo.save(u);

                UserRole ur = new UserRole();
                ur.setUserId(u.getId());
                ur.setRoleId(roleId);
                userRoleRepo.save(ur);

                if ("student".equals(role.getCode())) {
                    Student st = new Student();
                    st.setUserId(u.getId());
                    st.setStudentCode("SV-" + LocalDate.now().getYear() + "-" + String.format("%05d", u.getId()));
                    studentRepo.save(st);
                }
            }
            case "assets" -> {
                long roomId = Long.parseLong(form.getOrDefault("roomId", ""));
                long assetTypeId = Long.parseLong(form.getOrDefault("assetTypeId", ""));
                String name = form.getOrDefault("name", "").trim();
                String tag = form.getOrDefault("assetTag", "").trim();
                String condition = form.getOrDefault("condition", "");
                int quantity = Integer.parseInt(form.getOrDefault("quantity", "0"));
                String note = form.getOrDefault("note", "").trim();
                if (quantity < 1 || name.length() < 1 || name.length() > 150 || tag.length() > 60
                        || !Set.of("new", "good", "worn", "damaged", "disposed").contains(condition) || note.length() > 500)
                    throw new IllegalArgumentException("Tên, mã, số lượng hoặc tình trạng tài sản chưa hợp lệ.");
                Room assetRoom = roomRepo.findById(roomId).filter(r -> !"inactive".equals(r.getStatus())
                        && r.getBuilding() != null && r.getBuilding().isActive())
                        .orElseThrow(() -> new IllegalStateException("Phòng đã ngừng sử dụng hoặc tòa nhà đã khóa."));
                assetTypeRepo.findById(assetTypeId).orElseThrow(() -> new IllegalStateException("Nhóm tài sản không tồn tại."));
                if (!tag.isBlank() && assetRepo.findAll().stream().anyMatch(a -> tag.equals(a.getAssetTag())))
                    throw new IllegalStateException("Mã tài sản đã được sử dụng.");
                RoomAsset a = new RoomAsset();
                a.setRoomId(assetRoom.getId()); a.setAssetTypeId(assetTypeId);
                a.setAssetTag(tag.isBlank() ? null : tag); a.setName(name); a.setQuantity(quantity);
                a.setConditionStatus(condition);
                String acquiredAt = form.getOrDefault("acquiredAt", "").trim();
                if (!acquiredAt.isBlank()) a.setAcquiredAt(LocalDate.parse(acquiredAt));
                a.setNote(note.isBlank() ? null : note);
                a.setLastCheckedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                assetRepo.save(a);
            }
            case "meters" -> {
                long roomId = Long.parseLong(form.getOrDefault("roomId", ""));
                long serviceId = Long.parseLong(form.getOrDefault("serviceId", ""));
                String meterCode = form.getOrDefault("meterCode", "").trim();
                String note = form.getOrDefault("note", "").trim();
                if (meterCode.length() < 1 || meterCode.length() > 50 || note.length() > 500)
                    throw new IllegalArgumentException("Mã đồng hồ hoặc ghi chú chưa hợp lệ.");
                Room meterRoom = roomRepo.findById(roomId).filter(r -> !"inactive".equals(r.getStatus())
                        && r.getBuilding() != null && r.getBuilding().isActive())
                        .orElseThrow(() -> new IllegalStateException("Phòng đã ngừng sử dụng hoặc tòa nhà đã khóa."));
                ServiceEntity meterService = serviceRepo.findById(serviceId)
                        .filter(s -> s.isActive() && s.isMetered())
                        .orElseThrow(() -> new IllegalStateException("Đồng hồ chỉ gắn với dịch vụ tính theo chỉ số đang hoạt động."));
                if (meterRepo.findAll().stream().anyMatch(m -> meterCode.equals(m.getMeterCode())))
                    throw new IllegalStateException("Mã đồng hồ đã được sử dụng.");
                UtilityMeter m = new UtilityMeter();
                m.setRoomId(meterRoom.getId()); m.setServiceId(meterService.getId()); m.setMeterCode(meterCode);
                String installedAt = form.getOrDefault("installedAt", "").trim();
                if (!installedAt.isBlank()) {
                    LocalDate installed = LocalDate.parse(installedAt);
                    if (installed.isAfter(LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))))
                        throw new IllegalArgumentException("Ngày lắp đồng hồ không được nằm trong tương lai.");
                    m.setInstalledAt(installed);
                }
                m.setActive(true); m.setNote(note.isBlank() ? null : note);
                meterRepo.save(m);
            }
            case "utilities" -> {
                Long meterId = Long.parseLong(form.get("meterId"));
                UtilityMeter meter = meterRepo.findById(meterId).orElseThrow();
                LocalDate readingDate = LocalDate.parse(form.get("readingDate"));
                LocalDate today = LocalDate.now();
                if (!meter.isActive()) throw new IllegalStateException("Đồng hồ đã ngừng hoạt động hoặc không tồn tại.");
                if (readingDate.isAfter(today) || (meter.getInstalledAt() != null && readingDate.isBefore(meter.getInstalledAt())))
                    throw new IllegalStateException("Ngày ghi chỉ số phải từ ngày lắp đặt đến hôm nay.");
                UtilityReading prev = readingRepo.findTopByMeterIdOrderByReadingDateDesc(meterId).orElse(null);
                if (prev != null && !readingDate.isAfter(prev.getReadingDate())) {
                    throw new IllegalStateException("Ngày ghi chỉ số phải sau lần ghi gần nhất.");
                }
                BigDecimal curVal = new BigDecimal(form.get("currentValue"));
                if (curVal.signum() < 0) throw new IllegalStateException("Chỉ số mới không được âm.");
                BigDecimal prevVal = prev != null ? prev.getPreviousValue() : BigDecimal.ZERO;
                if (prev != null) prevVal = prev.getCurrentValue();
                if (curVal.compareTo(prevVal) < 0) {
                    throw new IllegalStateException("Chỉ số mới không được nhỏ hơn chỉ số trước.");
                }
                BigDecimal consumption = curVal.subtract(prevVal);
                if (readingPhoto == null || readingPhoto.isEmpty())
                    throw new IllegalStateException("Cần đính kèm ảnh công tơ để lưu biên bản chốt chỉ số.");
                String originalName = readingPhoto.getOriginalFilename() == null ? "" : Paths.get(readingPhoto.getOriginalFilename().replace('\\', '/')).getFileName().toString();
                String extension = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf('.')).toLowerCase(Locale.ROOT) : "";
                if (readingPhoto.getSize() > 8L * 1024 * 1024 || !Set.of(".jpg", ".jpeg", ".png").contains(extension))
                    throw new IllegalArgumentException("Ảnh công tơ phải là JPG hoặc PNG và không vượt quá 8 MB.");
                byte[] photoBytes;
                try { photoBytes = readingPhoto.getBytes(); }
                catch (IOException ex) { throw new IllegalStateException("Không đọc được ảnh công tơ.", ex); }
                boolean validJpeg = extension.equals(".jpg") || extension.equals(".jpeg");
                boolean validPhoto = validJpeg
                        ? photoBytes.length >= 3 && (photoBytes[0] & 0xff) == 0xff && (photoBytes[1] & 0xff) == 0xd8 && (photoBytes[2] & 0xff) == 0xff
                        : photoBytes.length >= 8 && Arrays.equals(Arrays.copyOf(photoBytes, 8), new byte[]{(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});
                if (!validPhoto) throw new IllegalArgumentException("Tệp tải lên không phải ảnh JPG hoặc PNG hợp lệ.");

                List<Contract> roomContracts = contractRepo.findByStatus("active").stream()
                        .filter(c -> c.getBed() != null && Objects.equals(c.getBed().getRoomId(), meter.getRoomId()))
                        .filter(c -> !readingDate.isBefore(c.getStartDate()) && !readingDate.isAfter(c.getEndDate()))
                        .sorted(Comparator.comparing(Contract::getId)).toList();
                UtilityReading ur = new UtilityReading();
                ur.setMeterId(meterId);
                ur.setReadingDate(readingDate);
                ur.setPreviousValue(prevVal);
                ur.setCurrentValue(curVal);
                ur.setConsumption(consumption);
                ur.setUnitPrice(meter.getService().getUnitPrice());
                ur.setTotalAmount(consumption.multiply(meter.getService().getUnitPrice()));
                ur.setRecordedByUserId(user.getUserId());
                ur.setNote(form.get("note"));
                readingRepo.save(ur);
                LocalDate pStart = prev != null ? prev.getReadingDate()
                        : meter.getInstalledAt() != null ? meter.getInstalledAt() : readingDate.minusDays(1);
                if (!pStart.isBefore(readingDate)) pStart = readingDate.minusDays(1);
                for (int i = 0; i < roomContracts.size(); i++) {
                    Contract c = roomContracts.get(i);
                    BigDecimal eachShare = consumption.divide(BigDecimal.valueOf(roomContracts.size()), 3, RoundingMode.HALF_UP);
                    BigDecimal share = i == roomContracts.size() - 1
                            ? consumption.subtract(eachShare.multiply(BigDecimal.valueOf(roomContracts.size() - 1))) : eachShare;
                    ServiceUsage su = new ServiceUsage();
                    su.setServiceId(meter.getServiceId());
                    su.setContractId(c.getId());
                    su.setPeriodStart(pStart);
                    su.setPeriodEnd(readingDate);
                    su.setQuantity(share);
                    su.setUnitPrice(meter.getService().getUnitPrice());
                    su.setRecordedByUserId(user.getUserId());
                    su.setNote("Đồng hồ " + meter.getMeterCode() + "; chỉ số " + prevVal + " → " + curVal
                            + "; tổng phòng " + consumption + "; phân bổ đều cho " + roomContracts.size() + " hợp đồng còn hiệu lực.");
                    su = usageRepo.save(su);
                    if (hasColumn("service_usages", "utility_reading_id")) {
                        jdbcTemplate.update("UPDATE service_usages SET utility_reading_id=? WHERE id=?", ur.getId(), su.getId());
                    } else if (i == 0 && hasColumn("utility_readings", "service_usage_id")) {
                        jdbcTemplate.update("UPDATE utility_readings SET service_usage_id=? WHERE id=?", su.getId(), ur.getId());
                    }
                }
                String storageKey = ur.getId() + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 24) + extension;
                Path uploadRoot = Paths.get("App_Data", "uploads", "utility-readings").toAbsolutePath().normalize();
                Path destination = uploadRoot.resolve(storageKey).normalize();
                if (!destination.startsWith(uploadRoot)) throw new IllegalStateException("Không thể xác định vị trí lưu ảnh công tơ.");
                try {
                    Files.createDirectories(uploadRoot);
                    Files.write(destination, photoBytes);
                } catch (IOException ex) {
                    throw new IllegalStateException("Không thể lưu ảnh chốt công tơ.", ex);
                }
                Document document = new Document(); document.setEntityType("utility_reading"); document.setEntityId(ur.getId());
                document.setUploadedByUserId(user.getUserId()); document.setOriginalName(originalName); document.setStorageKey(storageKey);
                document.setMimeType(extension.equals(".png") ? "image/png" : "image/jpeg"); document.setSizeBytes((long) photoBytes.length);
                document.setChecksumSha256(checksumSha256(photoBytes));
                document.setCreatedAt(LocalDateTime.now()); documentRepo.save(document);
                return "Đã ghi chỉ số và phân bổ sử dụng cho phòng.";
            }
            case "violations" -> {
                Long stId = Long.parseLong(form.get("studentId"));
                BigDecimal fine = new BigDecimal(form.get("fineAmount"));
                String title = form.getOrDefault("title", "").trim();
                LocalDate occurredDate;
                try { occurredDate = LocalDate.parse(form.getOrDefault("occurredAt", "")); }
                catch (RuntimeException ex) { throw new IllegalArgumentException("Ngày xảy ra vi phạm chưa hợp lệ."); }
                if (fine.signum() < 0 || title.length() < 1 || title.length() > 200
                        || occurredDate.isAfter(LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))))
                    throw new IllegalArgumentException("Nội dung vi phạm, mức phạt hoặc ngày xảy ra chưa hợp lệ.");
                Student targetStudent = studentRepo.findById(stId)
                        .orElseThrow(() -> new IllegalArgumentException("Sinh viên được chọn không tồn tại."));
                Long ruleId = null;
                String rawRuleId = form.getOrDefault("ruleId", "").trim();
                if (!rawRuleId.isBlank()) {
                    ruleId = Long.parseLong(rawRuleId);
                    ruleId = ruleRepo.findById(ruleId).filter(DormitoryRule::isActive).map(DormitoryRule::getId)
                            .orElseThrow(() -> new IllegalArgumentException("Nội quy được chọn không còn hiệu lực."));
                }
                StudentViolation v = new StudentViolation();
                v.setStudentId(stId);
                v.setRuleId(ruleId);
                Contract occurrenceContract = contractRepo.findAll().stream().filter(c -> Objects.equals(c.getStudentId(), stId)
                                && !"draft".equals(c.getStatus()) && !occurredDate.isBefore(c.getStartDate())
                                && !occurredDate.isAfter(c.getEndDate()))
                        .max(Comparator.comparing(Contract::getStartDate)).orElse(null);
                if (occurrenceContract != null) v.setContractId(occurrenceContract.getId());
                v.setRecordedByUserId(user.getUserId());
                v.setViolationCode("VP-PENDING-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
                v.setTitle(title);
                String description = form.getOrDefault("description", "").trim();
                v.setDescription(description.isBlank() ? null : description);
                v.setOccurredAt(occurredDate.atStartOfDay());
                v.setFineAmount(fine);
                v.setStatus("recorded");
                v = violationRepo.save(v);
                v.setViolationCode(compactCode("VP", v.getId()));
                violationRepo.save(v);
                notifyUser(targetStudent.getUserId(), "Đã lập biên bản vi phạm",
                        v.getViolationCode() + " · " + title + ". Vui lòng xem mục Vi phạm & Kỷ luật.",
                        "operation", "student_violation", v.getId());
            }
            case "notifications" -> {
                if (!user.hasPermission("users.manage")) throw new AccessDeniedException("Không có quyền gửi thông báo.");
                String[] target = form.getOrDefault("target", "").split(":", 2);
                if (target.length != 2) throw new IllegalArgumentException("Hãy chọn đối tượng nhận thông báo.");
                String targetKind = target[0], targetValue = target[1];
                List<Long> recipients = new ArrayList<>();
                if ("user".equals(targetKind)) {
                    long recipientId = Long.parseLong(targetValue);
                    User recipient = userRepo.findById(recipientId).filter(User::isActive).orElse(null);
                    if (recipient != null) recipients.add(recipient.getId());
                } else if ("role".equals(targetKind)) {
                    recipients = jdbcTemplate.query("SELECT DISTINCT ur.user_id FROM user_roles ur JOIN roles r ON r.id=ur.role_id JOIN users u ON u.id=ur.user_id WHERE r.code=? AND u.is_active=1",
                            (rs, rowNum) -> rs.getLong(1), targetValue);
                } else if ("building".equals(targetKind) || "room".equals(targetKind)) {
                    long targetId = Long.parseLong(targetValue);
                    String sql = "SELECT DISTINCT u.id FROM contracts c JOIN students s ON s.id=c.student_id JOIN users u ON u.id=s.user_id JOIN occupancy_records o ON o.contract_id=c.id JOIN beds b ON b.id=c.bed_id JOIN rooms r ON r.id=b.room_id WHERE c.status='active' AND o.checked_in_at IS NOT NULL AND o.checked_out_at IS NULL AND u.is_active=1 AND "
                            + ("building".equals(targetKind) ? "r.building_id=?" : "r.id=?");
                    recipients = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong(1), targetId);
                } else {
                    throw new IllegalArgumentException("Đối tượng nhận thông báo không hợp lệ.");
                }
                String title = form.getOrDefault("title", "").trim();
                String message = form.getOrDefault("message", "").trim();
                String type = form.getOrDefault("notificationType", "general");
                if (recipients.isEmpty()) throw new IllegalStateException("Đối tượng nhận hiện không có tài khoản đang hoạt động hoặc cư dân đang ở.");
                if (title.length() < 1 || title.length() > 200 || message.length() < 1 || message.length() > 2000
                        || !Set.of("general", "billing", "operation").contains(type))
                    throw new IllegalArgumentException("Tiêu đề, nội dung hoặc phân loại thông báo chưa hợp lệ.");
                for (Long recipient : recipients) {
                    Notification n = new Notification();
                    n.setUserId(recipient); n.setTitle(title); n.setMessage(message);
                    n.setNotificationType(type); n.setEntityType("announcement");
                    n.setCreatedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                    notificationRepo.save(n);
                }
            }
            default -> throw new IllegalStateException("Mục này chưa hỗ trợ tạo bản ghi.");
        }
        return "Đã lưu thay đổi thành công.";
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public String process(String section, Long id, String operation, Map<String, String> form, CustomUserPrincipal user) {
        boolean isStudent = user.isStudent();
        boolean isAdmin = !isStudent;
        requireOperationAccess(operation, user);

        switch (operation) {
            case "approve" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                RoomRegistration reg = registrationRepo.findById(id).orElseThrow();
                if (!Set.of("pending", "waiting_list").contains(reg.getStatus()))
                    throw new IllegalStateException("Đơn đăng ký không còn ở trạng thái chờ duyệt hoặc đã được xử lý.");
                Student applicant = studentRepo.findById(reg.getStudentId()).orElseThrow();
                if (applicant.getGender() == null || applicant.getGender().isBlank() || "unspecified".equals(applicant.getGender()))
                    throw new IllegalStateException("Chưa thể xếp phòng: hồ sơ sinh viên chưa có giới tính đã xác minh.");
                boolean isTransfer = "room_transfer".equals(reg.getRegistrationType());
                if (!isTransfer && contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(reg.getStudentId(), "active").size() > 0
                        || !isTransfer && contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(reg.getStudentId(), "draft").size() > 0)
                    throw new IllegalStateException("Sinh viên đã có hợp đồng đang hiệu lực hoặc chờ hoàn tất; không thể duyệt thêm đơn mới.");

                java.util.function.Predicate<Bed> eligible = b -> b.getRoom() != null
                        && "available".equals(b.getStatus()) && "available".equals(b.getRoom().getStatus())
                        && b.getRoom().getBuilding() != null && b.getRoom().getBuilding().isActive()
                        && (reg.getPreferredBuildingId() == null || reg.getPreferredBuildingId().equals(b.getRoom().getBuildingId()))
                        && (reg.getPreferredRoomType() == null || reg.getPreferredRoomType().isBlank()
                            || reg.getPreferredRoomType().equals(b.getRoom().getRoomType()))
                        && contractRepo.findAll().stream().noneMatch(c -> b.getId().equals(c.getBedId())
                            && Set.of("active", "draft").contains(c.getStatus()));
                Bed freeBed = null;
                if (form.get("bedId") != null && !form.get("bedId").isBlank()) {
                    long bedId = Long.parseLong(form.get("bedId"));
                    freeBed = bedRepo.findById(bedId).filter(eligible).orElseThrow(() ->
                            new IllegalStateException("Giường được chỉ định không còn khả dụng hoặc không đúng nguyện vọng tòa/loại phòng."));
                } else {
                    freeBed = bedRepo.findByStatus("available").stream().filter(eligible)
                            .sorted(Comparator.comparing((Bed b) -> b.getRoom().getBuilding().getCode())
                                    .thenComparing(b -> b.getRoom().getRoomNumber()).thenComparing(Bed::getBedNumber))
                            .findFirst().orElse(null);
                }
                if (freeBed == null) throw new IllegalStateException("Không còn giường trống phù hợp với nguyện vọng. Hãy chuyển hồ sơ vào danh sách chờ hoặc chọn giường phù hợp.");

                if (isTransfer) {
                    Contract existing = contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(reg.getStudentId(), "active")
                            .stream().findFirst().orElseThrow(() -> new IllegalStateException("Không tìm thấy hợp đồng đang lưu trú để đổi phòng."));
                    OccupancyRecord occupancy = occupancyRepo.findByContractId(existing.getId()).orElse(null);
                    if (occupancy == null || occupancy.getCheckedInAt() == null || occupancy.getCheckedOutAt() != null)
                        throw new IllegalStateException("Sinh viên chưa nhận phòng hoặc hợp đồng không còn hiệu lực nhận phòng.");
                    Bed oldBed = bedRepo.findById(existing.getBedId()).orElseThrow();
                    oldBed.setStatus("available"); bedRepo.save(oldBed);
                    freeBed.setStatus("occupied"); bedRepo.save(freeBed);
                    existing.setBedId(freeBed.getId()); existing.setMonthlyPrice(freeBed.getRoom().getMonthlyPrice());
                    contractRepo.save(existing);
                    ContractAmendment amendment = new ContractAmendment();
                    amendment.setContractId(existing.getId());
                    amendment.setAmendmentCode("PL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                    amendment.setAmendmentType("room_transfer");
                    amendment.setOldValues("{\"bedId\":" + oldBed.getId() + "}");
                    amendment.setNewValues("{\"bedId\":" + freeBed.getId() + "}");
                    amendment.setReason("Đổi phòng theo nguyện vọng sinh viên");
                    amendment.setEffectiveDate(LocalDate.now()); amendment.setCreatedByUserId(user.getUserId());
                    amendment.setSignedAt(LocalDateTime.now()); amendmentRepo.save(amendment);
                    reg.setStatus("approved"); registrationRepo.save(reg);
                    saveReview(reg.getId(), user.getUserId(), "approved", "Đã duyệt đổi phòng và cập nhật phụ lục hợp đồng.");
                    markRoomFullIfNeeded(freeBed);
                    notifyUser(applicant.getUserId(), "Đơn đổi phòng đã được duyệt",
                            "Bạn đã được chuyển sang " + freeBed.getRoom().getBuilding().getName() + " - P." + freeBed.getRoom().getRoomNumber() + " (Giường " + freeBed.getBedNumber() + ").",
                            "operation", "contract", existing.getId());
                    return "Đã duyệt đổi phòng sang " + freeBed.getRoom().getRoomNumber() + " - " + freeBed.getBedNumber();
                }

                freeBed.setStatus("occupied"); bedRepo.save(freeBed); markRoomFullIfNeeded(freeBed);
                LocalDateTime now = LocalDateTime.now();
                Contract c = new Contract();
                c.setContractCode("HD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                        + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                c.setRegistrationId(reg.getId()); c.setStudentId(reg.getStudentId()); c.setBedId(freeBed.getId());
                c.setCreatedByUserId(user.getUserId()); c.setStartDate(reg.getRequestedStartDate()); c.setEndDate(reg.getRequestedEndDate());
                c.setMonthlyPrice(freeBed.getRoom().getMonthlyPrice()); c.setDepositAmount(freeBed.getRoom().getMonthlyPrice());
                c.setStatus("draft"); c.setTerms("Hợp đồng đã được duyệt phân phòng. Tiền cọc được ghi nhận riêng trong sổ cọc; thời hạn giữ chỗ là 48 giờ.");
                c.setCreatedAt(now); c = contractRepo.save(c);
                reg.setStatus("contracted"); registrationRepo.save(reg);

                Invoice invoice = new Invoice();
                invoice.setInvoiceCode("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                invoice.setContractId(c.getId()); invoice.setPeriodStart(reg.getRequestedStartDate());
                invoice.setPeriodEnd(reg.getRequestedStartDate().plusDays(30)); invoice.setIssuedAt(now);
                invoice.setDueDate(now.plusHours(48).toLocalDate()); invoice.setStatus("issued");
                invoice.setNote("Tiền phòng tháng đầu. Tiền cọc được yêu cầu và đối soát riêng trong sổ cọc.");
                invoice = invoiceRepo.save(invoice);
                InvoiceItem rent = new InvoiceItem(); rent.setInvoiceId(invoice.getId()); rent.setItemType("room_rent");
                rent.setDescription("Tiền phòng chu kỳ 30 ngày (" + freeBed.getRoom().getRoomNumber() + ")");
                rent.setQuantity(BigDecimal.ONE); rent.setUnitPrice(freeBed.getRoom().getMonthlyPrice());
                rent.setAmount(freeBed.getRoom().getMonthlyPrice()); invoiceItemRepo.save(rent);
                String comment = form.getOrDefault("comment", "Đã duyệt hồ sơ và xếp phòng " + freeBed.getRoom().getRoomNumber() + " · Giường " + freeBed.getBedNumber() + ".");
                saveReview(reg.getId(), user.getUserId(), "approved", comment);
                notifyUser(applicant.getUserId(), "Hồ sơ đăng ký phòng đã được phê duyệt",
                        "Hồ sơ " + reg.getRegistrationCode() + " đã được cấp chỗ tại " + freeBed.getRoom().getBuilding().getName()
                                + " · Phòng " + freeBed.getRoom().getRoomNumber() + " · Giường " + freeBed.getBedNumber()
                                + ". Hạn giữ chỗ đến " + now.plusHours(48).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + ".",
                        "operation", "room_registration", reg.getId());
                return "Đã duyệt hồ sơ và tạo hợp đồng nháp " + c.getContractCode() + "; giường được giữ trong 48 giờ.";
            }
            case "reject" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                RoomRegistration reg = registrationRepo.findById(id).orElseThrow();
                if (!Set.of("pending", "needs_info", "waiting_list").contains(reg.getStatus())) {
                    throw new IllegalStateException("Hồ sơ này đã được xử lý.");
                }
                reg.setStatus("rejected");
                registrationRepo.save(reg);
                RegistrationReview rv = new RegistrationReview();
                rv.setRegistrationId(id);
                rv.setReviewerUserId(user.getUserId());
                rv.setDecision("rejected");
                rv.setComment(form.getOrDefault("comment", "Không đủ điều kiện tiếp nhận."));
                reviewRepo.save(rv);
            }
            case "request-changes", "waitlist" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                RoomRegistration reg = registrationRepo.findById(id).orElseThrow();
                if (!Set.of("pending", "needs_info", "waiting_list").contains(reg.getStatus())) {
                    throw new IllegalStateException("Chỉ xử lý được hồ sơ chưa hoàn tất.");
                }
                boolean waitlist = "waitlist".equals(operation);
                String comment = form.getOrDefault("comment", waitlist
                        ? "Chuyển vào danh sách chờ do hiện chưa còn giường phù hợp."
                        : "Vui lòng bổ sung thông tin hoặc minh chứng còn thiếu.");
                reg.setStatus(waitlist ? "waiting_list" : "needs_info");
                registrationRepo.save(reg);
                RegistrationReview review = new RegistrationReview();
                review.setRegistrationId(id);
                review.setReviewerUserId(user.getUserId());
                review.setDecision(waitlist ? "waitlist" : "requested_changes");
                review.setComment(comment);
                reviewRepo.save(review);
                return waitlist ? "Đã chuyển hồ sơ vào danh sách chờ." : "Đã yêu cầu sinh viên bổ sung hồ sơ.";
            }
            case "priority-verify" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                RoomRegistration reg = registrationRepo.findById(id).orElseThrow();
                String priority = KtxUtil.extractNoteField(reg.getNote(), "[Ưu tiên:");
                String proof = KtxUtil.extractNoteField(reg.getNote(), "[Minh chứng:");
                if (priority == null || proof == null) throw new IllegalStateException("Hồ sơ thiếu diện ưu tiên hoặc minh chứng.");
                Path root = Paths.get("App_Data", "uploads", "proofs").toAbsolutePath().normalize();
                Path proofPath = root.resolve(Paths.get(proof.replace('\\', '/')).getFileName()).normalize();
                if (!proofPath.startsWith(root) || !Files.isRegularFile(proofPath)) throw new IllegalStateException("Không tìm thấy tệp minh chứng cần xác minh.");
                reg.setPriorityVerified(true);
                registrationRepo.save(reg);
                return "Đã xác minh diện ưu tiên; hồ sơ được tính điểm ưu tiên.";
            }
            case "registration-cancel" -> {
                RoomRegistration reg = registrationRepo.findById(id).orElseThrow();
                if (!reg.getStudent().getUserId().equals(user.getUserId())) throw new AccessDeniedException("Không có quyền.");
                if (!Set.of("pending", "needs_info", "waiting_list").contains(reg.getStatus())) {
                    throw new IllegalStateException("Chỉ được hủy hồ sơ chưa hoàn tất xét duyệt.");
                }
                reg.setStatus("cancelled");
                registrationRepo.save(reg);
            }
            case "student-sign" -> {
                if (!isStudent) throw new AccessDeniedException("Thao tác này chỉ dành cho sinh viên.");
                Contract c = contractRepo.findById(id).orElseThrow();
                if (!c.getStudent().getUserId().equals(user.getUserId())) throw new AccessDeniedException("Không có quyền.");
                if (!"draft".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được ký điện tử đối với hợp đồng nháp (draft).");
                }
                c.setSignedAt(LocalDateTime.now());
                c.setTerms("Sinh viên đã ký điện tử cam kết thực hiện đầy đủ nội quy KTX.");
                contractRepo.save(c);
                notifySystemAdmins("Sinh viên đã ký hợp đồng online",
                        user.getFullName() + " đã ký cam kết hợp đồng " + c.getContractCode() + ".", "contract", id);
                return "Đã ký xác nhận hợp đồng điện tử thành công.";
            }
            case "sign" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Contract c = contractRepo.findById(id).orElseThrow();
                if (!"draft".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được kích hoạt hợp đồng đang ở trạng thái bản nháp (draft).");
                }
                BigDecimal depositNet = c.getDepositTransactions().stream()
                        .filter(d -> "completed".equals(d.getStatus()))
                        .map(d -> "collected".equals(d.getTransactionType()) ? d.getAmount() : d.getAmount().negate())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                if (depositNet.compareTo(c.getDepositAmount()) < 0) {
                    throw new IllegalStateException("Chưa đủ tiền cọc đã được kế toán xác nhận để kích hoạt hợp đồng.");
                }
                if (c.getSignedAt() == null) throw new IllegalStateException("Sinh viên chưa ký hợp đồng điện tử.");
                LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                if (!today.isBefore(c.getEndDate())) throw new IllegalStateException("Hợp đồng đã hết thời hạn; không thể kích hoạt.");
                c.setStatus("active");
                c.setTerms("Sinh viên đã ký điện tử; Ban quản lý xác nhận hiệu lực lúc "
                        + LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + ".");
                contractRepo.save(c);
                notifyUser(c.getStudent().getUserId(), "Hợp đồng nội trú đã có hiệu lực",
                        "Hợp đồng " + c.getContractCode() + " đã được Ban Quản lý xác nhận.", "operation", "contract", id);
            }
            case "cancel-contract" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Contract c = contractRepo.findById(id).orElseThrow();
                if (!"draft".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được hủy hợp đồng nháp (draft). Hợp đồng đang hiệu lực cần thực hiện Trả phòng.");
                }
                List<Invoice> invoices = invoiceRepo.findByContractIdOrderByIssuedAtDesc(id);
                BigDecimal netCollections = jdbcTemplate.queryForObject("""
                        SELECT COALESCE(SUM(p.amount - COALESCE(r.refunded, 0)), 0)
                        FROM payments p JOIN invoices i ON i.id=p.invoice_id
                        LEFT JOIN (SELECT payment_id, SUM(amount) AS refunded FROM payment_refunds WHERE status='completed' GROUP BY payment_id) r
                          ON r.payment_id=p.id
                        WHERE i.contract_id=? AND p.status='completed'
                        """, BigDecimal.class, id);
                if (netCollections != null && netCollections.signum() > 0) {
                    throw new IllegalStateException("Hợp đồng còn khoản thu chưa hoàn. Hãy hoàn/đối soát các khoản thanh toán trước khi hủy.");
                }
                for (Invoice invoice : invoices) {
                    for (Payment payment : paymentRepo.findByInvoiceId(invoice.getId())) {
                        if ("pending".equals(payment.getStatus())) {
                            payment.setStatus("failed");
                            payment.setNote("Giao dịch chờ đã được hủy cùng hợp đồng nháp.");
                            paymentRepo.save(payment);
                        }
                    }
                    if (Set.of("issued", "partially_paid", "overdue").contains(invoice.getStatus())) invoice.setStatus("void");
                    invoiceRepo.save(invoice);
                }
                c.getDepositTransactions().stream().filter(d -> "pending".equals(d.getStatus())).forEach(d -> {
                    d.setStatus("cancelled");
                    d.setReason("Yêu cầu cọc chờ đã được hủy cùng hợp đồng nháp.");
                    depositRepo.save(d);
                });
                c.setStatus("cancelled");
                contractRepo.save(c);
                Bed b = c.getBed();
                boolean bedStillAssigned = contractRepo.findAll().stream()
                        .anyMatch(other -> !other.getId().equals(c.getId()) && b.getId().equals(other.getBedId())
                                && Set.of("active", "draft").contains(other.getStatus()));
                if (!bedStillAssigned && Set.of("reserved", "occupied").contains(b.getStatus())) {
                    b.setStatus("available");
                    bedRepo.save(b);
                    if (b.getRoom() != null && "full".equals(b.getRoom().getStatus())) {
                        b.getRoom().setStatus("available");
                        roomRepo.save(b.getRoom());
                    }
                }
                notifyUser(c.getStudent().getUserId(), "Hợp đồng dự thảo đã bị hủy",
                        "Hợp đồng " + c.getContractCode() + " đã bị hủy. Khoản cọc đã đối soát, nếu có, cần được quyết toán riêng.",
                        "operation", "contract", id);
            }
            case "checkin", "student-checkin" -> {
                if ("checkin".equals(operation) && isStudent) throw new AccessDeniedException("Sinh viên cần dùng xác nhận nhận phòng của mình.");
                if ("student-checkin".equals(operation) && !isStudent) throw new AccessDeniedException("Thao tác này chỉ dành cho sinh viên.");
                Contract c = contractRepo.findById(id).orElseThrow();
                if (isStudent && !c.getStudent().getUserId().equals(user.getUserId())) {
                    throw new AccessDeniedException("Không có quyền.");
                }
                if (!"active".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được nhận phòng khi hợp đồng đã được kích hoạt (active).");
                }
                LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                if (today.isBefore(c.getStartDate())) throw new IllegalStateException("Chưa đến ngày bắt đầu hợp đồng để nhận phòng.");
                if (!today.isBefore(c.getEndDate())) throw new IllegalStateException("Hợp đồng đã hết thời hạn nhận phòng.");
                OccupancyRecord occupancy = occupancyRepo.findByContractId(id).orElse(null);
                if (occupancy != null && occupancy.getCheckedInAt() != null)
                    throw new IllegalStateException("Hợp đồng này đã có biên bản nhận phòng.");
                if (c.getBed() == null || c.getBed().getRoom() == null)
                    throw new IllegalStateException("Không tìm thấy phòng của hợp đồng.");
                List<RoomAsset> roomAssets = assetRepo.findByRoomIdOrderByIdAsc(c.getBed().getRoomId());
                List<AssetChecklistInput> checklist = parseAssetChecklist(form.get("assetChecklist"), roomAssets, "nhận phòng");
                String checkinNote = form.getOrDefault("checkinNote", "").trim();
                if (checkinNote.length() > 500) throw new IllegalStateException("Ghi chú nhận phòng không được vượt quá 500 ký tự.");
                AssetEvidence evidence = buildCheckinEvidence(roomAssets, checklist, checkinNote);
                if (occupancy == null) {
                    occupancy = new OccupancyRecord();
                    occupancy.setContractId(id);
                }
                occupancy.setCheckedInAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                occupancy.setCheckedInByUserId(user.getUserId());
                occupancy.setCheckinCondition(evidence.summary());
                occupancy.setCheckinNote(evidence.note());
                occupancy.setExpectedCheckoutDate(c.getEndDate());
                occupancyRepo.save(occupancy);
                if (isStudent) {
                    notifySystemAdmins("Sinh viên đã nhận phòng",
                            user.getFullName() + " đã xác nhận nhận phòng theo hợp đồng " + c.getContractCode() + ".", "contract", id);
                } else {
                    notifyUser(c.getStudent().getUserId(), "Đã ghi nhận nhận phòng",
                            "Hợp đồng " + c.getContractCode() + " đã được Ban Quản lý ghi nhận nhận phòng.", "operation", "contract", id);
                }
            }
            case "checkout" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Contract c = contractRepo.findById(id).orElseThrow();
                if (!"active".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được trả phòng đối với hợp đồng đang hiệu lực (active).");
                }
                OccupancyRecord occupancy = occupancyRepo.findByContractId(id)
                        .orElseThrow(() -> new IllegalStateException("Chỉ trả phòng cho hợp đồng đã nhận phòng và chưa trả phòng."));
                if (occupancy.getCheckedInAt() == null || occupancy.getCheckedOutAt() != null)
                    throw new IllegalStateException("Chỉ trả phòng cho hợp đồng đã nhận phòng và chưa trả phòng.");
                List<Invoice> contractInvoices = invoiceRepo.findByContractIdOrderByIssuedAtDesc(id);
                Map<Long, BigDecimal[]> balances = invoiceBalancesMap();
                BigDecimal outstanding = contractInvoices.stream()
                        .map(inv -> balances.getOrDefault(inv.getId(), new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO})[2])
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                if (outstanding.signum() > 0)
                    throw new IllegalStateException("Hợp đồng còn công nợ " + KtxUtil.formatMoney(outstanding) + " ₫. Hãy đối soát đủ hóa đơn trước khi trả phòng.");
                boolean pendingPayment = contractInvoices.stream().flatMap(inv -> paymentRepo.findByInvoiceId(inv.getId()).stream())
                        .anyMatch(payment -> "pending".equals(payment.getStatus()));
                if (pendingPayment || c.getDepositTransactions().stream().anyMatch(d -> "pending".equals(d.getStatus())))
                    throw new IllegalStateException("Còn giao dịch thu tiền đang chờ đối soát. Hãy xử lý giao dịch trước khi trả phòng.");
                BigDecimal depositBalance = c.getDepositTransactions().stream().filter(d -> "completed".equals(d.getStatus()))
                        .map(d -> "collected".equals(d.getTransactionType()) ? d.getAmount() : d.getAmount().negate())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                if (depositBalance.signum() < 0) throw new IllegalStateException("Sổ cọc đang có số dư âm. Hãy đối soát sổ cọc trước khi trả phòng.");
                BigDecimal deductionAmount;
                try {
                    String rawDeduction = form.getOrDefault("deductionAmount", "0").trim();
                    deductionAmount = rawDeduction.isBlank() ? BigDecimal.ZERO : new BigDecimal(rawDeduction);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Khoản khấu trừ không hợp lệ.");
                }
                String deductionReason = form.getOrDefault("deductionReason", "").trim();
                if (deductionAmount.signum() < 0 || deductionAmount.compareTo(depositBalance) > 0)
                    throw new IllegalStateException("Khoản khấu trừ phải nằm trong khoảng từ 0 đến số dư cọc đã đối soát.");
                if (deductionAmount.signum() > 0 && (deductionReason.isEmpty() || deductionReason.length() > 500))
                    throw new IllegalStateException("Cần ghi lý do khấu trừ từ 1 đến 500 ký tự.");
                if (c.getBed() == null || c.getBed().getRoom() == null)
                    throw new IllegalStateException("Không tìm thấy phòng của hợp đồng.");
                List<RoomAsset> roomAssets = assetRepo.findByRoomIdOrderByIdAsc(c.getBed().getRoomId());
                List<AssetChecklistInput> checklist = parseAssetChecklist(form.get("assetChecklist"), roomAssets, "trả phòng");
                AssetEvidence evidence = buildCheckoutEvidence(roomAssets, checklist, deductionAmount, deductionReason);
                occupancy.setCheckedOutAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                occupancy.setCheckedOutByUserId(user.getUserId());
                occupancy.setCheckoutCondition(evidence.summary());
                occupancy.setCheckoutNote(evidence.note());
                LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                c.setStatus(today.isBefore(c.getEndDate()) ? "terminated" : "expired");
                occupancyRepo.save(occupancy);
                contractRepo.save(c);
                List<DepositTransaction> settlements = new ArrayList<>();
                if (deductionAmount.signum() > 0) {
                    DepositTransaction deduction = new DepositTransaction();
                    deduction.setContractId(id);
                    deduction.setTransactionCode("KH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
                    deduction.setTransactionType("deducted");
                    deduction.setAmount(deductionAmount);
                    deduction.setMethod("other");
                    deduction.setStatus("pending");
                    deduction.setReason("Khấu trừ khi trả phòng: " + deductionReason);
                    settlements.add(deduction);
                }
                BigDecimal refundAmount = depositBalance.subtract(deductionAmount);
                if (refundAmount.signum() > 0) {
                    DepositTransaction refund = new DepositTransaction();
                    refund.setContractId(id);
                    refund.setTransactionCode("HT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
                    refund.setTransactionType("refunded");
                    refund.setAmount(refundAmount);
                    refund.setMethod("bank_transfer");
                    refund.setStatus("pending");
                    refund.setReason("Yêu cầu hoàn phần cọc còn lại sau khi trả phòng; chờ đối soát giao dịch thực hoàn.");
                    settlements.add(refund);
                }
                settlements.forEach(depositRepo::save);
                Bed b = c.getBed();
                boolean bedStillAssigned = contractRepo.findAll().stream()
                        .anyMatch(other -> !other.getId().equals(id) && b.getId().equals(other.getBedId())
                                && Set.of("active", "draft").contains(other.getStatus()));
                if (!bedStillAssigned && "occupied".equals(b.getStatus())) {
                    b.setStatus("available");
                    bedRepo.save(b);
                    if (b.getRoom() != null && "full".equals(b.getRoom().getStatus())) {
                        b.getRoom().setStatus("available");
                        roomRepo.save(b.getRoom());
                    }
                }
                String settlementText = refundAmount.signum() > 0
                        ? " Đã lập yêu cầu hoàn cọc " + KtxUtil.formatMoney(refundAmount) + " ₫ chờ đối soát."
                        : deductionAmount.signum() > 0
                        ? " Đã lập yêu cầu khấu trừ " + KtxUtil.formatMoney(deductionAmount) + " ₫ chờ đối soát."
                        : " Không có số dư cọc cần quyết toán.";
                notifyUser(c.getStudent().getUserId(), "Đã ghi nhận trả phòng",
                        "Hợp đồng " + c.getContractCode() + " đã được kết thúc." + settlementText,
                        "operation", "contract", id);
            }
            case "repair-accept", "repair-progress", "repair-complete", "repair-reject" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                RepairRequest rp = repairRepo.findById(id).orElseThrow();
                String cur = rp.getStatus();
                if ("repair-accept".equals(operation) && !"submitted".equals(cur)) {
                    throw new IllegalStateException("Chỉ được tiếp nhận hoặc từ chối phiếu sửa chữa đang ở trạng thái mới gửi (submitted).");
                }
                if ("repair-reject".equals(operation) && !Set.of("submitted", "accepted").contains(cur))
                    throw new IllegalStateException("Yêu cầu sửa chữa đã thay đổi trạng thái; hãy tải lại danh sách trước khi xử lý.");
                if ("repair-progress".equals(operation) && !"accepted".equals(cur)) {
                    throw new IllegalStateException("Chỉ được chuyển sang đang sửa sau khi đã tiếp nhận (accepted).");
                }
                if ("repair-complete".equals(operation) && !"in_progress".equals(cur)) {
                    throw new IllegalStateException("Chỉ được hoàn tất phiếu sửa chữa đang xử lý (in_progress).");
                }
                String next = switch (operation) {
                    case "repair-accept" -> "accepted";
                    case "repair-progress" -> "in_progress";
                    case "repair-complete" -> "completed";
                    default -> "rejected";
                };
                RepairRequestUpdate upd = new RepairRequestUpdate();
                upd.setRepairRequestId(id);
                upd.setUpdatedByUserId(user.getUserId());
                upd.setOldStatus(rp.getStatus());
                upd.setNewStatus(next);
                String comment = form.getOrDefault("comment", "Cập nhật từ màn hình quản lý.").trim();
                upd.setComment(comment.isBlank() ? "Cập nhật từ màn hình quản lý." : comment);
                repairUpdateRepo.save(upd);
                rp.setStatus(next);
                if ("completed".equals(next)) {
                    rp.setCompletedAt(LocalDateTime.now());
                    rp.setResolutionNote(upd.getComment());
                } else if ("rejected".equals(next)) {
                    rp.setResolutionNote(upd.getComment());
                }
                repairRepo.save(rp);
                if (rp.getStudent() != null) notifyUser(rp.getStudent().getUserId(), "Yêu cầu sửa chữa được cập nhật",
                        rp.getRequestCode() + " · " + rp.getTitle() + " hiện ở trạng thái " + KtxUtil.statusText(next) + ".",
                        "operation", "repair_request", id);
            }
            case "acknowledge" -> {
                Student s = ensureStudent(user);
                if (!ackRepo.existsByRuleIdAndStudentId(id, s.getId())) {
                    RuleAcknowledgement ack = new RuleAcknowledgement();
                    ack.setRuleId(id);
                    ack.setStudentId(s.getId());
                    ackRepo.save(ack);
                }
            }
            case "subscribe" -> {
                Student s = ensureStudent(user);
                Contract c = activeStudentContract(s.getId());
                ServiceEntity svc = serviceRepo.findById(id).orElseThrow();
                if (!subscriptionRepo.existsByContractIdAndServiceIdAndStatus(c.getId(), id, "active")) {
                    ServiceSubscription sub = new ServiceSubscription();
                    sub.setContractId(c.getId());
                    sub.setServiceId(id);
                    sub.setStartDate(LocalDate.now());
                    sub.setQuantity(BigDecimal.ONE);
                    sub.setAgreedUnitPrice(svc.getUnitPrice());
                    sub.setStatus("active");
                    subscriptionRepo.save(sub);
                }
            }
            case "unsubscribe" -> {
                ServiceSubscription sub = subscriptionRepo.findById(id).orElseThrow();
                sub.setStatus("ended");
                sub.setEndDate(LocalDate.now());
                subscriptionRepo.save(sub);
            }
            case "payment-request" -> {
                Invoice inv = invoiceRepo.findById(id).orElseThrow();
                if (isStudent && !inv.getContract().getStudent().getUserId().equals(user.getUserId())) {
                    throw new AccessDeniedException("Không có quyền.");
                }
                if (!Set.of("issued", "partially_paid", "overdue").contains(inv.getStatus()))
                    throw new IllegalStateException("Chỉ hóa đơn đã phát hành và còn hiệu lực mới nhận yêu cầu thanh toán.");
                if (paymentRepo.findByInvoiceId(id).stream().anyMatch(x -> "pending".equals(x.getStatus())))
                    return "Hóa đơn đã có yêu cầu thanh toán đang chờ đối soát.";
                BigDecimal bal = invoiceBalancesMap().getOrDefault(id, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO})[2];
                if (bal.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalStateException("Hóa đơn đã được thanh toán đủ.");
                String transactionReference = form.getOrDefault("transactionReference", "").trim();
                if (transactionReference.length() > 120) throw new IllegalArgumentException("Mã giao dịch ngân hàng tối đa 120 ký tự.");
                if (!transactionReference.isBlank() && jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM payments WHERE transaction_reference=?", Long.class, transactionReference) > 0)
                    throw new IllegalStateException("Mã giao dịch này đã được ghi nhận. Hãy kiểm tra lại mã trước khi gửi.");
                Payment p = new Payment();
                p.setPaymentCode("TT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
                p.setInvoiceId(id);
                p.setAmount(bal);
                p.setMethod("bank_transfer");
                p.setStatus("pending");
                p.setTransactionReference(transactionReference.isBlank() ? null : transactionReference);
                p.setNote("Sinh viên báo đã chuyển khoản; chờ kế toán xác nhận giao dịch thực nhận.");
                p = paymentRepo.save(p);
                p.setPaymentCode(compactCode("TT", p.getId()));
                paymentRepo.save(p);
                return "Đã tạo giao dịch " + p.getPaymentCode() + ". Yêu cầu đang chờ kế toán đối soát.";
            }
            case "payment-confirm" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Invoice inv = invoiceRepo.findById(id).orElseThrow(() -> new IllegalStateException("Hóa đơn không tồn tại."));
                if (!Set.of("issued", "partially_paid", "overdue").contains(inv.getStatus()))
                    throw new IllegalStateException("Hóa đơn không còn ở trạng thái có thể đối soát thanh toán.");
                Payment p = paymentRepo.findByInvoiceId(id).stream()
                        .filter(x -> "pending".equals(x.getStatus())).findFirst()
                        .orElseThrow(() -> new IllegalStateException("Không còn yêu cầu thanh toán nào đang chờ đối soát."));
                BigDecimal balance = invoiceBalancesMap().getOrDefault(id, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO})[2];
                if (p.getAmount().compareTo(balance) > 0)
                    throw new IllegalStateException("Số tiền chờ đối soát vượt quá số dư hiện tại. Hãy kiểm tra khoản thu trước khi xác nhận.");
                p.setStatus("completed");
                p.setReceivedByUserId(user.getUserId());
                p.setPaidAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                paymentRepo.save(p);
                inv.setStatus(balance.subtract(p.getAmount()).signum() <= 0 ? "paid" : "partially_paid");
                invoiceRepo.save(inv);
                notifyUser(inv.getContract().getStudent().getUserId(), "Khoản thanh toán đã được đối soát",
                        inv.getInvoiceCode() + " · " + KtxUtil.formatMoney(p.getAmount()) + " ₫ đã được ghi nhận.",
                        "billing", "invoice", id);
            }
            case "deposit-confirm" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                DepositTransaction d = depositRepo.findById(id).orElseThrow();
                Contract c = contractRepo.findById(d.getContractId()).orElseThrow();
                if (!"pending".equals(d.getStatus())) throw new IllegalStateException("Giao dịch cọc không còn ở trạng thái chờ đối soát.");
                List<DepositTransaction> contractDeposits = depositRepo.findByContractId(d.getContractId());
                BigDecimal completedNet = contractDeposits.stream().filter(x -> "completed".equals(x.getStatus()))
                        .map(x -> "collected".equals(x.getTransactionType()) ? x.getAmount() : x.getAmount().negate())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                if ("collected".equals(d.getTransactionType())) {
                    if (!Set.of("draft", "active").contains(c.getStatus()))
                        throw new IllegalStateException("Không thể xác nhận thu cọc cho hợp đồng đã kết thúc.");
                    BigDecimal otherPending = contractDeposits.stream().filter(x -> !x.getId().equals(id)
                                    && "pending".equals(x.getStatus()) && "collected".equals(x.getTransactionType()))
                            .map(DepositTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                    if (completedNet.add(otherPending).add(d.getAmount()).compareTo(c.getDepositAmount()) > 0)
                        throw new IllegalStateException("Xác nhận khoản này sẽ làm tổng tiền cọc vượt mức quy định của hợp đồng.");
                } else if (Set.of("refunded", "deducted").contains(d.getTransactionType())) {
                    if (!Set.of("expired", "terminated", "cancelled").contains(c.getStatus()))
                        throw new IllegalStateException("Chỉ quyết toán cọc sau khi hợp đồng đã kết thúc.");
                    BigDecimal otherSettlements = contractDeposits.stream().filter(x -> !x.getId().equals(id)
                                    && "pending".equals(x.getStatus()) && Set.of("refunded", "deducted").contains(x.getTransactionType()))
                            .map(DepositTransaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
                    if (d.getAmount().add(otherSettlements).compareTo(completedNet) > 0)
                        throw new IllegalStateException("Khoản hoàn/khấu trừ đang vượt số dư cọc đã đối soát.");
                    if (contractDeposits.stream().anyMatch(x -> "pending".equals(x.getStatus()) && "collected".equals(x.getTransactionType())))
                        throw new IllegalStateException("Còn khoản thu cọc đang chờ; hãy đối soát khoản thu trước.");
                } else throw new IllegalStateException("Loại giao dịch cọc không hợp lệ.");
                d.setStatus("completed");
                d.setHandledByUserId(user.getUserId());
                d.setTransactionDate(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                depositRepo.save(d);
                String title = switch (d.getTransactionType()) {
                    case "collected" -> "Tiền đặt cọc đã được đối chiếu";
                    case "refunded" -> "Tiền đặt cọc đã được hoàn trả";
                    default -> "Khoản khấu trừ tiền đặt cọc đã được đối soát";
                };
                notifyUser(c.getStudent().getUserId(), title,
                        d.getTransactionCode() + " · " + KtxUtil.formatMoney(d.getAmount()) + " ₫.",
                        "billing", "contract", d.getContractId());
            }
            case "refund-confirm", "refund-reject" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Map<String, Object> refund = jdbcTemplate.queryForMap(
                        "SELECT payment_id, refund_code, amount, reason, status FROM payment_refunds WHERE id=? FOR UPDATE", id);
                if (!"pending".equals(refund.get("status"))) throw new IllegalStateException("Yêu cầu hoàn tiền không còn ở trạng thái chờ xử lý.");
                long paymentId = ((Number) refund.get("payment_id")).longValue();
                jdbcTemplate.queryForMap("SELECT id FROM payments WHERE id=? FOR UPDATE", paymentId);
                Payment originalPayment = paymentRepo.findById(paymentId)
                        .filter(p -> "completed".equals(p.getStatus()))
                        .orElseThrow(() -> new IllegalStateException("Khoản thu gốc không còn ở trạng thái đã đối soát."));
                Invoice originalInvoice = invoiceRepo.findById(originalPayment.getInvoiceId()).orElseThrow();
                Contract originalContract = contractRepo.findById(originalInvoice.getContractId()).orElseThrow();
                BigDecimal refundAmount = (BigDecimal) refund.get("amount");
                LocalDateTime processedAt = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                boolean confirmed = "refund-confirm".equals(operation);
                if (!confirmed) {
                    jdbcTemplate.update("UPDATE payment_refunds SET status='rejected', processed_by_user_id=?, processed_at=? WHERE id=?",
                            user.getUserId(), processedAt, id);
                    notifyUser(originalContract.getStudent().getUserId(), "Yêu cầu hoàn tiền chưa được chấp thuận",
                            Objects.toString(refund.get("refund_code"), "") + " · " + Objects.toString(refund.get("reason"), "") + ".",
                            "billing", "payment_refund", id);
                    return "Đã từ chối yêu cầu hoàn tiền.";
                }
                BigDecimal reservedAmount = jdbcTemplate.queryForObject(
                        "SELECT COALESCE(SUM(amount),0) FROM payment_refunds WHERE payment_id=? AND status IN ('pending','completed')",
                        BigDecimal.class, paymentId);
                if (reservedAmount.compareTo(originalPayment.getAmount()) > 0)
                    throw new IllegalStateException("Tổng yêu cầu hoàn đang vượt số tiền thực thu; cần đối chiếu thủ công.");
                BigDecimal completedRefundsBefore = jdbcTemplate.queryForObject(
                        "SELECT COALESCE(SUM(amount),0) FROM payment_refunds WHERE payment_id=? AND status='completed'",
                        BigDecimal.class, paymentId);
                jdbcTemplate.update("UPDATE payment_refunds SET status='completed', processed_by_user_id=?, processed_at=? WHERE id=?",
                        user.getUserId(), processedAt, id);
                if (completedRefundsBefore.add(refundAmount).compareTo(originalPayment.getAmount()) >= 0)
                    originalPayment.setStatus("refunded");
                BigDecimal[] balanceAfter = invoiceBalancesMap().getOrDefault(originalInvoice.getId(),
                        new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
                BigDecimal paidAfter = balanceAfter[0].subtract(balanceAfter[2]);
                LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                originalInvoice.setStatus(balanceAfter[2].signum() <= 0 ? "paid"
                        : originalInvoice.getDueDate().isBefore(today) ? "overdue"
                        : paidAfter.signum() > 0 ? "partially_paid" : "issued");
                paymentRepo.save(originalPayment);
                invoiceRepo.save(originalInvoice);
                notifyUser(originalContract.getStudent().getUserId(), "Khoản hoàn tiền đã được xác nhận",
                        Objects.toString(refund.get("refund_code"), "") + " · " + KtxUtil.formatMoney(refundAmount) + " ₫ đã được ghi nhận.",
                        "billing", "payment_refund", id);
                return "Đã xác nhận hoàn tiền và cập nhật số dư hóa đơn.";
            }
            case "user-toggle" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                User u = userRepo.findById(id).orElseThrow();
                if (u.getId().equals(user.getUserId())) throw new IllegalStateException("Không thể khóa tài khoản đang đăng nhập.");
                boolean targetSystemAdmin = u.getUserRoles().stream().anyMatch(ur -> "system_admin".equals(ur.getRole().getCode()));
                if (!u.isActive() && targetSystemAdmin && !hasRole(user, "system_admin"))
                    throw new IllegalStateException("Chỉ Quản trị hệ thống mới được mở khóa tài khoản Quản trị hệ thống.");
                if (u.isActive() && targetSystemAdmin) {
                    if (!hasRole(user, "system_admin")) throw new IllegalStateException("Chỉ Quản trị hệ thống mới được khóa tài khoản Quản trị hệ thống.");
                    long activeAdmins = userRepo.findAll().stream().filter(User::isActive)
                            .filter(account -> account.getUserRoles().stream().anyMatch(ur -> "system_admin".equals(ur.getRole().getCode()))).count();
                    if (activeAdmins <= 1) throw new IllegalStateException("Không thể khóa Quản trị hệ thống cuối cùng đang hoạt động.");
                }
                Student targetStudent = studentRepo.findByUserId(id).orElse(null);
                if (u.isActive() && targetStudent != null
                        && (contractRepo.existsByStudentIdAndStatus(targetStudent.getId(), "active")
                        || contractRepo.existsByStudentIdAndStatus(targetStudent.getId(), "draft")))
                    throw new IllegalStateException("Sinh viên còn hợp đồng đang hiệu lực hoặc chờ hoàn tất; hãy kết thúc hợp đồng trước khi khóa tài khoản.");
                u.setActive(!u.isActive());
                u.setUpdatedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                userRepo.save(u);
                if (!u.isActive()) jdbcTemplate.update("UPDATE user_sessions SET revoked_at=? WHERE user_id=? AND revoked_at IS NULL",
                        LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")), u.getId());
            }
            case "user-reset-pwd" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                User u = userRepo.findById(id).orElseThrow();
                String newPassword = form.getOrDefault("newPassword", "").trim();
                if (!isStrongPassword(newPassword)) throw new IllegalArgumentException("Mật khẩu mới cần ít nhất 12 ký tự, gồm chữ hoa, chữ thường, số và ký tự đặc biệt; mật khẩu phổ biến không được dùng.");
                u.setPasswordHash(passwordEncoder.encode(newPassword));
                u.setUpdatedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                userRepo.save(u);
                jdbcTemplate.update("UPDATE user_sessions SET revoked_at=? WHERE user_id=? AND revoked_at IS NULL",
                        LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")), u.getId());
                return "Đã đổi mật khẩu và thu hồi các phiên đăng nhập cũ.";
            }
            case "user-edit-role" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                if (id.equals(user.getUserId())) throw new IllegalStateException("Không thể tự thay đổi vai trò của tài khoản đang đăng nhập.");
                User target = userRepo.findById(id).orElseThrow(() -> new IllegalStateException("Tài khoản không tồn tại."));
                Role role;
                try { role = roleRepo.findById(Long.parseLong(form.getOrDefault("roleId", "").trim())).orElseThrow(); }
                catch (RuntimeException ex) { throw new IllegalArgumentException("Vai trò được chọn không tồn tại."); }
                boolean studentTarget = studentRepo.findByUserId(id).isPresent();
                if (studentTarget != "student".equals(role.getCode()))
                    throw new IllegalStateException("Không thể chuyển tài khoản giữa vai trò sinh viên và nhân viên; hãy tạo đúng loại tài khoản.");
                boolean targetWasSystemAdmin = target.getUserRoles().stream().anyMatch(ur -> "system_admin".equals(ur.getRole().getCode()));
                if (!hasRole(user, "system_admin") && ("system_admin".equals(role.getCode()) || targetWasSystemAdmin))
                    throw new IllegalStateException("Chỉ Quản trị hệ thống mới được cấp hoặc thay đổi vai trò Quản trị hệ thống.");
                if (target.isActive() && !"system_admin".equals(role.getCode()) && targetWasSystemAdmin) {
                    long activeAdmins = userRepo.findAll().stream().filter(User::isActive)
                            .filter(account -> account.getUserRoles().stream().anyMatch(ur -> "system_admin".equals(ur.getRole().getCode()))).count();
                    if (activeAdmins <= 1) throw new IllegalStateException("Không thể hạ quyền Quản trị hệ thống cuối cùng đang hoạt động.");
                }
                userRoleRepo.deleteByUserId(id);
                UserRole assignment = new UserRole(); assignment.setUserId(id); assignment.setRoleId(role.getId());
                assignment.setAssignedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"))); userRoleRepo.save(assignment);
            }
            case "asset-check" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                RoomAsset a = assetRepo.findById(id).orElseThrow();
                int quantity;
                try { quantity = Integer.parseInt(form.getOrDefault("quantity", "").trim()); }
                catch (RuntimeException ex) { throw new IllegalArgumentException("Số lượng kiểm kê không hợp lệ."); }
                String condition = form.getOrDefault("condition", "").trim();
                if (quantity < 1 || !Set.of("new", "good", "worn", "damaged", "disposed").contains(condition))
                    throw new IllegalArgumentException("Số lượng phải từ 1 trở lên và tình trạng kiểm kê phải hợp lệ.");
                a.setLastCheckedAt(LocalDateTime.now());
                a.setQuantity(quantity);
                a.setConditionStatus(condition);
                String note = form.getOrDefault("note", "").trim();
                if (!note.isBlank()) a.setNote(note);
                assetRepo.save(a);
            }
            case "meter-toggle" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                UtilityMeter m = meterRepo.findById(id).orElseThrow();
                m.setActive(!m.isActive());
                meterRepo.save(m);
            }
            case "meter-edit" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                UtilityMeter meter = meterRepo.findById(id).orElseThrow();
                String meterCode = form.getOrDefault("meterCode", "").trim();
                long roomId;
                long serviceId;
                LocalDate installedAt;
                try {
                    roomId = Long.parseLong(form.getOrDefault("roomId", "").trim());
                    serviceId = Long.parseLong(form.getOrDefault("serviceId", "").trim());
                    installedAt = form.getOrDefault("installedAt", "").isBlank() ? null : LocalDate.parse(form.get("installedAt"));
                } catch (RuntimeException ex) {
                    throw new IllegalArgumentException("Thông tin đồng hồ chưa đúng định dạng.");
                }
                boolean hasReadings = readingRepo.existsByMeterId(id);
                if (meterCode.length() < 1 || meterCode.length() > 50
                        || installedAt != null && installedAt.isAfter(LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))))
                    throw new IllegalArgumentException("Mã đồng hồ cần 1–50 ký tự và ngày lắp không được ở tương lai.");
                if (meterRepo.existsByMeterCodeAndIdNot(meterCode, id)) throw new IllegalStateException("Mã đồng hồ đã được sử dụng.");
                Room targetRoom = roomRepo.findById(roomId).filter(r -> r.getBuilding() != null
                        && ((r.getBuilding().isActive() && !"inactive".equals(r.getStatus()))
                        || hasReadings && Objects.equals(meter.getRoomId(), r.getId())))
                        .orElseThrow(() -> new IllegalStateException("Phòng được chọn không còn hoạt động."));
                ServiceEntity targetService = serviceRepo.findById(serviceId).filter(s -> s.isMetered()
                        && (s.isActive() || hasReadings && Objects.equals(meter.getServiceId(), s.getId())))
                        .orElseThrow(() -> new IllegalStateException("Dịch vụ phải đang hoạt động và được tính theo đồng hồ."));
                if (hasReadings && (!Objects.equals(meter.getRoomId(), roomId) || !Objects.equals(meter.getServiceId(), serviceId)))
                    throw new IllegalStateException("Đồng hồ đã có lịch sử chỉ số; chỉ được đổi mã hoặc ngày lắp để bảo toàn lịch sử phòng và dịch vụ.");
                String note = form.getOrDefault("note", "").trim();
                if (note.length() > 500) throw new IllegalArgumentException("Ghi chú đồng hồ tối đa 500 ký tự.");
                meter.setMeterCode(meterCode);
                meter.setInstalledAt(installedAt);
                meter.setNote(note.isBlank() ? null : note);
                if (!hasReadings) {
                    meter.setRoomId(targetRoom.getId());
                    meter.setServiceId(targetService.getId());
                }
                meterRepo.save(meter);
            }
            case "violation-review" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                StudentViolation v = violationRepo.findById(id).orElseThrow();
                if (!"recorded".equals(v.getStatus())) {
                    throw new IllegalStateException("Chỉ được chuyển thẩm tra biên bản mới lập (recorded).");
                }
                v.setStatus("under_review");
                violationRepo.save(v);
            }
            case "violation-appeal" -> {
                StudentViolation violation = violationRepo.findById(id).orElseThrow();
                if (!isStudent || !violation.getStudent().getUserId().equals(user.getUserId())) {
                    throw new AccessDeniedException("Chỉ sinh viên liên quan mới được gửi khiếu nại.");
                }
                String appeal = form.getOrDefault("comment", form.getOrDefault("appealNote", "")).trim();
                if (appeal.isBlank() || appeal.length() > 500) throw new IllegalArgumentException("Nội dung khiếu nại cần 1–500 ký tự.");
                if (!Set.of("recorded", "under_review", "resolved").contains(violation.getStatus())) throw new IllegalStateException("Biên bản này không còn nhận khiếu nại.");
                violation.setAppealNote(appeal);
                violation.setStatus("appealed");
                violation.setResolvedAt(null);
                violationRepo.save(violation);
                notifySystemAdmins("Sinh viên gửi khiếu nại vi phạm", "Biên bản " + violation.getViolationCode() + " đã được sinh viên gửi khiếu nại.", "student_violation", id);
                return "Đã gửi khiếu nại; Ban quản lý sẽ xem xét biên bản.";
            }
            case "violation-resolve" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                StudentViolation v = violationRepo.findById(id).orElseThrow();
                if (!Set.of("recorded", "under_review", "appealed").contains(v.getStatus())) {
                    throw new IllegalStateException("Biên bản này đã được đóng hoặc hủy trước đó.");
                }
                String resolution = form.getOrDefault("comment", "").trim();
                if (resolution.isBlank() || resolution.length() > 500)
                    throw new IllegalArgumentException("Cần ghi kết luận xử lý (tối đa 500 ký tự).");
                v.setStatus("resolved");
                v.setResolvedAt(LocalDateTime.now());
                v.setResolutionNote(resolution);
                violationRepo.save(v);
                notifyUser(v.getStudent().getUserId(), "Biên bản đã được xử lý",
                        "Biên bản " + v.getViolationCode() + " · " + v.getTitle() + ": " + resolution,
                        "operation", "student_violation", id);
            }
            case "violation-invoice" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                StudentViolation v = violationRepo.findById(id).orElseThrow();
                if (!"resolved".equals(v.getStatus()) || v.getFineAmount().compareTo(BigDecimal.ZERO) <= 0)
                    throw new IllegalStateException("Chỉ lập khoản thu cho biên bản đã xử lý và có mức phạt lớn hơn 0.");
                if (violationInvoiceRepo.findById(id).isPresent()) {
                    throw new IllegalStateException("Khoản phạt đã được đưa vào hóa đơn.");
                }
                Contract targetContract = v.getContractId() != null
                        ? contractRepo.findById(v.getContractId()).orElse(null)
                        : contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(v.getStudentId(), "active").stream().findFirst().orElse(null);
                if (targetContract == null) {
                    throw new IllegalStateException("Sinh viên chưa có hợp đồng để gắn khoản phạt vào sổ phí.");
                }
                LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                LocalDate ps = today.withDayOfMonth(1);
                LocalDate pe = ps.plusMonths(1);
                Invoice inv = invoiceRepo.findByContractIdOrderByIssuedAtDesc(targetContract.getId()).stream()
                        .filter(i -> ps.equals(i.getPeriodStart()) && pe.equals(i.getPeriodEnd())
                                && Set.of("issued", "partially_paid", "overdue").contains(i.getStatus()))
                        .findFirst()
                        .orElse(null);
                if (inv == null) {
                    LocalDate adjustmentStart = today;
                    LocalDate adjustmentEnd = adjustmentStart.plusDays(1);
                    List<Invoice> existingInvoices = invoiceRepo.findByContractIdOrderByIssuedAtDesc(targetContract.getId());
                    for (int attempt = 0; attempt < 366 && invoicePeriodExists(existingInvoices, adjustmentStart, adjustmentEnd); attempt++) {
                        adjustmentStart = adjustmentStart.minusDays(1);
                        adjustmentEnd = adjustmentStart.plusDays(1);
                    }
                    if (invoicePeriodExists(existingInvoices, adjustmentStart, adjustmentEnd))
                        throw new IllegalStateException("Không tìm được kỳ hóa đơn điều chỉnh còn trống.");
                    inv = new Invoice();
                    inv.setInvoiceCode("HD-" + today.format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT));
                    inv.setContractId(targetContract.getId());
                    inv.setPeriodStart(adjustmentStart);
                    inv.setPeriodEnd(adjustmentEnd);
                    inv.setIssuedAt(LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh")));
                    inv.setDueDate(today.plusDays(10));
                    inv.setStatus("issued");
                    inv.setNote("Hóa đơn điều chỉnh khoản phạt " + v.getViolationCode() + ".");
                    inv = invoiceRepo.save(inv);
                    inv.setInvoiceCode(compactCode("INV", inv.getId()));
                    invoiceRepo.save(inv);
                }
                if (inv.getDueDate().isBefore(today) && "issued".equals(inv.getStatus())) inv.setStatus("overdue");
                InvoiceItem fineItem = new InvoiceItem();
                fineItem.setInvoiceId(inv.getId());
                fineItem.setItemType("fine");
                fineItem.setDescription("Khoản phạt " + v.getViolationCode() + " · " + v.getTitle());
                fineItem.setQuantity(BigDecimal.ONE);
                fineItem.setUnitPrice(v.getFineAmount());
                fineItem.setAmount(v.getFineAmount());
                fineItem = invoiceItemRepo.save(fineItem);

                ViolationInvoiceItem link = new ViolationInvoiceItem();
                link.setViolationId(id);
                link.setInvoiceItemId(fineItem.getId());
                violationInvoiceRepo.save(link);
                notifyUser(targetContract.getStudent().getUserId(), "Khoản phạt đã được lập hóa đơn",
                        "Biên bản " + v.getViolationCode() + " · " + KtxUtil.formatMoney(v.getFineAmount()) + " ₫, hóa đơn " + inv.getInvoiceCode() + ".",
                        "billing", "invoice", inv.getId());
                return "Đã đưa khoản phạt vào hóa đơn " + inv.getInvoiceCode();
            }
            case "room-edit" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Room r = roomRepo.findById(id).orElseThrow();
                List<Bed> existingBeds = bedRepo.findByRoomId(id);
                if (existingBeds.size() != r.getCapacity())
                    throw new IllegalStateException("Số giường thực tế không khớp sức chứa; hãy đồng bộ cấu hình trước khi sửa phòng.");
                long targetBuildingId;
                int floor;
                int newCapacity;
                BigDecimal newPrice;
                try {
                    targetBuildingId = Long.parseLong(form.getOrDefault("buildingId", "").trim());
                    floor = Integer.parseInt(form.getOrDefault("floor", "").trim());
                    newCapacity = Integer.parseInt(form.getOrDefault("capacity", "").trim());
                    newPrice = new BigDecimal(form.getOrDefault("price", "").trim());
                } catch (RuntimeException ex) {
                    throw new IllegalArgumentException("Một hoặc nhiều thông tin phòng chưa đúng định dạng.");
                }
                Building targetBuilding = buildingRepo.findById(targetBuildingId).orElse(null);
                if ((targetBuilding == null || !targetBuilding.isActive()) && !Objects.equals(targetBuildingId, r.getBuildingId()))
                    throw new IllegalStateException("Tòa nhà đích đã khóa hoặc không tồn tại.");
                String newRoomNumber = form.getOrDefault("roomNumber", "").trim();
                String roomType = form.getOrDefault("roomType", "").trim();
                if (newRoomNumber.isBlank() || newRoomNumber.length() > 30 || floor < 1)
                    throw new IllegalStateException("Mã phòng và tầng chưa hợp lệ.");
                if (roomRepo.existsByBuildingIdAndRoomNumberAndIdNot(targetBuildingId, newRoomNumber, id))
                    throw new IllegalStateException("Mã phòng đã được sử dụng trong tòa nhà này.");
                if ((targetBuildingId != r.getBuildingId() || !newRoomNumber.equals(r.getRoomNumber()))
                        && (existingBeds.stream().anyMatch(b -> contractRepo.existsByBedId(b.getId()))
                        || hasAnyOfferInRoom(id) || assetRepo.findAll().stream().anyMatch(a -> id.equals(a.getRoomId()))
                        || repairRepo.findAll().stream().anyMatch(a -> id.equals(a.getRoomId()))
                        || meterRepo.findAll().stream().anyMatch(a -> id.equals(a.getRoomId()))))
                    throw new IllegalStateException("Không thể đổi tòa hoặc mã phòng sau khi đã phát sinh hợp đồng, đề nghị giường, tài sản, sửa chữa hoặc đồng hồ; hãy giữ nguyên hồ sơ lịch sử.");
                if (newCapacity < 1 || newCapacity > 16)
                    throw new IllegalStateException("Sức chứa cần từ 1 đến 16 giường.");
                r.setBuildingId(targetBuildingId);
                r.setRoomNumber(newRoomNumber);
                r.setFloorNumber(floor);
                if (newCapacity > r.getCapacity()) {
                    Set<String> existingNumbers = existingBeds.stream().map(Bed::getBedNumber)
                            .collect(Collectors.toCollection(() -> new TreeSet<>(String.CASE_INSENSITIVE_ORDER)));
                    int toAdd = newCapacity - r.getCapacity();
                    for (int n = 1; toAdd > 0; n++) {
                        String bedNumber = String.format("G%02d", n);
                        if (!existingNumbers.add(bedNumber)) continue;
                        Bed bed = new Bed(); bed.setRoomId(id); bed.setBedNumber(bedNumber); bed.setStatus("available");
                        bedRepo.save(bed); toAdd--;
                    }
                } else if (newCapacity < r.getCapacity()) {
                    List<Bed> toRemove = existingBeds.stream()
                            .sorted(Comparator.comparingInt((Bed b) -> bedNumberIndex(b.getBedNumber())).reversed()
                                    .thenComparing(Bed::getBedNumber, String.CASE_INSENSITIVE_ORDER.reversed()))
                            .limit(r.getCapacity() - newCapacity).toList();
                    if (toRemove.size() != r.getCapacity() - newCapacity)
                        throw new IllegalStateException("Số giường thực tế không khớp sức chứa hiện tại; hãy đồng bộ cấu hình trước khi giảm.");
                    for (Bed bed : toRemove) {
                        if ("occupied".equals(bed.getStatus()))
                            throw new IllegalStateException("Không thể giảm sức chứa vì giường " + bed.getBedNumber() + " đang có người ở.");
                        if (contractRepo.existsByBedId(bed.getId()) || hasAnyBedOffer(bed.getId()))
                            throw new IllegalStateException("Không thể giảm sức chứa vì các giường cuối đã được ghi trong hợp đồng hoặc đề nghị giường trước đây.");
                    }
                    bedRepo.deleteAll(toRemove);
                }
                r.setCapacity(newCapacity);
                if (newPrice.signum() < 0) throw new IllegalStateException("Giá tháng cần là số không âm.");
                if (roomType.length() < 1 || roomType.length() > 80)
                    throw new IllegalStateException("Loại phòng cần từ 1 đến 80 ký tự.");
                r.setMonthlyPrice(newPrice);
                r.setRoomType(roomType);
                r.setUpdatedAt(LocalDateTime.now());
                if ("full".equals(r.getStatus())) recalculateRoomAvailability(r);
                roomRepo.save(r);
                return "Đã cập nhật thông tin phòng " + r.getRoomNumber();
            }
            case "contract-amend" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Contract c = contractRepo.findById(id).orElseThrow();
                if (!"active".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được gia hạn hợp đồng đang hiệu lực (active).");
                }
                LocalDate newEnd;
                try { newEnd = LocalDate.parse(form.getOrDefault("newEndDate", "")); }
                catch (RuntimeException ex) { throw new IllegalArgumentException("Ngày kết thúc mới không hợp lệ."); }
                if (!newEnd.isAfter(c.getEndDate())) {
                    throw new IllegalStateException("Ngày kết thúc mới phải sau ngày kết thúc hiện tại.");
                }
                LocalDate oldEnd = c.getEndDate();
                String reason = form.getOrDefault("reason", "").trim();
                if (reason.length() < 1 || reason.length() > 500)
                    throw new IllegalArgumentException("Lý do gia hạn cần từ 1 đến 500 ký tự.");
                boolean overlappingRent = invoiceRepo.findByContractIdOrderByIssuedAtDesc(id).stream()
                        .filter(invoice -> !"void".equals(invoice.getStatus()))
                        .filter(invoice -> invoice.getPeriodStart().isBefore(newEnd) && invoice.getPeriodEnd().isAfter(oldEnd))
                        .anyMatch(invoice -> invoiceItemRepo.findByInvoiceId(invoice.getId()).stream()
                                .anyMatch(item -> "room_rent".equals(item.getItemType())));
                if (overlappingRent)
                    throw new IllegalStateException("Khoảng thời gian gia hạn đã có hóa đơn; cần đối chiếu hóa đơn trước khi lập phụ lục.");
                long extensionDays = java.time.temporal.ChronoUnit.DAYS.between(oldEnd, newEnd);
                BigDecimal extensionCycles = BigDecimal.valueOf(extensionDays).divide(new BigDecimal("30"), 3, RoundingMode.HALF_UP);
                BigDecimal extensionAmount = c.getMonthlyPrice().multiply(extensionCycles).setScale(0, RoundingMode.HALF_UP);
                c.setEndDate(newEnd);
                contractRepo.save(c);

                LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                Invoice extensionInvoice = new Invoice();
                extensionInvoice.setInvoiceCode("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
                extensionInvoice.setContractId(id);
                extensionInvoice.setPeriodStart(oldEnd);
                extensionInvoice.setPeriodEnd(newEnd);
                extensionInvoice.setIssuedAt(now);
                extensionInvoice.setDueDate(LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")).plusDays(10));
                extensionInvoice.setStatus("issued");
                extensionInvoice.setNote("Hóa đơn phí gia hạn theo phụ lục hợp đồng. Lý do: " + reason);
                extensionInvoice = invoiceRepo.save(extensionInvoice);
                extensionInvoice.setInvoiceCode(compactCode("INV", extensionInvoice.getId()));
                invoiceRepo.save(extensionInvoice);
                InvoiceItem rentItem = new InvoiceItem();
                rentItem.setInvoiceId(extensionInvoice.getId());
                rentItem.setItemType("room_rent");
                rentItem.setDescription("Tiền phòng gia hạn · " + extensionCycles.setScale(3, RoundingMode.HALF_UP).toPlainString()
                        + " chu kỳ 30 ngày (" + oldEnd.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "–"
                        + newEnd.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")");
                rentItem.setQuantity(extensionCycles);
                rentItem.setUnitPrice(c.getMonthlyPrice());
                rentItem.setAmount(extensionAmount);
                invoiceItemRepo.save(rentItem);

                ContractAmendment amend = new ContractAmendment();
                amend.setContractId(c.getId());
                amend.setAmendmentCode("PL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
                amend.setAmendmentType("renewal");
                amend.setOldValues("Hạn cũ: " + oldEnd.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                amend.setNewValues("Hạn mới: " + newEnd.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        + "; phí gia hạn: " + KtxUtil.formatMoney(extensionAmount) + " ₫");
                amend.setReason(reason);
                amend.setEffectiveDate(oldEnd);
                amend.setCreatedByUserId(user.getUserId());
                amend.setSignedAt(now);
                amend = amendmentRepo.save(amend);
                amend.setAmendmentCode(compactCode("PL", amend.getId()));
                amendmentRepo.save(amend);
                notifyUser(c.getStudent().getUserId(), "Hợp đồng đã được gia hạn",
                        "Hạn mới " + newEnd.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "; hóa đơn gia hạn "
                                + extensionInvoice.getInvoiceCode() + " · " + KtxUtil.formatMoney(extensionAmount) + " ₫.",
                        "billing", "contract", id);
                return "Đã gia hạn hợp đồng " + c.getContractCode() + " đến " + newEnd;
            }
            case "building-delete" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                boolean hasRooms = roomRepo.findAll().stream().anyMatch(r -> r.getBuildingId().equals(id));
                if (hasRooms) {
                    throw new IllegalStateException("Không thể xóa tòa nhà đang có phòng. Hãy xóa các phòng trống trước.");
                }
                buildingRepo.deleteById(id);
                return "Đã xóa tòa nhà thành công (mã tòa gợi ý sẽ tự động giảm).";
            }
            case "room-delete" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Room r = roomRepo.findById(id).orElseThrow();
                boolean hasOccupied = r.getBeds().stream().anyMatch(b -> "occupied".equals(b.getStatus()));
                if (hasOccupied) {
                    throw new IllegalStateException("Không thể xóa phòng đang có sinh viên lưu trú.");
                }
                Set<Long> bedIds = r.getBeds().stream().map(Bed::getId).collect(Collectors.toSet());
                boolean hasContract = contractRepo.findAll().stream().anyMatch(c -> bedIds.contains(c.getBedId()));
                if (hasContract) {
                    throw new IllegalStateException("Không thể xóa phòng đã có lịch sử hợp đồng lưu trú.");
                }
                bedRepo.deleteAll(r.getBeds());
                roomRepo.delete(r);
                return "Đã xóa phòng " + r.getRoomNumber() + " (mã phòng gợi ý sẽ tự động cập nhật).";
            }
            case "service-delete" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                boolean inSub = subscriptionRepo.findAll().stream().anyMatch(s -> s.getServiceId().equals(id));
                boolean inUsage = usageRepo.findAll().stream().anyMatch(u -> u.getServiceId().equals(id));
                boolean inMeter = meterRepo.findAll().stream().anyMatch(m -> m.getServiceId().equals(id));
                if (inSub || inUsage || inMeter) {
                    throw new IllegalStateException("Không thể xóa dịch vụ đang có sinh viên đăng ký hoặc đang gắn đồng hồ.");
                }
                serviceRepo.deleteById(id);
                return "Đã xóa dịch vụ thành công (mã dịch vụ tự động giảm).";
            }
            case "asset-delete" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                assetRepo.deleteById(id);
                return "Đã xóa tài sản phòng (mã kiểm kê tự động giảm).";
            }
            case "meter-delete" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                boolean hasReadings = readingRepo.findAll().stream().anyMatch(r -> r.getMeterId().equals(id));
                if (hasReadings) {
                    throw new IllegalStateException("Không thể xóa đồng hồ đã có lịch sử ghi chỉ số.");
                }
                meterRepo.deleteById(id);
                return "Đã xóa đồng hồ điện/nước thành công.";
            }
            case "notification-read" -> {
                Notification n = notificationRepo.findById(id).orElseThrow();
                if (n.getUserId().equals(user.getUserId()) && n.getReadAt() == null) {
                    n.setReadAt(LocalDateTime.now());
                    notificationRepo.save(n);
                }
            }
            case "service-toggle", "service-price-up", "service-price-down" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                ServiceEntity service = serviceRepo.findById(id).orElseThrow();
                if ("service-toggle".equals(operation)) {
                    if (service.isActive() && service.isMetered() && meterRepo.findAll().stream()
                            .anyMatch(m -> m.getServiceId().equals(id) && m.isActive()))
                        throw new IllegalStateException("Hãy ngừng các đồng hồ đang dùng dịch vụ này trước khi ngừng cung cấp dịch vụ.");
                    service.setActive(!service.isActive());
                }
                else {
                    BigDecimal delta = new BigDecimal("10000");
                    service.setUnitPrice("service-price-up".equals(operation)
                            ? service.getUnitPrice().add(delta)
                            : service.getUnitPrice().subtract(delta).max(BigDecimal.ZERO));
                }
                serviceRepo.save(service);
            }
            case "sub-qty-up", "sub-qty-down" -> {
                ServiceSubscription subscription = subscriptionRepo.findById(id).orElseThrow();
                if (isStudent && !subscription.getContract().getStudent().getUserId().equals(user.getUserId())) {
                    throw new AccessDeniedException("Không có quyền thay đổi đăng ký dịch vụ này.");
                }
                if (!"active".equals(subscription.getStatus())) throw new IllegalStateException("Chỉ thay đổi được dịch vụ đang hoạt động.");
                BigDecimal delta = "sub-qty-up".equals(operation) ? BigDecimal.ONE : BigDecimal.ONE.negate();
                subscription.setQuantity(subscription.getQuantity().add(delta).max(BigDecimal.ONE));
                subscriptionRepo.save(subscription);
            }
            case "building-edit", "building-toggle", "building-delete" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Building building = buildingRepo.findById(id).orElseThrow();
                if ("building-toggle".equals(operation)) building.setActive(!building.isActive());
                else if ("building-edit".equals(operation)) {
                    String code = form.getOrDefault("code", "").trim();
                    String name = form.getOrDefault("name", "").trim();
                    if (code.isBlank() || code.length() > 30 || name.isBlank() || name.length() > 150) throw new IllegalArgumentException("Mã tòa và tên tòa chưa hợp lệ.");
                    if (buildingRepo.findByCode(code).filter(other -> !other.getId().equals(id)).isPresent()) throw new IllegalStateException("Mã tòa đã tồn tại.");
                    building.setCode(code); building.setName(name);
                    building.setAddress(form.getOrDefault("address", "").isBlank() ? null : form.get("address").trim());
                    building.setDescription(form.getOrDefault("description", "").isBlank() ? null : form.get("description").trim());
                } else {
                    boolean hasRooms = roomRepo.findAll().stream().anyMatch(r -> id.equals(r.getBuildingId()));
                    boolean hasRegistrations = registrationRepo.findAll().stream().anyMatch(r -> id.equals(r.getPreferredBuildingId()));
                    if (hasRooms || hasRegistrations) throw new IllegalStateException("Không thể xóa tòa đã có phòng hoặc hồ sơ; hãy khóa tòa để giữ lịch sử.");
                    buildingRepo.delete(building);
                    return "Đã xóa tòa nhà chưa phát sinh dữ liệu.";
                }
                buildingRepo.save(building);
            }
            case "room-open", "room-close", "room-maintenance", "room-deactivate", "room-delete" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Room room = roomRepo.findById(id).orElseThrow();
                if ("room-delete".equals(operation)) {
                    List<Bed> roomBeds = bedRepo.findByRoomId(id);
                    Set<Long> bedIds = roomBeds.stream().map(Bed::getId).collect(Collectors.toSet());
                    boolean hasHistory = contractRepo.findAll().stream().anyMatch(c -> bedIds.contains(c.getBedId()))
                            || hasAnyOfferInRoom(id)
                            || assetRepo.findAll().stream().anyMatch(a -> id.equals(a.getRoomId()))
                            || repairRepo.findAll().stream().anyMatch(a -> id.equals(a.getRoomId()))
                            || meterRepo.findAll().stream().anyMatch(a -> id.equals(a.getRoomId()));
                    if (hasHistory) throw new IllegalStateException("Phòng đã có hợp đồng, đề nghị giường, tài sản, sửa chữa hoặc đồng hồ. Hãy ngừng phòng thay vì xóa lịch sử.");
                    bedRepo.deleteAll(roomBeds); roomRepo.delete(room);
                    return "Đã xóa phòng chưa phát sinh lịch sử.";
                }
                if ("room-deactivate".equals(operation)) {
                    if ("inactive".equals(room.getStatus())) throw new IllegalStateException("Phòng này đã ngừng vận hành.");
                    if (contractRepo.findAll().stream().anyMatch(c -> c.getBed() != null && id.equals(c.getBed().getRoomId()) && Set.of("active", "draft").contains(c.getStatus())))
                        throw new IllegalStateException("Không thể ngừng phòng khi vẫn còn giường có hợp đồng hiệu lực hoặc bản nháp.");
                    if (hasOpenOfferInRoom(id)) throw new IllegalStateException("Không thể ngừng phòng khi vẫn còn đề nghị giường đang chờ phản hồi.");
                    room.setStatus("inactive");
                } else if ("room-maintenance".equals(operation)) {
                    if ("inactive".equals(room.getStatus())) throw new IllegalStateException("Phòng đã ngừng vận hành; không thể chuyển sang bảo trì.");
                    room.setStatus("maintenance");
                } else if ("room-close".equals(operation)) {
                    if (Set.of("inactive", "maintenance").contains(room.getStatus()))
                        throw new IllegalStateException("Không thể tạm đóng nhận đăng ký khi phòng đang ngừng vận hành hoặc bảo trì.");
                    room.setStatus("closed");
                }
                else {
                    if (room.getBuilding() == null || !room.getBuilding().isActive()) throw new IllegalStateException("Hãy mở lại tòa nhà trước khi mở phòng.");
                    List<Bed> roomBeds = bedRepo.findByRoomId(id);
                    Set<Long> roomBedIds = roomBeds.stream().map(Bed::getId).collect(Collectors.toSet());
                    Set<Long> reserved = contractRepo.findAll().stream()
                            .filter(c -> roomBedIds.contains(c.getBedId()) && Set.of("active", "draft").contains(c.getStatus()))
                            .map(Contract::getBedId).collect(Collectors.toSet());
                    long available = roomBeds.stream().filter(b -> "available".equals(b.getStatus()) && !reserved.contains(b.getId())).count();
                    long assigned = roomBeds.stream().filter(b -> "occupied".equals(b.getStatus()) || reserved.contains(b.getId())).count();
                    if (available > 0) room.setStatus("available");
                    else if (assigned >= room.getCapacity()) room.setStatus("full");
                    else throw new IllegalStateException("Phòng chưa có giường nào có thể tiếp nhận; hãy mở hoặc bổ sung giường trước.");
                }
                room.setUpdatedAt(LocalDateTime.now()); roomRepo.save(room);
            }
            case "bed-add", "bed-edit", "bed-open", "bed-maintenance", "bed-deactivate", "bed-delete", "bed-toggle", "bed-remove" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                if ("bed-add".equals(operation)) {
                    Room room = roomRepo.findById(id).orElseThrow();
                    if ("inactive".equals(room.getStatus()) || room.getBuilding() == null || !room.getBuilding().isActive()) throw new IllegalStateException("Phòng hoặc tòa đã ngừng hoạt động.");
                    List<Bed> beds = bedRepo.findByRoomId(id);
                    if (beds.size() >= 16) throw new IllegalStateException("Mỗi phòng tối đa 16 giường.");
                    int number = 1; while (bedRepo.findByRoomIdAndBedNumber(id, String.format("G%02d", number)).isPresent()) number++;
                    Bed bed = new Bed(); bed.setRoomId(id); bed.setBedNumber(String.format("G%02d", number)); bed.setStatus("available"); bedRepo.save(bed);
                    room.setCapacity(beds.size() + 1); if ("full".equals(room.getStatus())) room.setStatus("available");
                    room.setUpdatedAt(LocalDateTime.now()); roomRepo.save(room);
                    return "Đã thêm giường " + bed.getBedNumber() + " vào phòng.";
                }
                Bed bed = bedRepo.findById(id).orElseThrow();
                Room room = roomRepo.findById(bed.getRoomId()).orElseThrow();
                boolean hasContract = contractRepo.findAll().stream().anyMatch(c -> id.equals(c.getBedId()));
                boolean hasActiveContract = contractRepo.findAll().stream().anyMatch(c -> id.equals(c.getBedId()) && Set.of("active", "draft").contains(c.getStatus()));
                boolean hasOpenOffer = hasOpenBedOffer(id);
                boolean hasAnyOffer = hasAnyBedOffer(id);
                if ("bed-edit".equals(operation)) {
                    String newNumber = form.getOrDefault("bedNumber", "").trim();
                    if (hasContract || hasAnyOffer) throw new IllegalStateException("Không thể đổi mã giường đã xuất hiện trong hợp đồng hoặc lịch sử phân bổ.");
                    if (newNumber.isBlank() || newNumber.length() > 30) throw new IllegalStateException("Mã giường cần từ 1 đến 30 ký tự.");
                    if (bedRepo.findByRoomIdAndBedNumber(bed.getRoomId(), newNumber).filter(other -> !other.getId().equals(id)).isPresent()) throw new IllegalStateException("Mã giường đã tồn tại trong phòng.");
                    bed.setBedNumber(newNumber);
                } else if ("bed-open".equals(operation)) {
                    if (room.getBuilding() == null || !room.getBuilding().isActive() || "inactive".equals(room.getStatus())) throw new IllegalStateException("Phòng hoặc tòa đang ngừng hoạt động.");
                    if (hasActiveContract) throw new IllegalStateException("Không thể thay đổi giường đang được giữ hoặc có hợp đồng hiệu lực.");
                    bed.setStatus("available");
                } else if ("bed-maintenance".equals(operation)) {
                    if (hasActiveContract) throw new IllegalStateException("Không thể thay đổi giường đang được giữ hoặc có hợp đồng hiệu lực.");
                    if (hasOpenOffer) throw new IllegalStateException("Giường đang có đề nghị chờ sinh viên phản hồi; hãy xử lý đề nghị trước.");
                    bed.setStatus("maintenance");
                } else if ("bed-deactivate".equals(operation)) {
                    if (hasActiveContract) throw new IllegalStateException("Không thể thay đổi giường đang được giữ hoặc có hợp đồng hiệu lực.");
                    if (hasOpenOffer) throw new IllegalStateException("Giường đang có đề nghị chờ sinh viên phản hồi; hãy xử lý đề nghị trước.");
                    bed.setStatus("inactive");
                } else if ("bed-toggle".equals(operation)) {
                    if (hasActiveContract) throw new IllegalStateException("Giường đang có hợp đồng lưu trú hoặc giữ chỗ, không thể đổi trạng thái.");
                    if (hasOpenOffer) throw new IllegalStateException("Giường đang có đề nghị chờ sinh viên phản hồi; hãy xử lý đề nghị trước.");
                    if (!Set.of("available", "maintenance").contains(bed.getStatus())) throw new IllegalStateException("Chỉ có thể chuyển đổi giữa trạng thái trống và bảo trì cho giường chưa sử dụng.");
                    if ("maintenance".equals(bed.getStatus()) && ("inactive".equals(room.getStatus()) || room.getBuilding() == null || !room.getBuilding().isActive()))
                        throw new IllegalStateException("Không thể mở lại giường trong phòng đã ngừng vận hành hoặc tòa nhà đã khóa.");
                    bed.setStatus("maintenance".equals(bed.getStatus()) ? "available" : "maintenance");
                } else if ("bed-delete".equals(operation)) {
                    if (hasActiveContract) throw new IllegalStateException("Không thể thay đổi giường đang được giữ hoặc có hợp đồng hiệu lực.");
                    if (hasOpenOffer) throw new IllegalStateException("Giường đang có đề nghị chờ sinh viên phản hồi; hãy xử lý đề nghị trước.");
                    if (!"inactive".equals(bed.getStatus())) throw new IllegalStateException("Chỉ xóa được giường đã ngừng sử dụng.");
                    if (hasContract || hasAnyOffer) throw new IllegalStateException("Không thể xóa giường đã xuất hiện trong hợp đồng hoặc lịch sử đề nghị.");
                    if (room.getCapacity() <= 1) throw new IllegalStateException("Phòng phải còn ít nhất một giường.");
                    bedRepo.delete(bed); room.setCapacity(room.getCapacity() - 1);
                    if ("full".equals(room.getStatus())) recalculateRoomAvailability(room);
                    roomRepo.save(room);
                    return "Đã xóa giường chưa phát sinh lịch sử.";
                } else {
                    if (hasContract || hasAnyOffer) throw new IllegalStateException("Giường đã phát sinh hợp đồng hoặc lịch sử đề nghị; hãy chuyển ngừng sử dụng thay vì xóa.");
                    if (room.getCapacity() <= 1) throw new IllegalStateException("Phòng phải có ít nhất 1 giường.");
                    bedRepo.delete(bed); room.setCapacity(Math.max(1, room.getCapacity() - 1)); roomRepo.save(room);
                    return "Đã xóa giường khỏi phòng.";
                }
                bedRepo.save(bed);
                if ("full".equals(room.getStatus())) recalculateRoomAvailability(room);
                if ("bed-toggle".equals(operation) && Set.of("available", "full").contains(room.getStatus())) {
                    long availableAfter = bedRepo.findByRoomId(room.getId()).stream().filter(b -> "available".equals(b.getStatus()))
                            .filter(b -> contractRepo.findAll().stream().noneMatch(c -> b.getId().equals(c.getBedId()) && Set.of("active", "draft").contains(c.getStatus()))).count();
                    room.setStatus(availableAfter == 0 ? "full" : "available");
                }
                roomRepo.save(room);
            }
            case "role-permissions-save" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Role role = roleRepo.findById(id).orElseThrow();
                if ("system_admin".equals(role.getCode())) throw new IllegalStateException("Không thể thay đổi quyền mặc định của Quản trị hệ thống.");
                String permissions = form.getOrDefault("permissionIds", "");
                List<Long> permissionIds = new ArrayList<>();
                for (String permissionId : permissions.split(",")) {
                    if (permissionId.isBlank()) continue;
                    long parsed;
                    try { parsed = Long.parseLong(permissionId.trim()); }
                    catch (NumberFormatException ex) { throw new IllegalArgumentException("Danh sách quyền gửi lên không hợp lệ."); }
                    if (parsed <= 0) throw new IllegalArgumentException("Danh sách quyền gửi lên không hợp lệ.");
                    if (!permissionIds.contains(parsed)) permissionIds.add(parsed);
                }
                if (!permissionIds.isEmpty()) {
                    String placeholders = String.join(",", Collections.nCopies(permissionIds.size(), "?"));
                    Integer matchingPermissions = jdbcTemplate.queryForObject(
                            "SELECT COUNT(*) FROM permissions WHERE id IN (" + placeholders + ")", Integer.class, permissionIds.toArray());
                    if (matchingPermissions == null || matchingPermissions != permissionIds.size())
                        throw new IllegalArgumentException("Danh sách quyền gửi lên không hợp lệ.");
                }
                jdbcTemplate.update("DELETE FROM role_permissions WHERE role_id=?", id);
                for (Long permissionId : permissionIds)
                    jdbcTemplate.update("INSERT INTO role_permissions(role_id,permission_id) VALUES (?,?)", id, permissionId);
            }
            case "auto-allocate-all" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                List<RoomRegistration> pending = registrationRepo.findAllByOrderBySubmittedAtDesc().stream()
                        .filter(r -> Set.of("pending", "waiting_list").contains(r.getStatus())
                                && "new_registration".equals(r.getRegistrationType()))
                        .sorted(Comparator.comparingInt((RoomRegistration r) -> KtxUtil.calculatePriorityScore(r.getNote(), r.isPriorityVerified())).reversed()
                                .thenComparing(RoomRegistration::getSubmittedAt)).toList();
                int allocated = 0;
                int movedWaitlist = 0;
                int missingGender = 0;
                for (RoomRegistration reg : pending) {
                    if (reg.getNote() != null && KtxUtil.extractNoteField(reg.getNote(), "[Ưu tiên:") != null && !reg.isPriorityVerified()) continue;
                    Student applicant = studentRepo.findById(reg.getStudentId()).orElseThrow();
                    if (applicant.getGender() == null || applicant.getGender().isBlank() || "unspecified".equals(applicant.getGender())) {
                        missingGender++;
                        continue;
                    }
                    boolean alreadyAssigned = contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(reg.getStudentId(), "active").size() > 0
                            || contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(reg.getStudentId(), "draft").size() > 0;
                    if (alreadyAssigned) continue;
                    Bed freeBed = bedRepo.findByStatus("available").stream()
                            .filter(b -> b.getRoom() != null && "available".equals(b.getRoom().getStatus())
                                    && b.getRoom().getBuilding() != null && b.getRoom().getBuilding().isActive())
                            .filter(b -> reg.getPreferredBuildingId() == null || reg.getPreferredBuildingId().equals(b.getRoom().getBuildingId()))
                            .filter(b -> reg.getPreferredRoomType() == null || reg.getPreferredRoomType().equals(b.getRoom().getRoomType()))
                            .filter(b -> contractRepo.findAll().stream().noneMatch(c -> b.getId().equals(c.getBedId()) && Set.of("active", "draft").contains(c.getStatus())))
                            .sorted(Comparator.comparing((Bed b) -> b.getRoom().getBuilding().getCode())
                                    .thenComparing(b -> b.getRoom().getRoomNumber()).thenComparing(Bed::getBedNumber))
                            .findFirst().orElse(null);
                    if (freeBed == null) {
                        if (!"waiting_list".equals(reg.getStatus())) {
                            reg.setStatus("waiting_list"); registrationRepo.save(reg);
                            saveReview(reg.getId(), user.getUserId(), "waitlist", "Không còn giường phù hợp; hồ sơ được chuyển vào danh sách chờ ưu tiên.");
                            notifyUser(applicant.getUserId(), "Hồ sơ chuyển vào Danh sách chờ KTX",
                                    "Hiện chưa có giường phù hợp với nguyện vọng của hồ sơ " + reg.getRegistrationCode() + ". Hồ sơ được xếp vào Danh sách chờ ưu tiên.",
                                    "operation", "room_registration", reg.getId());
                            movedWaitlist++;
                        }
                        continue;
                    }
                    freeBed.setStatus("occupied"); bedRepo.save(freeBed);
                    markRoomFullIfNeeded(freeBed);
                    Contract contract = new Contract();
                    contract.setContractCode("HD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                    contract.setRegistrationId(reg.getId()); contract.setStudentId(reg.getStudentId()); contract.setBedId(freeBed.getId());
                    contract.setCreatedByUserId(user.getUserId()); contract.setStartDate(reg.getRequestedStartDate()); contract.setEndDate(reg.getRequestedEndDate());
                    contract.setMonthlyPrice(freeBed.getRoom().getMonthlyPrice()); contract.setDepositAmount(freeBed.getRoom().getMonthlyPrice());
                    contract.setStatus("draft"); contract.setTerms("Hợp đồng xếp phòng tự động theo thứ hạng điểm ưu tiên xét duyệt KTX. Thời hạn giữ chỗ là 48 giờ.");
                    contract.setCreatedAt(LocalDateTime.now()); contract = contractRepo.save(contract);
                    reg.setStatus("contracted"); registrationRepo.save(reg);
                    LocalDateTime now = LocalDateTime.now();
                    Invoice invoice = new Invoice(); invoice.setInvoiceCode("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                    invoice.setContractId(contract.getId()); invoice.setPeriodStart(reg.getRequestedStartDate());
                    invoice.setPeriodEnd(reg.getRequestedStartDate().plusDays(30)); invoice.setIssuedAt(now);
                    invoice.setDueDate(now.plusHours(48).toLocalDate()); invoice.setStatus("issued");
                    invoice.setNote("Tiền phòng tháng đầu. Tiền cọc được yêu cầu và đối soát riêng trong sổ cọc.");
                    invoice = invoiceRepo.save(invoice);
                    InvoiceItem item = new InvoiceItem(); item.setInvoiceId(invoice.getId()); item.setItemType("room_rent");
                    item.setDescription("Tiền phòng chu kỳ 30 ngày (" + freeBed.getRoom().getRoomNumber() + ")");
                    item.setQuantity(BigDecimal.ONE); item.setUnitPrice(freeBed.getRoom().getMonthlyPrice());
                    item.setAmount(freeBed.getRoom().getMonthlyPrice()); invoiceItemRepo.save(item);
                    saveReview(reg.getId(), user.getUserId(), "approved", "Tự động duyệt theo điểm ưu tiên ("
                            + KtxUtil.calculatePriorityScore(reg.getNote(), reg.isPriorityVerified()) + " điểm). Đã phân "
                            + freeBed.getRoom().getRoomNumber() + " · Giường " + freeBed.getBedNumber() + ".");
                    notifyUser(applicant.getUserId(), "Hồ sơ đăng ký phòng đã được duyệt tự động",
                            "Hồ sơ " + reg.getRegistrationCode() + " được xếp vào " + freeBed.getRoom().getBuilding().getName()
                                    + " · Phòng " + freeBed.getRoom().getRoomNumber() + " · Giường " + freeBed.getBedNumber()
                                    + ". Hạn giữ chỗ đến " + now.plusHours(48).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + ".",
                            "operation", "room_registration", reg.getId());
                    allocated++;
                }
                return "Duyệt tự động hoàn tất: đã xếp " + allocated + " hồ sơ, chuyển " + movedWaitlist
                        + " hồ sơ vào danh sách chờ; bỏ qua " + missingGender + " hồ sơ chưa xác minh giới tính.";
            }
            case "revoke-expired" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                RoomRegistration reg = registrationRepo.findById(id).orElseThrow();
                Contract contract = contractRepo.findByRegistrationId(id).orElseThrow(() -> new IllegalStateException("Không tìm thấy hợp đồng giữ chỗ."));
                if (!"contracted".equals(reg.getStatus()) || !"draft".equals(contract.getStatus())) throw new IllegalStateException("Hồ sơ không còn là chỗ giữ ở trạng thái nháp.");
                LocalDateTime expiry = contract.getCreatedAt().plusHours(48);
                if (LocalDateTime.now().isBefore(expiry)) throw new IllegalStateException("Chưa hết thời hạn giữ chỗ 48 giờ.");
                List<Invoice> invoices = invoiceRepo.findByContractIdOrderByIssuedAtDesc(contract.getId());
                BigDecimal netInvoiceCollections = jdbcTemplate.queryForObject("""
                        SELECT COALESCE(SUM(CASE WHEN p.status='completed' THEN p.amount-COALESCE(r.refunded,0) ELSE 0 END),0)
                        FROM payments p JOIN invoices i ON i.id=p.invoice_id
                        LEFT JOIN (SELECT payment_id,SUM(amount) AS refunded FROM payment_refunds WHERE status='completed' GROUP BY payment_id) r ON r.payment_id=p.id
                        WHERE i.contract_id=?
                        """, BigDecimal.class, contract.getId());
                BigDecimal netDeposits = depositRepo.findByContractId(contract.getId()).stream()
                        .filter(d -> "completed".equals(d.getStatus()))
                        .map(d -> "collected".equals(d.getTransactionType()) ? d.getAmount() : d.getAmount().negate())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                Long unsettledPayments = jdbcTemplate.queryForObject("""
                        SELECT COUNT(*) FROM payments p JOIN invoices i ON i.id=p.invoice_id
                        WHERE i.contract_id=? AND (p.status='pending' OR EXISTS
                          (SELECT 1 FROM payment_refunds r WHERE r.payment_id=p.id AND r.status='pending'))
                        """, Long.class, contract.getId());
                boolean pendingDeposits = depositRepo.findByContractId(contract.getId()).stream().anyMatch(d -> "pending".equals(d.getStatus()));
                if ((netInvoiceCollections != null && netInvoiceCollections.signum() > 0)
                        || netDeposits.signum() > 0 || (unsettledPayments != null && unsettledPayments > 0) || pendingDeposits)
                    throw new IllegalStateException("Có khoản thu hoặc yêu cầu đối soát đang tồn tại. Hãy đối chiếu/hoàn tiền trước khi thu hồi giường.");
                invoices.forEach(i -> { i.setStatus("void"); invoiceRepo.save(i); });
                Bed bed = bedRepo.findById(contract.getBedId()).orElseThrow(); bed.setStatus("available"); bedRepo.save(bed);
                if (bed.getRoom() != null && "full".equals(bed.getRoom().getStatus())) { bed.getRoom().setStatus("available"); roomRepo.save(bed.getRoom()); }
                contract.setStatus("cancelled"); contractRepo.save(contract); reg.setStatus("cancelled"); registrationRepo.save(reg);
                return "Đã thu hồi chỗ giữ quá hạn và trả giường về trạng thái trống.";
            }
            default -> throw new IllegalStateException("Thao tác không hợp lệ: " + operation);
        }
        return "Đã cập nhật trạng thái thành công.";
    }

    private String nextBuildingCode() {
        Set<String> existing = buildingRepo.findAll().stream()
                .map(b -> b.getCode().trim().toUpperCase()).collect(Collectors.toSet());
        for (char c = 'A'; c <= 'Z'; c++) {
            String s = String.valueOf(c);
            if (!existing.contains(s)) return s;
        }
        return "T" + (existing.size() + 1);
    }

    private String nextRoomNumber() {
        return buildingRepo.findAllByOrderByCodeAsc().stream().findFirst()
                .map(b -> nextRoomNumberFor(b.getId(), 1))
                .orElse("A-101");
    }

    private String nextRoomNumberFor(Long buildingId, int floor) {
        Building b = buildingRepo.findById(buildingId).orElse(null);
        String prefix = (b != null ? b.getCode().trim().toUpperCase() : "A") + "-" + floor;
        Set<String> existing = roomRepo.findAll().stream()
                .filter(r -> r.getBuildingId().equals(buildingId))
                .map(r -> r.getRoomNumber().trim().toUpperCase())
                .collect(Collectors.toSet());
        for (int i = 1; i <= 99; i++) {
            String candidate = prefix + String.format("%02d", i);
            if (!existing.contains(candidate)) return candidate;
        }
        return prefix + (existing.size() + 1);
    }

    private String nextAssetTag() {
        Set<String> existing = assetRepo.findAll().stream()
                .filter(a -> a.getAssetTag() != null)
                .map(a -> a.getAssetTag().trim().toUpperCase()).collect(Collectors.toSet());
        for (int i = 1; i <= 9999; i++) {
            String candidate = String.format("TS-%03d", i);
            if (!existing.contains(candidate)) return candidate;
        }
        return "TS-" + (existing.size() + 1);
    }

    private String nextMeterCode() {
        Set<String> existing = meterRepo.findAll().stream()
                .map(m -> m.getMeterCode().trim().toUpperCase()).collect(Collectors.toSet());
        for (int i = 1; i <= 9999; i++) {
            String candidate = String.format("DH-%03d", i);
            if (!existing.contains(candidate)) return candidate;
        }
        return "DH-" + (existing.size() + 1);
    }

    private void addTag(List<String> list, String key, String val) {
        if (val != null && !val.isBlank() && !"Không".equals(val) && !"none".equals(val)) {
            list.add("[" + key + ": " + val.trim() + "]");
        }
    }

    private void saveReview(Long registrationId, Long reviewerId, String decision, String comment) {
        RegistrationReview review = new RegistrationReview();
        review.setRegistrationId(registrationId);
        review.setReviewerUserId(reviewerId);
        review.setDecision(decision);
        review.setComment(comment);
        review.setReviewedAt(LocalDateTime.now());
        reviewRepo.save(review);
    }

    private boolean hasAnyBedOffer(Long bedId) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM registration_bed_offers WHERE bed_id=?", Long.class, bedId) > 0;
    }

    private boolean hasOpenBedOffer(Long bedId) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM registration_bed_offers WHERE bed_id=? "
                + "AND status IN ('offered','accepted') AND (expires_at IS NULL OR expires_at>?)", Long.class, bedId, now) > 0;
    }

    private boolean hasAnyOfferInRoom(Long roomId) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM registration_bed_offers o "
                + "JOIN beds b ON b.id=o.bed_id WHERE b.room_id=?", Long.class, roomId) > 0;
    }

    private boolean hasOpenOfferInRoom(Long roomId) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM registration_bed_offers o "
                + "JOIN beds b ON b.id=o.bed_id WHERE b.room_id=? AND o.status IN ('offered','accepted') "
                + "AND (o.expires_at IS NULL OR o.expires_at>?)", Long.class, roomId, now) > 0;
    }

    private void recalculateRoomAvailability(Room room) {
        List<Bed> beds = bedRepo.findByRoomId(room.getId());
        Set<Long> bedIds = beds.stream().map(Bed::getId).collect(Collectors.toSet());
        Set<Long> reserved = contractRepo.findAll().stream()
                .filter(c -> bedIds.contains(c.getBedId()) && Set.of("active", "draft").contains(c.getStatus()))
                .map(Contract::getBedId).collect(Collectors.toSet());
        long occupied = beds.stream().filter(b -> "occupied".equals(b.getStatus()) || reserved.contains(b.getId())).count();
        if (occupied < room.getCapacity()) room.setStatus("available");
    }

    private int bedNumberIndex(String value) {
        String digits = value == null ? "" : value.replaceAll("\\D", "");
        try { return Integer.parseInt(digits); }
        catch (NumberFormatException ex) { return Integer.MIN_VALUE; }
    }

    private String nextServiceCode() {
        int max = serviceRepo.findAll().stream().map(ServiceEntity::getCode).filter(Objects::nonNull)
                .map(code -> code.replaceAll("\\D", ""))
                .mapToInt(digits -> {
                    try { return Integer.parseInt(digits); }
                    catch (NumberFormatException ex) { return 0; }
                }).max().orElse(0);
        return String.format(Locale.ROOT, "DV-%03d", max + 1);
    }

    private String compactCode(String prefix, Long id) {
        return prefix + "-" + String.format(Locale.ROOT, "%04d", id);
    }

    private boolean invoicePeriodExists(List<Invoice> invoices, LocalDate start, LocalDate end) {
        for (Invoice invoice : invoices) {
            if (start.equals(invoice.getPeriodStart()) && end.equals(invoice.getPeriodEnd())) return true;
        }
        return false;
    }

    private boolean hasRole(CustomUserPrincipal user, String roleCode) {
        return user.getAuthorities().stream().anyMatch(authority -> ("ROLE_" + roleCode).equals(authority.getAuthority()));
    }

    private boolean isStrongPassword(String password) {
        if (password == null || password.length() < 12
                || password.chars().noneMatch(Character::isUpperCase)
                || password.chars().noneMatch(Character::isLowerCase)
                || password.chars().noneMatch(Character::isDigit)
                || password.chars().noneMatch(ch -> !Character.isLetterOrDigit(ch))) return false;
        return !Set.of("Password123456", "Password123!", "Qwerty123456!", "Welcome123456!", "Admin123456!")
                .stream().anyMatch(common -> common.equalsIgnoreCase(password.trim()));
    }

    private List<AssetChecklistInput> parseAssetChecklist(String serialized, List<RoomAsset> roomAssets, String operationLabel) {
        List<AssetChecklistInput> checklist;
        try {
            checklist = serialized == null || serialized.isBlank()
                    ? List.of() : objectMapper.readValue(serialized, new TypeReference<>() {});
        } catch (Exception ex) {
            throw new IllegalStateException("Dữ liệu kiểm kê tài sản khi " + operationLabel + " không hợp lệ. Hãy mở lại biên bản và nhập lại.");
        }
        if (checklist.size() != roomAssets.size()
                || checklist.stream().map(AssetChecklistInput::assetId).distinct().count() != roomAssets.size()
                || roomAssets.stream().anyMatch(asset -> checklist.stream().noneMatch(item -> item.assetId() == asset.getId()))) {
            throw new IllegalStateException("Hãy ghi nhận đủ từng tài sản của phòng trước khi xác nhận " + operationLabel + ".");
        }
        if (checklist.stream().anyMatch(item -> item.condition() == null
                || !Set.of("good", "damaged", "missing").contains(item.condition())
                || (item.note() != null && item.note().length() > 250))) {
            throw new IllegalStateException("Tình trạng hoặc ghi chú kiểm kê tài sản không hợp lệ.");
        }
        return checklist;
    }

    private AssetEvidence buildCheckinEvidence(List<RoomAsset> roomAssets, List<AssetChecklistInput> checklist, String note) {
        if (roomAssets.isEmpty()) {
            return new AssetEvidence("Phòng chưa có danh mục tài sản để kiểm kê khi nhận phòng.", note == null ? "" : note.trim());
        }
        Map<Long, AssetChecklistInput> byId = checklist.stream().collect(Collectors.toMap(AssetChecklistInput::assetId, item -> item));
        List<String> lines = new ArrayList<>();
        for (RoomAsset asset : roomAssets) {
            AssetChecklistInput result = byId.get(asset.getId());
            String conditionText = switch (result.condition()) {
                case "good" -> "đủ, bình thường";
                case "damaged" -> "đã hư hỏng khi bàn giao";
                default -> "thiếu/mất khi bàn giao";
            };
            String tag = asset.getAssetTag() == null || asset.getAssetTag().isBlank() ? "" : " (" + asset.getAssetTag() + ")";
            String detail = result.note() == null || result.note().isBlank() ? "" : " — " + result.note().trim();
            lines.add(asset.getName() + tag + ": SL " + asset.getQuantity() + ", " + conditionText + detail);
        }
        int exceptions = (int) checklist.stream().filter(item -> Set.of("damaged", "missing").contains(item.condition())).count();
        String summary = "Đã kiểm kê " + roomAssets.size() + " mục tài sản; ghi nhận " + exceptions + " mục hư hỏng hoặc thiếu/mất lúc nhận phòng.";
        List<String> noteParts = new ArrayList<>(List.of("Kiểm kê tài sản khi nhận phòng:"));
        noteParts.addAll(lines);
        if (note != null && !note.isBlank()) noteParts.add("Ghi chú bàn giao: " + note.trim());
        return new AssetEvidence(summary, String.join(System.lineSeparator(), noteParts));
    }

    private AssetEvidence buildCheckoutEvidence(List<RoomAsset> roomAssets, List<AssetChecklistInput> checklist,
                                               BigDecimal deductionAmount, String deductionReason) {
        Map<Long, AssetChecklistInput> byId = checklist.stream().collect(Collectors.toMap(AssetChecklistInput::assetId, item -> item));
        List<String> noteParts = new ArrayList<>();
        noteParts.add("Kiểm kê tài sản:");
        for (RoomAsset asset : roomAssets) {
            AssetChecklistInput result = byId.get(asset.getId());
            String conditionText = switch (result.condition()) {
                case "good" -> "đủ, bình thường";
                case "damaged" -> "hư hỏng";
                default -> "thiếu/mất";
            };
            String tag = asset.getAssetTag() == null || asset.getAssetTag().isBlank() ? "" : " (" + asset.getAssetTag() + ")";
            String detail = result.note() == null || result.note().isBlank() ? "" : " — " + result.note().trim();
            noteParts.add(asset.getName() + tag + ": SL " + asset.getQuantity() + ", " + conditionText + detail);
        }
        if (deductionAmount.signum() > 0) noteParts.add("Đề nghị khấu trừ " + KtxUtil.formatMoney(deductionAmount) + " ₫: " + deductionReason.trim());
        int exceptions = (int) checklist.stream().filter(item -> Set.of("damaged", "missing").contains(item.condition())).count();
        String summary = exceptions > 0
                ? "Đã kiểm kê " + roomAssets.size() + " mục tài sản; ghi nhận " + exceptions + " mục hư hỏng hoặc thiếu/mất."
                : "Đã kiểm kê " + roomAssets.size() + " mục tài sản; chưa ghi nhận hư hỏng hoặc thiếu/mất.";
        return new AssetEvidence(summary, String.join(System.lineSeparator(), noteParts));
    }

    private String assetConditionJson(String summary, List<RoomAsset> roomAssets, List<AssetChecklistInput> checklist) {
        Map<Long, AssetChecklistInput> byId = checklist.stream().collect(Collectors.toMap(AssetChecklistInput::assetId, item -> item));
        List<Map<String, Object>> items = roomAssets.stream().map(asset -> {
            AssetChecklistInput input = byId.get(asset.getId());
            return Map.<String, Object>of("assetId", asset.getId(), "name", asset.getName(), "assetTag",
                    asset.getAssetTag() == null ? "" : asset.getAssetTag(), "quantity", asset.getQuantity(),
                    "condition", input.condition(), "note", input.note() == null ? "" : input.note().trim());
        }).toList();
        try {
            return objectMapper.writeValueAsString(Map.of("summary", summary, "assets", items));
        } catch (Exception ex) {
            throw new IllegalStateException("Không thể lưu biên bản kiểm kê tài sản.");
        }
    }

    private record AssetChecklistInput(long assetId, String condition, String note) {}
    private record AssetEvidence(String summary, String note) {}

    private String checksumSha256(byte[] content) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content)); }
        catch (java.security.NoSuchAlgorithmException ex) { throw new IllegalStateException("Thiếu hỗ trợ SHA-256.", ex); }
    }

    private String storeRegistrationProof(MultipartFile proofFile) {
        String originalName = proofFile.getOriginalFilename() == null ? ""
                : Paths.get(proofFile.getOriginalFilename().replace('\\', '/')).getFileName().toString();
        String extension = originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf('.')).toLowerCase(Locale.ROOT) : "";
        if (!Set.of(".pdf", ".jpg", ".jpeg", ".png").contains(extension) || proofFile.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException("Minh chứng phải là PDF, JPG hoặc PNG và dung lượng tối đa 5 MB.");
        }
        try {
            byte[] bytes = proofFile.getBytes();
            boolean valid = switch (extension) {
                case ".pdf" -> bytes.length >= 5 && bytes[0] == '%' && bytes[1] == 'P' && bytes[2] == 'D' && bytes[3] == 'F' && bytes[4] == '-';
                case ".jpg", ".jpeg" -> bytes.length >= 3 && (bytes[0] & 0xff) == 0xff && (bytes[1] & 0xff) == 0xd8 && (bytes[2] & 0xff) == 0xff;
                case ".png" -> bytes.length >= 8 && (bytes[0] & 0xff) == 0x89 && bytes[1] == 'P' && bytes[2] == 'N'
                        && bytes[3] == 'G' && (bytes[4] & 0xff) == 0x0d && (bytes[5] & 0xff) == 0x0a
                        && (bytes[6] & 0xff) == 0x1a && (bytes[7] & 0xff) == 0x0a;
                default -> false;
            };
            if (!valid) throw new IllegalArgumentException("Nội dung minh chứng không khớp định dạng PDF, JPG hoặc PNG.");
            Path root = Paths.get("App_Data", "uploads", "proofs").toAbsolutePath().normalize();
            Files.createDirectories(root);
            String filename = "proof_" + UUID.randomUUID().toString().replace("-", "") + extension;
            Path target = root.resolve(filename).normalize();
            if (!target.startsWith(root)) throw new IllegalStateException("Không thể xác định vị trí lưu minh chứng.");
            Files.write(target, bytes);
            return filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Không thể lưu file minh chứng.", ex);
        }
    }

    private void notifySystemAdmins(String title, String message, String entityType, Long entityId) {
        jdbcTemplate.query("""
                SELECT DISTINCT ur.user_id
                FROM user_roles ur JOIN roles r ON r.id=ur.role_id
                JOIN users u ON u.id=ur.user_id
                WHERE r.code='system_admin' AND u.is_active=1
                """, (org.springframework.jdbc.core.RowCallbackHandler) rs ->
                notifyUser(rs.getLong(1), title, message, "operation", entityType, entityId));
    }

    private void notifyUser(Long userId, String title, String message, String type, String entityType, Long entityId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setNotificationType(type);
        notification.setEntityType(entityType);
        notification.setEntityId(entityId);
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepo.save(notification);
    }

    private void markRoomFullIfNeeded(Bed bed) {
        if (bed.getRoom() == null || "maintenance".equals(bed.getRoom().getStatus())) return;
        boolean hasAvailableBeds = bedRepo.findByRoomId(bed.getRoomId()).stream()
                .anyMatch(candidate -> !candidate.getId().equals(bed.getId()) && "available".equals(candidate.getStatus()));
        if (!hasAvailableBeds) {
            bed.getRoom().setStatus("full");
            roomRepo.save(bed.getRoom());
        }
    }
}
