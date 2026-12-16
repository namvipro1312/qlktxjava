package com.qlktx.service;

import com.qlktx.dto.ViewModels.*;
import com.qlktx.entity.*;
import com.qlktx.repository.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final UserRoleRepository userRoleRepo;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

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
            AuditLogRepository auditRepo, UserRepository userRepo, RoleRepository roleRepo,
            UserRoleRepository userRoleRepo, PasswordEncoder passwordEncoder, JdbcTemplate jdbcTemplate) {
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
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.userRoleRepo = userRoleRepo;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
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

        Long studentId = vm.isStudent ? ensureStudent(user).getId() : null;
        Map<Long, BigDecimal[]> balances = invoiceBalancesMap();

        if (studentId != null) {
            vm.pendingRegistrations = (int) registrationRepo.countByStudentIdAndStatus(studentId, "pending");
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
                    sr.roommates = contractRepo.findByStatus("active").stream()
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
            int openRepairs = (int) repairRepo.countByStatusIn(List.of("submitted", "accepted", "in_progress"));
            BigDecimal sumOut = BigDecimal.ZERO;
            int unpaidCount = 0;
            for (BigDecimal[] vals : balances.values()) {
                sumOut = sumOut.add(vals[2]);
                if (vals[2].compareTo(BigDecimal.ZERO) > 0) unpaidCount++;
            }
            vm.outstanding = sumOut;
            vm.stations = List.of(
                    new StationViewModel("registrations", "Chờ duyệt", vm.pendingRegistrations, "red"),
                    new StationViewModel("contracts", "Hợp đồng", vm.activeContracts, "blue"),
                    new StationViewModel("repairs", "Sửa chữa", openRepairs, "amber"),
                    new StationViewModel("payments", "Công nợ", unpaidCount, "green")
            );

            registrationRepo.findAllByOrderBySubmittedAtDesc().stream()
                    .filter(r -> "pending".equals(r.getStatus())).limit(4)
                    .forEach(r -> vm.tasks.add(new DashboardTaskViewModel(
                            r.getStudent().getUser().getFullName(),
                            r.getRegistrationCode() + " · " + (r.getPreferredRoomType() != null ? r.getPreferredRoomType() : "Chưa chọn loại phòng"),
                            "Chờ duyệt",
                            "/Dormitory/Workspace?section=registrations")));

            repairRepo.findAllByOrderByReportedAtDesc().stream()
                    .filter(rp -> "submitted".equals(rp.getStatus()) || "accepted".equals(rp.getStatus())).limit(2)
                    .forEach(rp -> vm.tasks.add(new DashboardTaskViewModel(
                            rp.getTitle(),
                            rp.getRequestCode() + " · " + KtxUtil.statusText(rp.getPriority()),
                            KtxUtil.statusText(rp.getStatus()),
                            "/Dormitory/Workspace?section=repairs")));

            vm.tasks.add(new DashboardTaskViewModel(
                    "Đối soát hóa đơn",
                    "Số dư chưa thu " + KtxUtil.formatMoney(vm.outstanding) + " ₫",
                    vm.outstanding.compareTo(BigDecimal.ZERO) > 0 ? "Cần theo dõi" : "Đã cân đối",
                    "/Dormitory/Workspace?section=payments"));
        }

        vm.availableBeds = (int) bedRepo.countByStatus("available");
        return vm;
    }

    public Contract getContractForView(Long id, CustomUserPrincipal user) {
        Contract contract = contractRepo.findById(id)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy hợp đồng."));
        if (user.isStudent() && !contract.getStudent().getUserId().equals(user.getUserId())) {
            throw new AccessDeniedException("Bạn không có quyền xem hợp đồng này.");
        }
        return contract;
    }

    public Map<String, Object> getInvoiceForView(Long id, CustomUserPrincipal user) {
        Invoice inv = invoiceRepo.findById(id)
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy hóa đơn."));
        if (user.isStudent() && !inv.getContract().getStudent().getUserId().equals(user.getUserId())) {
            throw new AccessDeniedException("Bạn không có quyền xem hóa đơn này.");
        }
        List<InvoiceItem> items = invoiceItemRepo.findByInvoiceId(id);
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
        return map;
    }

    @Transactional
    public ModuleViewModel buildWorkspace(String section, String station, CustomUserPrincipal user) {
        boolean isStudent = user.isStudent();
        boolean isAdmin = !isStudent;
        if (isStudent && !Set.of("rooms", "registrations", "contracts", "services", "repairs",
                "rules", "payments", "deposits", "violations", "notifications").contains(section)) {
            throw new AccessDeniedException("Sinh viên không có quyền truy cập mục này.");
        }
        if ("users".equals(section) && !isAdmin) {
            throw new AccessDeniedException("Chỉ quản trị hệ thống mới có quyền truy cập.");
        }

        Long studentId = isStudent ? ensureStudent(user).getId() : null;
        ModuleViewModel model;

        switch (section) {
            case "rooms" -> model = buildRoomsSection(isAdmin);
            case "buildings" -> model = buildBuildingsSection();
            case "registrations" -> model = buildRegistrationsSection(studentId, isStudent, isAdmin);
            case "contracts" -> model = buildContractsSection(studentId, isStudent, isAdmin);
            case "services" -> model = buildServicesSection(studentId, isStudent, isAdmin);
            case "repairs" -> model = buildRepairsSection(studentId, isStudent, isAdmin);
            case "rules" -> model = buildRulesSection(studentId, isStudent, isAdmin);
            case "payments" -> model = buildPaymentsSection(studentId, isStudent, isAdmin);
            case "deposits" -> model = buildDepositsSection(studentId, isStudent, isAdmin);
            case "assets" -> model = buildAssetsSection();
            case "meters" -> model = buildMetersSection();
            case "utilities" -> model = buildUtilitiesSection();
            case "violations" -> model = buildViolationsSection(studentId, isStudent, isAdmin);
            case "notifications" -> model = buildNotificationsSection(user.getUserId(), isAdmin);
            case "reports" -> model = buildReportsSection();
            case "users" -> model = buildUsersSection();
            default -> throw new IllegalStateException("Mục không tồn tại.");
        }

        model.section = section;
        model.activeStation = station;
        return model;
    }

    private ModuleViewModel build(String section, String title, String desc, List<String> cols, List<ModuleRowViewModel> rows,
                                  String formTitle, String formHelp, List<FormFieldViewModel> fields) {
        ModuleViewModel m = new ModuleViewModel();
        m.section = section;
        m.title = title;
        m.description = desc;
        m.countLabel = rows.size() + " mục";
        m.columns = cols;
        m.rows = rows;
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

    private ModuleViewModel buildRoomsSection(boolean isAdmin) {
        List<Room> allRooms = roomRepo.findAllByOrderByBuildingIdAscFloorNumberAscRoomNumberAsc();
        for (Room r : allRooms) {
            if (!"maintenance".equals(r.getStatus())) {
                long avail = r.getBeds().stream().filter(b -> "available".equals(b.getStatus())).count();
                String auto = avail == 0 ? "full" : "available";
                if (!auto.equals(r.getStatus())) {
                    r.setStatus(auto);
                    roomRepo.save(r);
                }
            }
        }

        Map<Long, Contract> contractByBed = contractRepo.findByStatus("active").stream()
                .collect(Collectors.toMap(Contract::getBedId, c -> c, (a, b) -> a));

        Map<Building, List<Room>> byBuilding = allRooms.stream()
                .collect(Collectors.groupingBy(Room::getBuilding, LinkedHashMap::new, Collectors.toList()));

        List<RoomMatrixGroupViewModel> groups = new ArrayList<>();
        for (Map.Entry<Building, List<Room>> bg : byBuilding.entrySet()) {
            RoomMatrixGroupViewModel g = new RoomMatrixGroupViewModel();
            g.buildingName = bg.getKey().getName();
            g.buildingCode = bg.getKey().getCode();

            Map<Integer, List<Room>> byFloor = bg.getValue().stream()
                    .collect(Collectors.groupingBy(r -> r.getFloorNumber() != null ? r.getFloorNumber() : 1,
                            TreeMap::new, Collectors.toList()));

            for (Map.Entry<Integer, List<Room>> fg : byFloor.entrySet()) {
                FloorMatrixViewModel f = new FloorMatrixViewModel();
                f.floorNumber = fg.getKey();
                for (Room r : fg.getValue()) {
                    RoomCardViewModel rc = new RoomCardViewModel();
                    rc.id = r.getId();
                    rc.roomNumber = r.getRoomNumber();
                    rc.roomType = r.getRoomType() != null ? r.getRoomType() : "Tiêu chuẩn";
                    rc.capacity = r.getCapacity();
                    rc.availableBeds = (int) r.getBeds().stream().filter(b -> "available".equals(b.getStatus())).count();
                    rc.monthlyPrice = r.getMonthlyPrice();
                    rc.status = r.getStatus();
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
                        bc.position = (idx % 2 == 0) ? "Tầng 1 (Dưới)" : "Tầng 2 (Trên)";
                        bc.proximity = idx < 2 ? "Gần cửa sổ" : "Khu vực giữa";
                        Contract c = contractByBed.get(b.getId());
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

        List<FormFieldViewModel> fields = isAdmin ? List.of(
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
                isAdmin ? "Thêm phòng mới" : null,
                isAdmin ? "Mã phòng được gợi ý tự động (có thể bỏ trống để tự sinh theo tòa/tầng). Hệ thống tự sinh giường G01..Gnn." : null,
                fields);
        vm.roomGroups = groups;
        vm.countLabel = allRooms.size() + " phòng";
        return vm;
    }

    private ModuleViewModel buildBuildingsSection() {
        List<ModuleRowViewModel> rows = buildingRepo.findAllByOrderByCodeAsc().stream()
                .map(b -> row(b.getId(), List.of(b.getCode(), b.getName(), b.getAddress() != null ? b.getAddress() : "—"),
                        b.isActive() ? "Đang hoạt động" : "Ngưng",
                        List.of(new RowActionViewModel("Xóa", "building-delete", false))))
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

    private ModuleViewModel buildRegistrationsSection(Long studentId, boolean isStudent, boolean isAdmin) {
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
            item.studentName = r.getStudent().getUser().getFullName();
            item.studentCode = r.getStudent().getStudentCode();
            item.gender = "female".equals(r.getStudent().getGender()) ? "Nữ" : "Nam";
            item.faculty = r.getStudent().getFaculty() != null ? r.getStudent().getFaculty() : "—";
            item.phone = r.getStudent().getUser().getPhone() != null ? r.getStudent().getUser().getPhone() : "—";
            item.preferredBuildingName = r.getPreferredBuilding() != null ? r.getPreferredBuilding().getName() : "Mọi tòa";
            item.preferredRoomType = r.getPreferredRoomType() != null && !r.getPreferredRoomType().isBlank() ? r.getPreferredRoomType() : "Mọi loại";
            item.startDate = r.getRequestedStartDate();
            item.endDate = r.getRequestedEndDate();
            item.submittedAt = r.getSubmittedAt();
            item.status = r.getStatus();
            item.note = r.getNote();
            item.score = KtxUtil.calculatePriorityScore(r.getNote());
            item.priorityTag = KtxUtil.calculatePriorityTag(r.getNote());
            item.priorityType = KtxUtil.extractNoteField(r.getNote(), "[Ưu tiên:");
            item.proofUrl = KtxUtil.extractNoteField(r.getNote(), "[Minh chứng:");
            item.bedPositionPref = KtxUtil.extractNoteField(r.getNote(), "[Vị trí:");
            item.floorPref = KtxUtil.extractNoteField(r.getNote(), "[Tầng:");
            item.vehicleInfo = KtxUtil.extractNoteField(r.getNote(), "[Gửi xe:");
            item.emergencyContact = KtxUtil.extractNoteField(r.getNote(), "[Khẩn cấp:");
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
            bedRepo.findByStatus("available").stream()
                    .filter(b -> b.getRoom() != null && "available".equals(b.getRoom().getStatus()))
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
        buildingRepo.findAllByOrderByCodeAsc().forEach(b -> bOpts.add(new SelectOptionViewModel(b.getId().toString(), b.getName())));

        ModuleViewModel vm = build("registrations", "Đăng ký & Xét duyệt phòng",
                isStudent ? "Nộp đơn đăng ký ở KTX hoặc gửi đơn đề nghị đổi phòng" : "Thẩm định hồ sơ, chấm điểm ưu tiên và phân bổ giường",
                List.of(), List.of(),
                isStudent ? "Nộp đơn đăng ký phòng" : null,
                null,
                List.of(
                        new FormFieldViewModel("buildingId", "Tòa nhà mong muốn", "select", false, bOpts),
                        new FormFieldViewModel("roomType", "Loại phòng", "select", false, List.of(
                                new SelectOptionViewModel("4 người", "Phòng 4 người"),
                                new SelectOptionViewModel("6 người", "Phòng 6 người")
                        )),
                        new FormFieldViewModel("startDate", "Từ ngày", "date", true, null),
                        new FormFieldViewModel("endDate", "Đến ngày", "date", true, null),
                        new FormFieldViewModel("note", "Ghi chú / Nguyện vọng", "textarea", false, null)
                ));
        vm.registrationStats = stats;
        vm.registrations = items;
        vm.availableBedsList = availBeds;
        vm.countLabel = items.size() + " hồ sơ";

        if (isStudent && studentId != null) {
            Contract activeC = contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(studentId, "active").stream().findFirst().orElse(null);
            if (activeC != null && activeC.getBed() != null && activeC.getBed().getRoom() != null) {
                vm.canRequestRoomTransfer = true;
                vm.currentResidentInfo = activeC.getBed().getRoom().getBuilding().getName()
                        + " - P." + activeC.getBed().getRoom().getRoomNumber() + " (" + activeC.getBed().getBedNumber() + ")";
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

        List<ModuleRowViewModel> rows = new ArrayList<>();
        for (Contract c : contracts) {
            switch (c.getStatus()) {
                case "active" -> stats.activeCount++;
                case "draft" -> stats.draftCount++;
                case "expired", "terminated", "cancelled" -> stats.expiredCount++;
            }
            List<RowActionViewModel> actions = new ArrayList<>();
            actions.add(new RowActionViewModel("Xem hợp đồng", "view-contract", false));
            if (isStudent) {
                if ("draft".equals(c.getStatus()) && c.getSignedAt() == null) {
                    actions.add(new RowActionViewModel("Ký điện tử", "student-sign", true));
                }
                if ("draft".equals(c.getStatus())) {
                    actions.add(new RowActionViewModel("Nộp tiền cọc", "open-deposits", true));
                }
                if ("active".equals(c.getStatus()) && c.getOccupancyRecord() == null) {
                    actions.add(new RowActionViewModel("Xác nhận nhận phòng", "student-checkin", true));
                }
            } else {
                if ("draft".equals(c.getStatus())) {
                    actions.add(new RowActionViewModel("Kích hoạt HĐ", "sign", true));
                    actions.add(new RowActionViewModel("Hủy HĐ", "cancel-contract", false));
                }
                if ("active".equals(c.getStatus()) && c.getOccupancyRecord() == null) {
                    actions.add(new RowActionViewModel("Nhận phòng", "checkin", true));
                }
                if ("active".equals(c.getStatus())) {
                    actions.add(new RowActionViewModel("Trả phòng", "checkout", false));
                }
            }

            String roomInfo = c.getBed() != null && c.getBed().getRoom() != null
                    ? c.getBed().getRoom().getBuilding().getCode() + " · P." + c.getBed().getRoom().getRoomNumber() + " · " + c.getBed().getBedNumber()
                    : "—";
            rows.add(row(c.getId(), List.of(
                    c.getContractCode(),
                    c.getStudent().getUser().getFullName() + " (" + c.getStudent().getStudentCode() + ")",
                    roomInfo,
                    c.getStartDate() + " → " + c.getEndDate(),
                    KtxUtil.formatMoney(c.getMonthlyPrice()) + " ₫/tháng"
            ), KtxUtil.statusText(c.getStatus()), actions));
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
                        ? List.of(new RowActionViewModel("Hủy gói", "unsubscribe", false))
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
                            s.isActive() ? "Đang cung cấp" : "Tạm ngưng",
                            List.of(new RowActionViewModel("Xóa", "service-delete", false))))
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
                    d.getContract().getContractCode() + " - " + d.getContract().getStudent().getUser().getFullName(),
                    KtxUtil.statusText(d.getTransactionType()),
                    KtxUtil.formatMoney(d.getAmount()) + " ₫"
            ), KtxUtil.statusText(d.getStatus()), actions);
        }).toList();

        List<SelectOptionViewModel> draftContracts = isStudent ? contractRepo.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .filter(c -> "draft".equals(c.getStatus()) || "active".equals(c.getStatus()))
                .map(c -> new SelectOptionViewModel(c.getId().toString(), c.getContractCode() + " (" + KtxUtil.formatMoney(c.getDepositAmount()) + " ₫)"))
                .toList() : List.of();

        return build("deposits", "Tiền đặt cọc", "Quản lý ký quỹ và đối soát tiền cọc hợp đồng",
                List.of("Mã GD", "Hợp đồng / Sinh viên", "Loại", "Số tiền", "Trạng thái"), rows,
                isStudent && !draftContracts.isEmpty() ? "Tạo yêu cầu nộp tiền cọc" : null, null,
                isStudent && !draftContracts.isEmpty() ? List.of(
                        new FormFieldViewModel("contractId", "Hợp đồng cần nộp cọc", "select", true, draftContracts)
                ) : List.of());
    }

    private ModuleViewModel buildAssetsSection() {
        List<ModuleRowViewModel> rows = assetRepo.findAllByOrderByIdDesc().stream()
                .map(a -> row(a.getId(), List.of(
                        a.getAssetTag() != null ? a.getAssetTag() : "—",
                        a.getRoom().getRoomNumber(),
                        a.getName(),
                        String.valueOf(a.getQuantity())
                ), KtxUtil.statusText(a.getConditionStatus()),
                        List.of(
                                new RowActionViewModel("Kiểm kê", "asset-check", true),
                                new RowActionViewModel("Xóa", "asset-delete", false)
                        )))
                .toList();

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
                                new SelectOptionViewModel("damaged", "Hư hỏng")
                        ))
                ));
    }

    private ModuleViewModel buildMetersSection() {
        List<ModuleRowViewModel> rows = meterRepo.findAllByOrderByMeterCodeAsc().stream()
                .map(m -> row(m.getId(), List.of(
                        m.getMeterCode(),
                        m.getRoom().getRoomNumber(),
                        m.getService().getName()
                ), m.isActive() ? "Đang hoạt động" : "Tạm ngưng",
                        List.of(
                                new RowActionViewModel("Bật/Tắt", "meter-toggle", false),
                                new RowActionViewModel("Xóa", "meter-delete", false)
                        )))
                .toList();

        List<SelectOptionViewModel> rOpts = roomRepo.findAllByOrderByBuildingIdAscFloorNumberAscRoomNumberAsc().stream()
                .map(r -> new SelectOptionViewModel(r.getId().toString(), r.getRoomNumber())).toList();
        List<SelectOptionViewModel> sOpts = serviceRepo.findAllByOrderByNameAsc().stream()
                .filter(s -> s.isActive() && s.isMetered())
                .map(s -> new SelectOptionViewModel(s.getId().toString(), s.getName())).toList();

        return build("meters", "Đồng hồ Điện / Nước", "Quản lý công tơ đo lường theo phòng",
                List.of("Mã đồng hồ", "Phòng", "Dịch vụ", "Trạng thái"), rows,
                "Gắn đồng hồ mới", "Mã đồng hồ tự động tăng/giảm khi thêm hoặc xóa.",
                List.of(
                        new FormFieldViewModel("roomId", "Phòng", "select", true, rOpts),
                        new FormFieldViewModel("serviceId", "Dịch vụ đo", "select", true, sOpts),
                        new FormFieldViewModel("meterCode", "Mã đồng hồ (tự tăng)", "text", true, null, nextMeterCode()),
                        new FormFieldViewModel("installedAt", "Ngày lắp đặt", "date", false, null)
                ));
    }

    private ModuleViewModel buildUtilitiesSection() {
        List<ModuleRowViewModel> rows = readingRepo.findAllByOrderByReadingDateDesc().stream()
                .map(r -> row(r.getId(), List.of(
                        r.getMeter().getMeterCode() + " (P." + r.getMeter().getRoom().getRoomNumber() + ")",
                        r.getReadingDate().toString(),
                        r.getPreviousValue() + " → " + r.getCurrentValue(),
                        r.getConsumption() + " " + r.getMeter().getService().getUnit(),
                        KtxUtil.formatMoney(r.getTotalAmount()) + " ₫"
                ), "Đã ghi nhận", List.of()))
                .toList();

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
                        new FormFieldViewModel("note", "Ghi chú", "text", false, null)
                ));
    }

    private ModuleViewModel buildViolationsSection(Long studentId, boolean isStudent, boolean isAdmin) {
        List<StudentViolation> list = isStudent
                ? violationRepo.findByStudentIdOrderByOccurredAtDesc(studentId)
                : violationRepo.findAllByOrderByOccurredAtDesc();

        List<ModuleRowViewModel> rows = list.stream().map(v -> {
            List<RowActionViewModel> actions = new ArrayList<>();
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

        return build("violations", "Vi phạm & Kỷ luật", "Theo dõi biên bản vi phạm nội quy và mức phạt",
                List.of("Mã BB", "Sinh viên", "Nội dung", "Tiền phạt", "Trạng thái"), rows,
                isAdmin ? "Lập biên bản vi phạm" : null, null,
                isAdmin ? List.of(
                        new FormFieldViewModel("studentId", "Sinh viên", "select", true, stOpts),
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

        return build("notifications", "Thông báo", "Hộp thư thông báo hệ thống",
                List.of("Người nhận", "Tiêu đề", "Nội dung", "Thời gian", "Trạng thái"), rows,
                isAdmin ? "Gửi thông báo mới" : null, null,
                isAdmin ? List.of(
                        new FormFieldViewModel("userId", "Người nhận", "select", true, uOpts),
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

    private ModuleViewModel buildUsersSection() {
        List<ModuleRowViewModel> rows = userRepo.findAll().stream().map(u -> {
            String roleNames = u.getUserRoles().stream().map(ur -> ur.getRole().getName()).collect(Collectors.joining(", "));
            return row(u.getId(), List.of(
                    u.getUsername(),
                    u.getFullName(),
                    u.getEmail() != null ? u.getEmail() : "—",
                    roleNames.isEmpty() ? "Chưa gán" : roleNames
            ), u.isActive() ? "Hoạt động" : "Đã khóa",
                    List.of(
                            new RowActionViewModel(u.isActive() ? "Khóa" : "Mở khóa", "user-toggle", false),
                            new RowActionViewModel("Reset MK", "user-reset-pwd", false)
                    ));
        }).toList();

        List<SelectOptionViewModel> roleOpts = roleRepo.findAll().stream()
                .map(r -> new SelectOptionViewModel(r.getId().toString(), r.getName())).toList();

        ModuleViewModel vm = build("users", "Quản lý Tài khoản", "Quản trị người dùng và phân quyền hệ thống",
                List.of("Tên đăng nhập", "Họ tên", "Email", "Vai trò", "Trạng thái"), rows,
                "Tạo tài khoản mới", "Mật khẩu tối thiểu 12 ký tự, gồm chữ hoa và chữ số.",
                List.of(
                        new FormFieldViewModel("username", "Tên đăng nhập", "text", true, null),
                        new FormFieldViewModel("fullName", "Họ tên", "text", true, null),
                        new FormFieldViewModel("email", "Email", "email", false, null),
                        new FormFieldViewModel("password", "Mật khẩu", "password", true, null),
                        new FormFieldViewModel("roleId", "Vai trò", "select", true, roleOpts)
                ));
        vm.systemRoles = roleOpts;
        return vm;
    }

    @Transactional
    public String create(String section, Map<String, String> form, MultipartFile proofFile, CustomUserPrincipal user) {
        boolean isStudent = user.isStudent();
        boolean isAdmin = !isStudent;
        if (isStudent && !Set.of("registrations", "deposits", "services", "repairs").contains(section)) {
            throw new AccessDeniedException("Sinh viên không có quyền tạo dữ liệu ở mục này.");
        }

        switch (section) {
            case "registrations" -> {
                Student student = ensureStudent(user);
                String formType = form.getOrDefault("formType", "");
                Contract existingActive = contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(student.getId(), "active")
                        .stream().findFirst().orElse(null);

                boolean hasPending = registrationRepo.findByStudentIdOrderBySubmittedAtDesc(student.getId()).stream()
                        .anyMatch(r -> "pending".equals(r.getStatus()) || "needs_info".equals(r.getStatus()) || "waiting_list".equals(r.getStatus()));
                if (hasPending) {
                    throw new IllegalStateException("Bạn hiện đang có một hồ sơ đăng ký hoặc đề nghị đổi phòng đang chờ xử lý.");
                }
                if ("room_transfer".equals(formType)) {
                    if (existingActive == null) throw new IllegalStateException("Bạn chưa có hợp đồng lưu trú hợp lệ để đổi phòng.");
                } else {
                    if (existingActive != null) throw new IllegalStateException("Mỗi sinh viên chỉ được đăng ký 1 phòng. Nếu muốn chuyển, hãy gửi Đơn đề nghị đổi phòng.");
                }

                LocalDate start = "room_transfer".equals(formType) ? LocalDate.now() : LocalDate.parse(form.get("startDate"));
                LocalDate end = "room_transfer".equals(formType)
                        ? (existingActive != null ? existingActive.getEndDate() : LocalDate.now().plusMonths(6))
                        : LocalDate.parse(form.get("endDate"));
                if (!end.isAfter(start)) throw new IllegalStateException("Ngày kết thúc phải sau ngày bắt đầu.");

                String proofPath = "";
                if (proofFile != null && !proofFile.isEmpty()) {
                    try {
                        Path dir = Paths.get("src/main/resources/static/uploads/proofs");
                        Files.createDirectories(dir);
                        String fileName = "proof_" + student.getId() + "_" + System.currentTimeMillis() + ".bin";
                        Files.write(dir.resolve(fileName), proofFile.getBytes());
                        proofPath = "/uploads/proofs/" + fileName;
                    } catch (IOException ignored) {}
                }

                List<String> noteParts = new ArrayList<>();
                if ("room_transfer".equals(formType) && existingActive != null) {
                    noteParts.add("[Yêu cầu đổi phòng từ " + existingActive.getBed().getRoom().getBuilding().getName()
                            + " - P." + existingActive.getBed().getRoom().getRoomNumber() + " (" + existingActive.getBed().getBedNumber() + ")]");
                }
                addTag(noteParts, "Ưu tiên", form.get("priority"));
                addTag(noteParts, "Minh chứng", proofPath);
                addTag(noteParts, "Vị trí", form.get("bedPosition"));
                addTag(noteParts, "Tầng", form.get("floorPreference"));
                if ("yes".equals(form.get("parkingRegister"))) addTag(noteParts, "Gửi xe", form.get("vehiclePlate"));
                if (form.get("note") != null && !form.get("note").isBlank()) noteParts.add(form.get("note").trim());

                RoomRegistration reg = new RoomRegistration();
                reg.setRegistrationCode(("room_transfer".equals(formType) ? "DP-" : "DK-")
                        + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                        + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                reg.setStudentId(student.getId());
                if (form.get("buildingId") != null && !form.get("buildingId").isBlank()) {
                    reg.setPreferredBuildingId(Long.parseLong(form.get("buildingId")));
                }
                reg.setPreferredRoomType(form.get("roomType"));
                reg.setRequestedStartDate(start);
                reg.setRequestedEndDate(end);
                reg.setStatus("pending");
                reg.setNote(String.join(" · ", noteParts));
                registrationRepo.save(reg);
                return "Đã nộp hồ sơ thành công! Ban quản lý sẽ sớm xét duyệt.";
            }
            case "deposits" -> {
                Long contractId = Long.parseLong(form.get("contractId"));
                Contract c = contractRepo.findById(contractId).orElseThrow();
                if (!c.getStudent().getUserId().equals(user.getUserId())) throw new AccessDeniedException("Không hợp lệ.");
                BigDecimal collected = c.getDepositTransactions().stream()
                        .filter(d -> "completed".equals(d.getStatus()))
                        .map(d -> "collected".equals(d.getTransactionType()) ? d.getAmount() : d.getAmount().negate())
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal remaining = c.getDepositAmount().subtract(collected);
                if (remaining.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalStateException("Khoản cọc đã được đối soát đủ.");
                DepositTransaction req = new DepositTransaction();
                req.setContractId(c.getId());
                req.setTransactionCode("DC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                req.setTransactionType("collected");
                req.setAmount(remaining);
                req.setMethod("bank_transfer");
                req.setStatus("pending");
                req.setReason("Yêu cầu nộp tiền cọc; chờ đối chiếu giao dịch thực nhận.");
                depositRepo.save(req);
                return "Đã tạo yêu cầu nộp cọc. Hợp đồng sẽ được kích hoạt sau khi kế toán xác nhận.";
            }
            case "services" -> {
                if (isStudent) {
                    Student s = ensureStudent(user);
                    Contract c = activeStudentContract(s.getId());
                    Long serviceId = Long.parseLong(form.get("serviceId"));
                    ServiceEntity svc = serviceRepo.findById(serviceId).orElseThrow();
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
                    ServiceEntity s = new ServiceEntity();
                    s.setCode(form.get("code").trim());
                    s.setName(form.get("name").trim());
                    s.setUnit(form.get("unit").trim());
                    s.setUnitPrice(new BigDecimal(form.get("price")));
                    s.setMetered("true".equals(form.get("metered")));
                    s.setActive(true);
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
                Building b = new Building();
                b.setCode(form.get("code").trim());
                b.setName(form.get("name").trim());
                b.setAddress(form.get("address"));
                b.setDescription(form.get("description"));
                buildingRepo.save(b);
            }
            case "rooms" -> {
                int cap = Integer.parseInt(form.get("capacity"));
                if (cap < 1 || cap > 16) throw new IllegalStateException("Sức chứa cần từ 1 đến 16 giường.");
                Long bldgId = Long.parseLong(form.get("buildingId"));
                int floor = Integer.parseInt(form.get("floor"));
                String roomNum = form.get("roomNumber") != null ? form.get("roomNumber").trim() : "";
                if (roomNum.isBlank()) {
                    roomNum = nextRoomNumberFor(bldgId, floor);
                }
                Room r = new Room();
                r.setBuildingId(bldgId);
                r.setRoomNumber(roomNum);
                r.setFloorNumber(floor);
                r.setRoomType(form.get("roomType").trim());
                r.setCapacity(cap);
                r.setMonthlyPrice(new BigDecimal(form.get("price")));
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
            case "rules" -> {
                DormitoryRule rule = new DormitoryRule();
                rule.setTitle(form.get("title").trim());
                rule.setVersion(form.get("version").trim());
                rule.setEffectiveFrom(LocalDate.parse(form.get("effectiveFrom")));
                rule.setContent(form.get("content").trim());
                rule.setCreatedByUserId(user.getUserId());
                ruleRepo.save(rule);
            }
            case "payments" -> {
                Long contractId = Long.parseLong(form.get("contractId"));
                LocalDate ps = LocalDate.parse(form.get("periodStart"));
                LocalDate pe = LocalDate.parse(form.get("periodEnd"));
                if (!pe.isAfter(ps)) throw new IllegalStateException("Kỳ đến phải sau kỳ bắt đầu.");
                Contract c = contractRepo.findById(contractId).orElseThrow();
                Invoice inv = new Invoice();
                inv.setInvoiceCode("HD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                        + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                inv.setContractId(contractId);
                inv.setPeriodStart(ps);
                inv.setPeriodEnd(pe);
                inv.setDueDate(LocalDate.parse(form.get("dueDate")));
                inv.setStatus("issued");
                inv.setNote("Tiền lưu trú và dịch vụ");
                inv = invoiceRepo.save(inv);

                long months = Math.max(1, ChronoUnit.MONTHS.between(ps.withDayOfMonth(1), pe.withDayOfMonth(1)));
                InvoiceItem item = new InvoiceItem();
                item.setInvoiceId(inv.getId());
                item.setItemType("room_rent");
                item.setDescription("Phí lưu trú");
                item.setQuantity(BigDecimal.valueOf(months));
                item.setUnitPrice(c.getMonthlyPrice());
                item.setAmount(c.getMonthlyPrice().multiply(BigDecimal.valueOf(months)));
                invoiceItemRepo.save(item);
            }
            case "users" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                String pwd = form.get("password");
                if (pwd == null || pwd.length() < 12 || pwd.chars().noneMatch(Character::isUpperCase)
                        || pwd.chars().noneMatch(Character::isDigit)) {
                    throw new IllegalStateException("Mật khẩu cần ít nhất 12 ký tự, gồm chữ in hoa và chữ số.");
                }
                User u = new User();
                u.setUsername(form.get("username").trim());
                u.setFullName(form.get("fullName").trim());
                u.setEmail(form.get("email") != null && !form.get("email").isBlank() ? form.get("email").trim() : null);
                u.setPasswordHash(passwordEncoder.encode(pwd));
                u.setActive(true);
                u = userRepo.save(u);

                Long roleId = Long.parseLong(form.get("roleId"));
                Role role = roleRepo.findById(roleId).orElseThrow();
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
                RoomAsset a = new RoomAsset();
                a.setRoomId(Long.parseLong(form.get("roomId")));
                a.setAssetTypeId(Long.parseLong(form.get("assetTypeId")));
                a.setAssetTag(form.get("assetTag") != null && !form.get("assetTag").isBlank() ? form.get("assetTag").trim() : null);
                a.setName(form.get("name").trim());
                a.setQuantity(Integer.parseInt(form.get("quantity")));
                a.setConditionStatus(form.get("condition"));
                a.setLastCheckedAt(LocalDateTime.now());
                assetRepo.save(a);
            }
            case "meters" -> {
                UtilityMeter m = new UtilityMeter();
                m.setRoomId(Long.parseLong(form.get("roomId")));
                m.setServiceId(Long.parseLong(form.get("serviceId")));
                m.setMeterCode(form.get("meterCode").trim());
                if (form.get("installedAt") != null && !form.get("installedAt").isBlank()) {
                    m.setInstalledAt(LocalDate.parse(form.get("installedAt")));
                }
                meterRepo.save(m);
            }
            case "utilities" -> {
                Long meterId = Long.parseLong(form.get("meterId"));
                UtilityMeter meter = meterRepo.findById(meterId).orElseThrow();
                LocalDate readingDate = LocalDate.parse(form.get("readingDate"));
                UtilityReading prev = readingRepo.findTopByMeterIdOrderByReadingDateDesc(meterId).orElse(null);
                if (prev != null && !readingDate.isAfter(prev.getReadingDate())) {
                    throw new IllegalStateException("Ngày ghi chỉ số phải sau lần ghi gần nhất.");
                }
                BigDecimal curVal = new BigDecimal(form.get("currentValue"));
                BigDecimal prevVal = prev != null ? prev.getPreviousValue() : BigDecimal.ZERO;
                if (prev != null) prevVal = prev.getCurrentValue();
                if (curVal.compareTo(prevVal) < 0) {
                    throw new IllegalStateException("Chỉ số mới không được nhỏ hơn chỉ số trước.");
                }
                BigDecimal consumption = curVal.subtract(prevVal);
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

                List<Contract> roomContracts = contractRepo.findByStatus("active").stream()
                        .filter(c -> c.getBed().getRoomId().equals(meter.getRoomId())).toList();
                LocalDate pStart = prev != null ? prev.getReadingDate() : readingDate.minusDays(1);
                if (!pStart.isBefore(readingDate)) pStart = readingDate.minusDays(1);
                for (int i = 0; i < roomContracts.size(); i++) {
                    Contract c = roomContracts.get(i);
                    BigDecimal share = consumption.divide(BigDecimal.valueOf(roomContracts.size()), 3, RoundingMode.HALF_UP);
                    ServiceUsage su = new ServiceUsage();
                    su.setServiceId(meter.getServiceId());
                    su.setContractId(c.getId());
                    su.setPeriodStart(pStart);
                    su.setPeriodEnd(readingDate);
                    su.setQuantity(share);
                    su.setUnitPrice(meter.getService().getUnitPrice());
                    su.setRecordedByUserId(user.getUserId());
                    su.setNote("Đồng hồ " + meter.getMeterCode());
                    usageRepo.save(su);
                }
                return "Đã ghi chỉ số và phân bổ sử dụng cho phòng.";
            }
            case "violations" -> {
                Long stId = Long.parseLong(form.get("studentId"));
                BigDecimal fine = new BigDecimal(form.get("fineAmount"));
                StudentViolation v = new StudentViolation();
                v.setStudentId(stId);
                contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(stId, "active").stream().findFirst()
                        .ifPresent(c -> v.setContractId(c.getId()));
                v.setRecordedByUserId(user.getUserId());
                v.setViolationCode("VP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                v.setTitle(form.get("title").trim());
                v.setDescription(form.get("description"));
                v.setOccurredAt(LocalDate.parse(form.get("occurredAt")).atStartOfDay());
                v.setFineAmount(fine);
                v.setStatus("recorded");
                violationRepo.save(v);
            }
            case "notifications" -> {
                Notification n = new Notification();
                n.setUserId(Long.parseLong(form.get("userId")));
                n.setTitle(form.get("title").trim());
                n.setMessage(form.get("message").trim());
                n.setNotificationType(form.getOrDefault("notificationType", "general"));
                notificationRepo.save(n);
            }
            default -> throw new IllegalStateException("Mục này chưa hỗ trợ tạo bản ghi.");
        }
        return "Đã lưu thay đổi thành công.";
    }

    @Transactional
    public String process(String section, Long id, String operation, Map<String, String> form, CustomUserPrincipal user) {
        boolean isStudent = user.isStudent();
        boolean isAdmin = !isStudent;

        switch (operation) {
            case "approve" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                RoomRegistration reg = registrationRepo.findById(id).orElseThrow();
                if (!"pending".equals(reg.getStatus())) {
                    throw new IllegalStateException("Chỉ được duyệt hồ sơ đang ở trạng thái chờ thẩm định (pending).");
                }
                Bed freeBed = null;
                if (form.get("bedId") != null && !form.get("bedId").isBlank()) {
                    long bedId = Long.parseLong(form.get("bedId"));
                    freeBed = bedRepo.findById(bedId)
                            .filter(b -> "available".equals(b.getStatus()) && "available".equals(b.getRoom().getStatus()))
                            .orElseThrow(() -> new IllegalStateException("Giường chỉ định không còn trống."));
                } else {
                    freeBed = bedRepo.findByStatus("available").stream()
                            .filter(b -> b.getRoom() != null && "available".equals(b.getRoom().getStatus()))
                            .filter(b -> reg.getPreferredBuildingId() == null || reg.getPreferredBuildingId().equals(b.getRoom().getBuildingId()))
                            .findFirst()
                            .orElseGet(() -> bedRepo.findByStatus("available").stream()
                                    .filter(b -> b.getRoom() != null && "available".equals(b.getRoom().getStatus()))
                                    .findFirst().orElse(null));
                }
                if (freeBed == null) throw new IllegalStateException("Hiện không còn giường trống khả dụng.");

                boolean isTransfer = reg.getNote() != null && reg.getNote().contains("[Yêu cầu đổi phòng");
                if (isTransfer) {
                    Contract existing = contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(reg.getStudentId(), "active")
                            .stream().findFirst().orElse(null);
                    if (existing != null) {
                        Bed oldBed = existing.getBed();
                        oldBed.setStatus("available");
                        bedRepo.save(oldBed);
                        freeBed.setStatus("occupied");
                        bedRepo.save(freeBed);
                        existing.setBedId(freeBed.getId());
                        existing.setMonthlyPrice(freeBed.getRoom().getMonthlyPrice());
                        contractRepo.save(existing);
                        reg.setStatus("contracted");
                        registrationRepo.save(reg);
                        return "Đã duyệt đổi phòng sang " + freeBed.getRoom().getRoomNumber() + " - " + freeBed.getBedNumber();
                    }
                }

                freeBed.setStatus("occupied");
                bedRepo.save(freeBed);

                Contract c = new Contract();
                c.setContractCode("HD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                        + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                c.setRegistrationId(reg.getId());
                c.setStudentId(reg.getStudentId());
                c.setBedId(freeBed.getId());
                c.setCreatedByUserId(user.getUserId());
                c.setStartDate(reg.getRequestedStartDate());
                c.setEndDate(reg.getRequestedEndDate());
                c.setMonthlyPrice(freeBed.getRoom().getMonthlyPrice());
                c.setDepositAmount(freeBed.getRoom().getMonthlyPrice());
                c.setStatus("draft");
                c.setTerms("Hợp đồng nháp được tạo tự động khi duyệt đăng ký.");
                contractRepo.save(c);

                reg.setStatus("contracted");
                registrationRepo.save(reg);

                RegistrationReview rv = new RegistrationReview();
                rv.setRegistrationId(reg.getId());
                rv.setReviewerUserId(user.getUserId());
                rv.setDecision("approved");
                rv.setComment("Đã phân bổ " + freeBed.getRoom().getRoomNumber() + " - " + freeBed.getBedNumber());
                reviewRepo.save(rv);
                return "Đã duyệt hồ sơ và tạo hợp đồng nháp " + c.getContractCode();
            }
            case "reject" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                RoomRegistration reg = registrationRepo.findById(id).orElseThrow();
                if (!"pending".equals(reg.getStatus())) {
                    throw new IllegalStateException("Chỉ được từ chối hồ sơ đang chờ thẩm định (pending).");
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
            case "registration-cancel" -> {
                RoomRegistration reg = registrationRepo.findById(id).orElseThrow();
                if (!reg.getStudent().getUserId().equals(user.getUserId())) throw new AccessDeniedException("Không có quyền.");
                if (!"pending".equals(reg.getStatus())) {
                    throw new IllegalStateException("Chỉ được hủy hồ sơ đang ở trạng thái chờ thẩm định.");
                }
                reg.setStatus("cancelled");
                registrationRepo.save(reg);
            }
            case "student-sign" -> {
                Contract c = contractRepo.findById(id).orElseThrow();
                if (!c.getStudent().getUserId().equals(user.getUserId())) throw new AccessDeniedException("Không có quyền.");
                if (!"draft".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được ký điện tử đối với hợp đồng nháp (draft).");
                }
                c.setSignedAt(LocalDateTime.now());
                c.setTerms("Sinh viên đã ký điện tử cam kết thực hiện đầy đủ nội quy KTX.");
                contractRepo.save(c);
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
                c.setStatus("active");
                c.setSignedAt(LocalDateTime.now());
                contractRepo.save(c);
            }
            case "cancel-contract" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Contract c = contractRepo.findById(id).orElseThrow();
                if (!"draft".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được hủy hợp đồng nháp (draft). Hợp đồng đang hiệu lực cần thực hiện Trả phòng.");
                }
                c.setStatus("cancelled");
                Bed b = c.getBed();
                b.setStatus("available");
                bedRepo.save(b);
                contractRepo.save(c);
            }
            case "checkin", "student-checkin" -> {
                Contract c = contractRepo.findById(id).orElseThrow();
                if (isStudent && !c.getStudent().getUserId().equals(user.getUserId())) {
                    throw new AccessDeniedException("Không có quyền.");
                }
                if (!"active".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được nhận phòng khi hợp đồng đã được kích hoạt (active).");
                }
                if (occupancyRepo.findByContractId(id).isEmpty()) {
                    OccupancyRecord occ = new OccupancyRecord();
                    occ.setContractId(id);
                    occ.setCheckedInAt(LocalDateTime.now());
                    occ.setCheckedInByUserId(user.getUserId());
                    occ.setCheckinNote("Đã bàn giao giường và tài sản phòng.");
                    occ.setExpectedCheckoutDate(c.getEndDate());
                    occupancyRepo.save(occ);
                }
            }
            case "checkout" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Contract c = contractRepo.findById(id).orElseThrow();
                if (!"active".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được trả phòng đối với hợp đồng đang hiệu lực (active).");
                }
                occupancyRepo.findByContractId(id).ifPresent(occ -> {
                    occ.setCheckedOutAt(LocalDateTime.now());
                    occ.setCheckedOutByUserId(user.getUserId());
                    occupancyRepo.save(occ);
                });
                c.setStatus("expired");
                contractRepo.save(c);
                Bed b = c.getBed();
                b.setStatus("available");
                bedRepo.save(b);
            }
            case "room-maintenance", "room-close", "room-open" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Room r = roomRepo.findById(id).orElseThrow();
                if ("room-maintenance".equals(operation)) r.setStatus("maintenance");
                else if ("room-close".equals(operation)) r.setStatus("full");
                else {
                    long avail = r.getBeds().stream().filter(b -> "available".equals(b.getStatus())).count();
                    r.setStatus(avail == 0 ? "full" : "available");
                }
                roomRepo.save(r);
            }
            case "repair-accept", "repair-progress", "repair-complete", "repair-reject" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                RepairRequest rp = repairRepo.findById(id).orElseThrow();
                String cur = rp.getStatus();
                if (("repair-accept".equals(operation) || "repair-reject".equals(operation)) && !"submitted".equals(cur)) {
                    throw new IllegalStateException("Chỉ được tiếp nhận hoặc từ chối phiếu sửa chữa đang ở trạng thái mới gửi (submitted).");
                }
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
                upd.setComment("Cập nhật từ màn hình quản lý.");
                repairUpdateRepo.save(upd);
                rp.setStatus(next);
                if ("completed".equals(next)) {
                    rp.setCompletedAt(LocalDateTime.now());
                    rp.setResolutionNote("Đã hoàn tất xử lý.");
                }
                repairRepo.save(rp);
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
                boolean alreadyPending = paymentRepo.findByInvoiceId(id).stream().anyMatch(x -> "pending".equals(x.getStatus()));
                if (alreadyPending) {
                    throw new IllegalStateException("Hóa đơn này đã có giao dịch đang chờ kế toán xác nhận.");
                }
                BigDecimal bal = invoiceBalancesMap().getOrDefault(id, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO})[2];
                if (bal.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalStateException("Hóa đơn đã được thanh toán đủ.");
                Payment p = new Payment();
                p.setPaymentCode("TT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                p.setInvoiceId(id);
                p.setAmount(bal);
                p.setMethod("bank_transfer");
                p.setStatus("pending");
                p.setNote("Yêu cầu chờ kế toán xác nhận giao dịch.");
                paymentRepo.save(p);
            }
            case "payment-confirm" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Payment p = paymentRepo.findByInvoiceId(id).stream()
                        .filter(x -> "pending".equals(x.getStatus())).findFirst()
                        .orElseThrow(() -> new IllegalStateException("Không tìm thấy giao dịch chờ xác nhận."));
                p.setStatus("completed");
                p.setReceivedByUserId(user.getUserId());
                p.setPaidAt(LocalDateTime.now());
                p.setTransactionReference("COUNTER-" + System.currentTimeMillis());
                paymentRepo.save(p);
                Invoice inv = invoiceRepo.findById(id).orElseThrow();
                BigDecimal[] bal = invoiceBalancesMap().getOrDefault(id, new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
                if (bal[2].subtract(p.getAmount()).compareTo(BigDecimal.ZERO) <= 0) {
                    inv.setStatus("paid");
                } else {
                    inv.setStatus("partially_paid");
                }
                invoiceRepo.save(inv);
            }
            case "deposit-confirm" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                DepositTransaction d = depositRepo.findById(id).orElseThrow();
                if (!"pending".equals(d.getStatus())) {
                    throw new IllegalStateException("Chỉ được xác nhận giao dịch tiền cọc đang chờ xử lý (pending).");
                }
                d.setStatus("completed");
                d.setHandledByUserId(user.getUserId());
                d.setReason("Đã đối chiếu với giao dịch thực nhận.");
                depositRepo.save(d);
            }
            case "user-toggle" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                User u = userRepo.findById(id).orElseThrow();
                if (!u.getId().equals(user.getUserId())) {
                    u.setActive(!u.isActive());
                    userRepo.save(u);
                }
            }
            case "user-reset-pwd" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                User u = userRepo.findById(id).orElseThrow();
                u.setPasswordHash(passwordEncoder.encode("Demo@123"));
                userRepo.save(u);
                return "Đã đặt lại mật khẩu về Demo@123.";
            }
            case "asset-check" -> {
                RoomAsset a = assetRepo.findById(id).orElseThrow();
                a.setLastCheckedAt(LocalDateTime.now());
                assetRepo.save(a);
            }
            case "meter-toggle" -> {
                UtilityMeter m = meterRepo.findById(id).orElseThrow();
                m.setActive(!m.isActive());
                meterRepo.save(m);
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
            case "violation-resolve" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                StudentViolation v = violationRepo.findById(id).orElseThrow();
                if (!Set.of("recorded", "under_review", "appealed").contains(v.getStatus())) {
                    throw new IllegalStateException("Biên bản này đã được đóng hoặc hủy trước đó.");
                }
                v.setStatus("resolved");
                v.setResolvedAt(LocalDateTime.now());
                v.setResolutionNote("Đã xử lý bởi ban quản lý.");
                violationRepo.save(v);
            }
            case "violation-invoice" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                StudentViolation v = violationRepo.findById(id).orElseThrow();
                if (v.getFineAmount().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalStateException("Biên bản không có tiền phạt.");
                }
                if (violationInvoiceRepo.findById(id).isPresent()) {
                    throw new IllegalStateException("Khoản phạt đã được đưa vào hóa đơn.");
                }
                Contract targetContract = v.getContractId() != null
                        ? contractRepo.findById(v.getContractId()).orElse(null)
                        : contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(v.getStudentId(), "active").stream().findFirst().orElse(null);
                if (targetContract == null) {
                    throw new IllegalStateException("Sinh viên chưa có hợp đồng hoạt động để gắn hóa đơn.");
                }
                LocalDate ps = LocalDate.now().withDayOfMonth(1);
                LocalDate pe = ps.plusMonths(1);
                Invoice inv = invoiceRepo.findByContractIdOrderByIssuedAtDesc(targetContract.getId()).stream()
                        .filter(i -> ps.equals(i.getPeriodStart()) && pe.equals(i.getPeriodEnd()))
                        .findFirst()
                        .orElseGet(() -> {
                            Invoice ni = new Invoice();
                            ni.setInvoiceCode("HD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                                    + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
                            ni.setContractId(targetContract.getId());
                            ni.setPeriodStart(ps);
                            ni.setPeriodEnd(pe);
                            ni.setDueDate(pe.plusDays(10));
                            ni.setStatus("issued");
                            ni.setNote("Phí lưu trú và khoản phát sinh");
                            return invoiceRepo.save(ni);
                        });
                if ("paid".equals(inv.getStatus()) || "void".equals(inv.getStatus())) {
                    throw new IllegalStateException("Hóa đơn kỳ hiện tại đã khóa.");
                }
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
                return "Đã đưa khoản phạt vào hóa đơn " + inv.getInvoiceCode();
            }
            case "room-edit" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Room r = roomRepo.findById(id).orElseThrow();
                if (form.get("price") != null && !form.get("price").isBlank()) {
                    BigDecimal newPrice = new BigDecimal(form.get("price"));
                    if (newPrice.compareTo(BigDecimal.ZERO) > 0) r.setMonthlyPrice(newPrice);
                }
                if (form.get("roomType") != null && !form.get("roomType").isBlank()) {
                    r.setRoomType(form.get("roomType").trim());
                }
                if (form.get("capacity") != null && !form.get("capacity").isBlank()) {
                    int newCap = Integer.parseInt(form.get("capacity"));
                    if (newCap >= 1 && newCap <= 16 && newCap != r.getCapacity()) {
                        if (newCap > r.getCapacity()) {
                            for (int b = r.getCapacity() + 1; b <= newCap; b++) {
                                Bed nb = new Bed();
                                nb.setRoomId(r.getId());
                                nb.setBedNumber(String.format("G%02d", b));
                                nb.setStatus("available");
                                bedRepo.save(nb);
                            }
                        } else {
                            List<Bed> toRemove = r.getBeds().stream()
                                    .sorted(Comparator.comparing(Bed::getBedNumber).reversed())
                                    .limit(r.getCapacity() - newCap).toList();
                            for (Bed b : toRemove) {
                                if ("occupied".equals(b.getStatus())) {
                                    throw new IllegalStateException("Không thể giảm sức chứa vì giường " + b.getBedNumber() + " đang có người ở.");
                                }
                                bedRepo.delete(b);
                            }
                        }
                        r.setCapacity(newCap);
                    }
                }
                r.setUpdatedAt(LocalDateTime.now());
                roomRepo.save(r);
                return "Đã cập nhật thông tin phòng " + r.getRoomNumber();
            }
            case "contract-amend" -> {
                if (!isAdmin) throw new AccessDeniedException("Không có quyền.");
                Contract c = contractRepo.findById(id).orElseThrow();
                if (!"active".equals(c.getStatus())) {
                    throw new IllegalStateException("Chỉ được gia hạn hợp đồng đang hiệu lực (active).");
                }
                LocalDate newEnd = LocalDate.parse(form.get("newEndDate"));
                if (!newEnd.isAfter(c.getEndDate())) {
                    throw new IllegalStateException("Ngày kết thúc mới phải sau ngày kết thúc hiện tại.");
                }
                LocalDate oldEnd = c.getEndDate();
                c.setEndDate(newEnd);
                contractRepo.save(c);

                ContractAmendment amend = new ContractAmendment();
                amend.setContractId(c.getId());
                amend.setAmendmentCode("PL-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                        + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
                amend.setAmendmentType("renewal");
                amend.setOldValues("{\"endDate\":\"" + oldEnd + "\"}");
                amend.setNewValues("{\"endDate\":\"" + newEnd + "\"}");
                amend.setReason(form.getOrDefault("reason", "Gia hạn thời gian lưu trú"));
                amend.setEffectiveDate(LocalDate.now());
                amend.setCreatedByUserId(user.getUserId());
                amend.setSignedAt(LocalDateTime.now());
                amendmentRepo.save(amend);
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

    private String nextServiceCode() {
        Set<String> existing = serviceRepo.findAll().stream()
                .map(s -> s.getCode().trim().toUpperCase()).collect(Collectors.toSet());
        for (int i = 1; i <= 999; i++) {
            String candidate = String.format("DV%02d", i);
            if (!existing.contains(candidate)) return candidate;
        }
        return "DV" + (existing.size() + 1);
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
}
