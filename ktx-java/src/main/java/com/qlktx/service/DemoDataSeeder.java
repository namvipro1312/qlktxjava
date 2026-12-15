package com.qlktx.service;

import com.qlktx.entity.*;
import com.qlktx.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "qlktx.seed-demo", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final UserRoleRepository userRoleRepo;
    private final StudentRepository studentRepo;
    private final AssetTypeRepository assetTypeRepo;
    private final BuildingRepository buildingRepo;
    private final RoomRepository roomRepo;
    private final BedRepository bedRepo;
    private final ServiceRepository serviceRepo;
    private final DormitoryRuleRepository ruleRepo;
    private final RoomRegistrationRepository registrationRepo;
    private final ContractRepository contractRepo;
    private final ServiceSubscriptionRepository subscriptionRepo;
    private final RepairRequestRepository repairRepo;
    private final RuleAcknowledgementRepository ackRepo;
    private final InvoiceRepository invoiceRepo;
    private final InvoiceItemRepository invoiceItemRepo;
    private final PaymentRepository paymentRepo;
    private final DepositTransactionRepository depositRepo;
    private final StudentViolationRepository violationRepo;
    private final NotificationRepository notificationRepo;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(RoleRepository roleRepo, UserRepository userRepo, UserRoleRepository userRoleRepo,
                          StudentRepository studentRepo, AssetTypeRepository assetTypeRepo,
                          BuildingRepository buildingRepo, RoomRepository roomRepo, BedRepository bedRepo,
                          ServiceRepository serviceRepo, DormitoryRuleRepository ruleRepo,
                          RoomRegistrationRepository registrationRepo, ContractRepository contractRepo,
                          ServiceSubscriptionRepository subscriptionRepo, RepairRequestRepository repairRepo,
                          RuleAcknowledgementRepository ackRepo, InvoiceRepository invoiceRepo,
                          InvoiceItemRepository invoiceItemRepo, PaymentRepository paymentRepo,
                          DepositTransactionRepository depositRepo, StudentViolationRepository violationRepo,
                          NotificationRepository notificationRepo, PasswordEncoder passwordEncoder) {
        this.roleRepo = roleRepo;
        this.userRepo = userRepo;
        this.userRoleRepo = userRoleRepo;
        this.studentRepo = studentRepo;
        this.assetTypeRepo = assetTypeRepo;
        this.buildingRepo = buildingRepo;
        this.roomRepo = roomRepo;
        this.bedRepo = bedRepo;
        this.serviceRepo = serviceRepo;
        this.ruleRepo = ruleRepo;
        this.registrationRepo = registrationRepo;
        this.contractRepo = contractRepo;
        this.subscriptionRepo = subscriptionRepo;
        this.repairRepo = repairRepo;
        this.ackRepo = ackRepo;
        this.invoiceRepo = invoiceRepo;
        this.invoiceItemRepo = invoiceItemRepo;
        this.paymentRepo = paymentRepo;
        this.depositRepo = depositRepo;
        this.violationRepo = violationRepo;
        this.notificationRepo = notificationRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        try {
            seed();
        } catch (Exception ex) {
            log.warn("Khong the seed du lieu demo (hay kiem tra ket noi MySQL & da chay database/schema_mysql.sql): {}", ex.getMessage());
        }
    }

    private record StudentSeed(String username, String fullName, String gender, String faculty, int courseYear, String phone) {}

    @Transactional
    public void seed() {
        ensureRole("system_admin", "Quản trị hệ thống");
        ensureRole("student", "Sinh viên");

        User admin = ensureUser("admin", "admin@qlktx.local", "Quản trị viên KTX", "Demo@123", "system_admin", "male", null, null, "0901000001");

        List<StudentSeed> studentSeeds = List.of(
                new StudentSeed("sv001", "Nguyễn Minh Anh", "male", "Công nghệ thông tin", 2, "0912345001"),
                new StudentSeed("sv002", "Trần Văn Bình", "male", "Kỹ thuật phần mềm", 1, "0912345002"),
                new StudentSeed("sv003", "Lê Thị Thu Thảo", "female", "Kế toán - Kiểm toán", 2, "0912345003"),
                new StudentSeed("sv004", "Phạm Hoàng Nam", "male", "Công nghệ thông tin", 3, "0912345004"),
                new StudentSeed("sv005", "Hoàng Đức Mạnh", "male", "Điện tử viễn thông", 2, "0912345005"),
                new StudentSeed("sv006", "Vũ Thị Ngọc Lan", "female", "Ngôn ngữ Anh", 3, "0912345006"),
                new StudentSeed("sv007", "Đặng Quốc Khánh", "male", "Kỹ thuật xây dựng", 4, "0912345007"),
                new StudentSeed("sv008", "Bùi Thị Mai Hương", "female", "Quản trị kinh doanh", 2, "0912345008"),
                new StudentSeed("sv009", "Đỗ Gia Huy", "male", "Khoa học máy tính", 1, "0912345009"),
                new StudentSeed("sv010", "Ngô Thị Thanh Trúc", "female", "Sư phạm Toán học", 3, "0912345010"),
                new StudentSeed("sv011", "Trịnh Công Sơn", "male", "Luật kinh tế", 2, "0912345011"),
                new StudentSeed("sv012", "Lý Thị Hải Yến", "female", "Tài chính ngân hàng", 1, "0912345012"),
                new StudentSeed("sv013", "Phan Văn Toàn", "male", "Công nghệ ô tô", 1, "0912345013"),
                new StudentSeed("sv014", "Mai Thị Phương Linh", "female", "Kỹ thuật phần mềm", 1, "0912345014"),
                new StudentSeed("sv015", "Hồ Quang Hiếu", "male", "Công nghệ thông tin", 2, "0912345015")
        );

        Map<String, User> userMap = new LinkedHashMap<>();
        for (StudentSeed s : studentSeeds) {
            User u = ensureUser(s.username(), s.username() + "@qlktx.local", s.fullName(), "Demo@123",
                    "student", s.gender(), s.faculty(), s.courseYear(), s.phone());
            userMap.put(s.username(), u);
        }

        if (assetTypeRepo.count() == 0) {
            saveAssetType("BED", "Giường và nệm", "Tài sản phục vụ lưu trú");
            saveAssetType("FURN", "Nội thất", "Bàn ghế và tủ");
            saveAssetType("ELEC", "Thiết bị điện", "Thiết bị dùng chung");
        }

        if (buildingRepo.count() == 0) {
            saveBuilding("A", "Nhà A (Khu Nam)", "Khu nội trú · Cơ sở chính", "Dành cho sinh viên nam");
            saveBuilding("B", "Nhà B (Khu Nữ)", "Khu nội trú · Cơ sở chính", "Dành cho sinh viên nữ");
        }

        if (serviceRepo.count() == 0) {
            saveService("WIFI", "Internet tốc độ cao", "tháng", 50000, false, "Gói internet băng thông rộng KTX");
            saveService("PARK", "Gửi xe máy", "tháng", 80000, false, "Dịch vụ trông giữ xe gắn máy tháng");
            saveService("LAUNDRY", "Giặt sấy tự động", "tháng", 100000, false, "Dịch vụ máy giặt thông minh KTX");
            saveService("ELEC", "Điện năng tiêu thụ", "kWh", 3500, true, "Điện theo chỉ số sử dụng phòng");
            saveService("WATER", "Nước sinh hoạt", "m³", 18000, true, "Nước sinh hoạt theo công tơ");
        }

        if (ruleRepo.count() == 0) {
            DormitoryRule r1 = new DormitoryRule();
            r1.setTitle("Nội quy khu nội trú KTX");
            r1.setVersion("2.0");
            r1.setContent("1. Giữ gìn trật tự và vệ sinh chung; 2. Giờ giới nghiêm từ 23:00 đến 05:00 sáng; 3. Không sử dụng thiết bị sinh nhiệt công suất lớn trong phòng; 4. Đăng ký khách thăm theo đúng quy trình; 5. Bảo vệ tài sản được bàn giao khi nhận phòng.");
            r1.setEffectiveFrom(LocalDate.now().minusMonths(6));
            r1.setActive(true);
            r1.setCreatedByUserId(admin.getId());
            ruleRepo.save(r1);

            DormitoryRule r2 = new DormitoryRule();
            r2.setTitle("Quy định về an toàn phòng cháy chữa cháy (PCCC)");
            r2.setVersion("1.5");
            r2.setContent("Nghiêm cấm nấu ăn bằng bếp gas, bếp củi trong phòng; không che chắn công tắc báo cháy; bảo đảm lối thoát hiểm luôn thông thoáng.");
            r2.setEffectiveFrom(LocalDate.now().minusMonths(6));
            r2.setActive(true);
            r2.setCreatedByUserId(admin.getId());
            ruleRepo.save(r2);
        }

        seedRoomsAndBeds();
        seedSprintData(admin, userMap);
    }

    private void ensureRole(String code, String name) {
        if (roleRepo.findByCode(code).isEmpty()) {
            Role role = new Role();
            role.setCode(code);
            role.setName(name);
            roleRepo.save(role);
        }
    }

    private User ensureUser(String username, String email, String fullName, String password,
                            String roleCode, String gender, String faculty, Integer courseYear, String phone) {
        Role role = roleRepo.findByCode(roleCode).orElseThrow();
        var existingOpt = userRepo.findByUsername(username);
        if (existingOpt.isPresent()) {
            User u = existingOpt.get();
            if (u.getPasswordHash() == null || !u.getPasswordHash().startsWith("$2")) {
                u.setPasswordHash(passwordEncoder.encode(password));
                u.setActive(true);
                u = userRepo.save(u);
            }
            if (userRoleRepo.findByUserId(u.getId()).isEmpty()) {
                UserRole ur = new UserRole();
                ur.setUserId(u.getId());
                ur.setRoleId(role.getId());
                ur.setAssignedAt(LocalDateTime.now());
                userRoleRepo.save(ur);
            }
            return u;
        }

        User u = new User();
        u.setUsername(username);
        u.setEmail(email != null && !userRepo.existsByEmail(email) ? email : null);
        u.setFullName(fullName);
        u.setPhone(phone);
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setActive(true);
        u = userRepo.save(u);

        UserRole ur = new UserRole();
        ur.setUserId(u.getId());
        ur.setRoleId(role.getId());
        ur.setAssignedAt(LocalDateTime.now());
        userRoleRepo.save(ur);

        if ("student".equals(roleCode) && studentRepo.findByUserId(u.getId()).isEmpty()) {
            String code = "SV" + String.format("%05d", u.getId());
            if (studentRepo.findByStudentCode(code).isPresent()) {
                code = "SV" + u.getId() + "_" + System.currentTimeMillis() % 1000;
            }
            Student s = new Student();
            s.setUserId(u.getId());
            s.setStudentCode(code);
            s.setGender(gender != null ? gender : "male");
            s.setFaculty(faculty != null ? faculty : "Công nghệ thông tin");
            s.setCourseYear(courseYear != null ? courseYear : 2);
            s.setEmergencyContactName("Phụ huynh " + fullName);
            s.setEmergencyContactPhone("0988" + String.format("%06d", u.getId()));
            studentRepo.save(s);
        }
        return u;
    }

    private void saveAssetType(String code, String name, String desc) {
        AssetType at = new AssetType();
        at.setCode(code);
        at.setName(name);
        at.setDescription(desc);
        assetTypeRepo.save(at);
    }

    private void saveBuilding(String code, String name, String address, String desc) {
        Building b = new Building();
        b.setCode(code);
        b.setName(name);
        b.setAddress(address);
        b.setDescription(desc);
        b.setActive(true);
        buildingRepo.save(b);
    }

    private void saveService(String code, String name, String unit, int price, boolean metered, String desc) {
        ServiceEntity s = new ServiceEntity();
        s.setCode(code);
        s.setName(name);
        s.setUnit(unit);
        s.setUnitPrice(BigDecimal.valueOf(price));
        s.setMetered(metered);
        s.setActive(true);
        s.setDescription(desc);
        serviceRepo.save(s);
    }

    private record RoomDef(String bldgCode, String roomNum, int floor, String type, int cap, int price, String status, int occupiedCount) {}

    private void seedRoomsAndBeds() {
        Building bldgA = buildingRepo.findByCode("A").orElse(null);
        Building bldgB = buildingRepo.findByCode("B").orElse(null);
        if (bldgA == null || bldgB == null) return;

        List<RoomDef> defs = List.of(
            new RoomDef("A", "A-101", 1, "4 người", 4, 650000, "available", 0),
            new RoomDef("A", "A-102", 1, "4 người", 4, 650000, "available", 2),
            new RoomDef("A", "A-103", 1, "6 người", 6, 520000, "full", 6),
            new RoomDef("A", "A-104", 1, "6 người", 6, 520000, "maintenance", 0),
            new RoomDef("A", "A-201", 2, "4 người", 4, 650000, "available", 1),
            new RoomDef("A", "A-202", 2, "4 người", 4, 650000, "available", 0),
            new RoomDef("A", "A-203", 2, "4 người", 4, 650000, "available", 2),
            new RoomDef("A", "A-204", 2, "6 người", 6, 520000, "available", 0),
            new RoomDef("A", "A-301", 3, "4 người", 4, 650000, "available", 0),
            new RoomDef("A", "A-302", 3, "6 người", 6, 520000, "available", 3),
            new RoomDef("A", "A-303", 3, "6 người", 6, 520000, "full", 6),
            new RoomDef("A", "A-304", 3, "6 người", 6, 520000, "available", 0),
            new RoomDef("A", "A-401", 4, "4 người", 4, 650000, "available", 0),
            new RoomDef("A", "A-402", 4, "6 người", 6, 520000, "available", 2),
            new RoomDef("A", "A-403", 4, "4 người", 4, 650000, "available", 1),
            new RoomDef("A", "A-404", 4, "6 người", 6, 520000, "full", 6),
            new RoomDef("B", "B-101", 1, "4 người", 4, 700000, "available", 0),
            new RoomDef("B", "B-102", 1, "4 người", 4, 700000, "available", 2),
            new RoomDef("B", "B-103", 1, "4 người", 4, 700000, "full", 4),
            new RoomDef("B", "B-104", 1, "6 người", 6, 550000, "available", 0),
            new RoomDef("B", "B-105", 1, "4 người", 4, 700000, "available", 0),
            new RoomDef("B", "B-201", 2, "4 người", 4, 700000, "available", 0),
            new RoomDef("B", "B-202", 2, "4 người", 4, 700000, "available", 2),
            new RoomDef("B", "B-203", 2, "6 người", 6, 550000, "available", 0),
            new RoomDef("B", "B-204", 2, "6 người", 6, 550000, "maintenance", 0),
            new RoomDef("B", "B-301", 3, "4 người", 4, 700000, "available", 0),
            new RoomDef("B", "B-302", 3, "6 người", 6, 550000, "available", 2),
            new RoomDef("B", "B-303", 3, "6 người", 6, 550000, "full", 6),
            new RoomDef("B", "B-304", 3, "4 người", 4, 700000, "available", 0),
            new RoomDef("B", "B-401", 4, "6 người", 6, 550000, "available", 0),
            new RoomDef("B", "B-402", 4, "6 người", 6, 550000, "available", 3),
            new RoomDef("B", "B-403", 4, "4 người", 4, 700000, "available", 0),
            new RoomDef("B", "B-404", 4, "6 người", 6, 550000, "available", 2)
        );

        for (RoomDef def : defs) {
            Building bldg = "A".equals(def.bldgCode()) ? bldgA : bldgB;
            Room room = roomRepo.findByBuildingIdAndRoomNumber(bldg.getId(), def.roomNum()).orElseGet(() -> {
                Room r = new Room();
                r.setBuildingId(bldg.getId());
                r.setRoomNumber(def.roomNum());
                r.setFloorNumber(def.floor());
                r.setRoomType(def.type());
                r.setCapacity(def.cap());
                r.setMonthlyPrice(BigDecimal.valueOf(def.price()));
                r.setStatus(def.status());
                r.setDescription("Phòng " + def.roomNum() + " - " + def.type());
                return roomRepo.save(r);
            });

            for (int i = 1; i <= def.cap(); i++) {
                String bedNum = String.format("G%02d", i);
                if (bedRepo.findByRoomIdAndBedNumber(room.getId(), bedNum).isEmpty()) {
                    Bed bed = new Bed();
                    bed.setRoomId(room.getId());
                    bed.setBedNumber(bedNum);
                    bed.setStatus(i <= def.occupiedCount() ? "occupied" : "available");
                    bedRepo.save(bed);
                }
            }
        }
    }

    private void seedSprintData(User admin, Map<String, User> userMap) {
        Building bldgA = buildingRepo.findByCode("A").orElse(null);
        Building bldgB = buildingRepo.findByCode("B").orElse(null);

        // 1. Seed 10 active contracts across buildings A & B
        Contract c1 = ensureContract(userMap.get("sv001"), "HD-2026-A203-01", "A-203", "G01", "active", 2);
        ensureContract(userMap.get("sv004"), "HD-2026-A203-02", "A-203", "G02", "active", 2);
        ensureContract(userMap.get("sv005"), "HD-2026-A102-01", "A-102", "G01", "active", 3);
        ensureContract(userMap.get("sv007"), "HD-2026-A201-01", "A-201", "G01", "active", 1);
        ensureContract(userMap.get("sv009"), "HD-2026-A302-01", "A-302", "G01", "active", 2);
        ensureContract(userMap.get("sv011"), "HD-2026-A402-01", "A-402", "G01", "active", 1);
        ensureContract(userMap.get("sv003"), "HD-2026-B102-01", "B-102", "G01", "active", 1);
        ensureContract(userMap.get("sv006"), "HD-2026-B102-02", "B-102", "G02", "active", 2);
        ensureContract(userMap.get("sv008"), "HD-2026-B202-01", "B-202", "G01", "active", 2);
        ensureContract(userMap.get("sv010"), "HD-2026-B302-01", "B-302", "G01", "active", 3);

        // 1 draft contract waiting for deposit confirmation & activation (sv015)
        Contract cDraft = ensureContract(userMap.get("sv015"), "HD-2026-A101-01", "A-101", "G01", "draft", 0);
        if (cDraft != null && depositRepo.findByContractId(cDraft.getId()).isEmpty()) {
            DepositTransaction pendingDep = new DepositTransaction();
            pendingDep.setContractId(cDraft.getId());
            pendingDep.setTransactionCode("DC-2026-A101-01");
            pendingDep.setTransactionType("collected");
            pendingDep.setAmount(cDraft.getDepositAmount());
            pendingDep.setMethod("bank_transfer");
            pendingDep.setStatus("pending");
            pendingDep.setReason("Sinh viên đã chuyển khoản tiền cọc; chờ kế toán xác nhận.");
            depositRepo.save(pendingDep);
        }

        // 2. Seed 4 pending room registrations with different priority scores
        ensureRegistration(userMap.get("sv002"), "DK-202611-DEMO01", bldgA, "4 người",
                "[Ưu tiên: Con thương binh, liệt sĩ] · [Tầng: 2] · [Gửi xe: 29B1-9988] · Nguyện vọng ở cùng bạn cùng lớp.");
        ensureRegistration(userMap.get("sv012"), "DK-202612-DEMO02", bldgB, "4 người",
                "[Ưu tiên: Hộ nghèo] · [Tầng: 1] · Mong muốn ở khu Nữ yên tĩnh.");
        ensureRegistration(userMap.get("sv013"), "DK-202612-DEMO03", bldgA, "6 người",
                "[Ưu tiên: Vùng sâu, vùng xa] · [Gửi xe: 37M1-5521] · Xin xếp phòng 6 người tiết kiệm chi phí.");
        ensureRegistration(userMap.get("sv014"), "DK-202612-DEMO04", bldgB, "4 người",
                "[Ưu tiên: Tân sinh viên] · [Vị trí: Giường tầng 1] · Tân sinh viên ngoại tỉnh.");

        // 3. Seed services & subscriptions for sv001
        ServiceEntity wifi = serviceRepo.findByCode("WIFI").orElse(null);
        ServiceEntity park = serviceRepo.findByCode("PARK").orElse(null);
        if (c1 != null && wifi != null && subscriptionRepo.findByContractId(c1.getId()).isEmpty()) {
            ServiceSubscription s1 = new ServiceSubscription();
            s1.setContractId(c1.getId());
            s1.setServiceId(wifi.getId());
            s1.setStartDate(LocalDate.now().minusMonths(2));
            s1.setQuantity(BigDecimal.ONE);
            s1.setAgreedUnitPrice(wifi.getUnitPrice());
            s1.setStatus("active");
            s1.setNote("Gói Wifi cá nhân sinh viên");
            subscriptionRepo.save(s1);

            if (park != null) {
                ServiceSubscription s2 = new ServiceSubscription();
                s2.setContractId(c1.getId());
                s2.setServiceId(park.getId());
                s2.setStartDate(LocalDate.now().minusMonths(2));
                s2.setQuantity(BigDecimal.ONE);
                s2.setAgreedUnitPrice(park.getUnitPrice());
                s2.setStatus("active");
                s2.setNote("Gửi xe máy biển 37B2-12345");
                subscriptionRepo.save(s2);
            }
        }

        // 4. Seed repairs
        User sv1User = userMap.get("sv001");
        Student student1 = sv1User != null ? studentRepo.findByUserId(sv1User.getId()).orElse(null) : null;
        Room roomA203 = roomRepo.findByRoomNumber("A-203").orElse(null);
        if (roomA203 != null && student1 != null && repairRepo.count() == 0) {
            RepairRequest rr1 = new RepairRequest();
            rr1.setRequestCode("SC-202611-001");
            rr1.setRoomId(roomA203.getId());
            rr1.setStudentId(student1.getId());
            rr1.setReportedByUserId(sv1User.getId());
            rr1.setTitle("Bóng đèn tuýp LED bàn học bị nhấp nháy");
            rr1.setDescription("Đèn tuýp LED phía giường G01 chớp tắt liên tục, không đủ ánh sáng học bài buổi tối.");
            rr1.setPriority("normal");
            rr1.setStatus("in_progress");
            rr1.setReportedAt(LocalDateTime.now().minusDays(3));
            rr1.setResolutionNote("Đang giao kỹ thuật viên kiểm tra bóng đèn và dây nối");
            repairRepo.save(rr1);

            RepairRequest rr2 = new RepairRequest();
            rr2.setRequestCode("SC-202611-002");
            rr2.setRoomId(roomA203.getId());
            rr2.setStudentId(student1.getId());
            rr2.setReportedByUserId(sv1User.getId());
            rr2.setTitle("Vòi xịt vệ sinh bị rò rỉ nước");
            rr2.setDescription("Vòi xịt áp lực trong nhà vệ sinh bị rò nước ở khớp nối van.");
            rr2.setPriority("high");
            rr2.setStatus("submitted");
            rr2.setReportedAt(LocalDateTime.now().minusHours(12));
            repairRepo.save(rr2);
        }

        // 5. Rule acknowledgement
        DormitoryRule firstRule = ruleRepo.findAllByOrderByEffectiveFromDesc().stream()
                .filter(DormitoryRule::isActive).findFirst().orElse(null);
        if (firstRule != null && student1 != null && !ackRepo.existsByRuleIdAndStudentId(firstRule.getId(), student1.getId())) {
            RuleAcknowledgement ack = new RuleAcknowledgement();
            ack.setRuleId(firstRule.getId());
            ack.setStudentId(student1.getId());
            ack.setAcknowledgedAt(LocalDateTime.now().minusMonths(2));
            ackRepo.save(ack);
        }

        // 6. Invoices & Payments for sv001 and sv004
        if (c1 != null && invoiceRepo.findByContractIdOrderByIssuedAtDesc(c1.getId()).isEmpty()) {
            LocalDate prevStart = LocalDate.now().minusMonths(1);
            LocalDate prevEnd = LocalDate.now().minusDays(1);
            Invoice inv1 = new Invoice();
            inv1.setInvoiceCode("HD-202610-A203");
            inv1.setContractId(c1.getId());
            inv1.setPeriodStart(prevStart);
            inv1.setPeriodEnd(prevEnd);
            inv1.setIssuedAt(LocalDateTime.now().minusMonths(1));
            inv1.setDueDate(prevStart.plusDays(10));
            inv1.setStatus("paid");
            inv1.setNote("Tiền phòng và dịch vụ tháng trước");
            inv1 = invoiceRepo.save(inv1);

            saveInvoiceItem(inv1.getId(), "room_rent", "Tiền phòng A-203 (Tháng trước)", c1.getMonthlyPrice());
            saveInvoiceItem(inv1.getId(), "service", "Internet Wifi tốc độ cao", BigDecimal.valueOf(50000));
            saveInvoiceItem(inv1.getId(), "service", "Phí gửi xe máy", BigDecimal.valueOf(80000));

            BigDecimal total1 = c1.getMonthlyPrice().add(BigDecimal.valueOf(130000));
            Payment pay1 = new Payment();
            pay1.setInvoiceId(inv1.getId());
            pay1.setPaymentCode("TT-202610-001");
            pay1.setAmount(total1);
            pay1.setMethod("bank_transfer");
            pay1.setStatus("completed");
            pay1.setPaidAt(LocalDateTime.now().minusMonths(1).plusDays(5));
            pay1.setNote("Thanh toán qua chuyển khoản VietQR tự động");
            paymentRepo.save(pay1);

            LocalDate curStart = LocalDate.now();
            LocalDate curEnd = LocalDate.now().plusMonths(1).minusDays(1);
            Invoice inv2 = new Invoice();
            inv2.setInvoiceCode("HD-202611-A203");
            inv2.setContractId(c1.getId());
            inv2.setPeriodStart(curStart);
            inv2.setPeriodEnd(curEnd);
            inv2.setIssuedAt(LocalDateTime.now());
            inv2.setDueDate(curStart.plusDays(10));
            inv2.setStatus("issued");
            inv2.setNote("Tiền phòng và điện nước tháng hiện tại");
            inv2 = invoiceRepo.save(inv2);

            saveInvoiceItem(inv2.getId(), "room_rent", "Tiền phòng A-203 (Tháng hiện tại)", c1.getMonthlyPrice());
            saveInvoiceItem(inv2.getId(), "service", "Internet Wifi tốc độ cao", BigDecimal.valueOf(50000));
            saveInvoiceItem(inv2.getId(), "service", "Phí gửi xe máy", BigDecimal.valueOf(80000));

            DepositTransaction dep = new DepositTransaction();
            dep.setContractId(c1.getId());
            dep.setTransactionCode("DC-2026-A203-01");
            dep.setTransactionType("collected");
            dep.setAmount(c1.getDepositAmount());
            dep.setMethod("bank_transfer");
            dep.setStatus("completed");
            dep.setTransactionDate(LocalDateTime.now().minusMonths(2));
            dep.setReason("Tiền đặt cọc phòng khi ký hợp đồng lưu trú (1 tháng tiền phòng)");
            depositRepo.save(dep);
        }

        // 7. Sample violation & notification
        User sv5User = userMap.get("sv005");
        Student st5 = sv5User != null ? studentRepo.findByUserId(sv5User.getId()).orElse(null) : null;
        if (st5 != null && violationRepo.count() == 0) {
            StudentViolation v = new StudentViolation();
            v.setStudentId(st5.getId());
            v.setRecordedByUserId(admin.getId());
            v.setViolationCode("VP-202612-001");
            v.setTitle("Về quá giờ giới nghiêm (sau 23:30)");
            v.setDescription("Bảo vệ trực cổng ghi nhận sinh viên về muộn không có giấy xin phép.");
            v.setOccurredAt(LocalDateTime.now().minusDays(2));
            v.setFineAmount(BigDecimal.valueOf(50000));
            v.setStatus("recorded");
            violationRepo.save(v);
        }

        if (sv1User != null && notificationRepo.count() == 0) {
            Notification n = new Notification();
            n.setUserId(sv1User.getId());
            n.setTitle("Thông báo đóng tiền phòng & dịch vụ tháng hiện tại");
            n.setMessage("Vui lòng kiểm tra hóa đơn tại mục Hóa đơn & Thanh toán và hoàn tất trước ngày 10.");
            n.setNotificationType("billing");
            notificationRepo.save(n);
        }
    }

    private Contract ensureContract(User studentUser, String code, String roomNum, String bedNum, String status, int monthsAgo) {
        if (studentUser == null) return null;
        Student st = studentRepo.findByUserId(studentUser.getId()).orElse(null);
        if (st == null) return null;
        return contractRepo.findByContractCode(code).orElseGet(() -> {
            if (!contractRepo.findByStudentIdOrderByCreatedAtDesc(st.getId()).isEmpty()) {
                return contractRepo.findByStudentIdOrderByCreatedAtDesc(st.getId()).get(0);
            }
            Room r = roomRepo.findByRoomNumber(roomNum).orElse(null);
            Bed b = r != null ? bedRepo.findByRoomIdAndBedNumber(r.getId(), bedNum).orElse(null) : null;
            if (r == null || b == null) return null;

            b.setStatus("occupied");
            bedRepo.save(b);

            Contract c = new Contract();
            c.setContractCode(code);
            c.setStudentId(st.getId());
            c.setBedId(b.getId());
            c.setStartDate(LocalDate.now().minusMonths(monthsAgo));
            c.setEndDate(LocalDate.now().plusMonths(10 - monthsAgo));
            c.setMonthlyPrice(r.getMonthlyPrice());
            c.setDepositAmount(r.getMonthlyPrice());
            c.setStatus(status);
            if ("active".equals(status)) {
                c.setSignedAt(LocalDateTime.now().minusMonths(monthsAgo));
            }
            c.setCreatedAt(LocalDateTime.now().minusMonths(monthsAgo));
            c.setTerms("Hợp đồng lưu trú tiêu chuẩn phòng " + roomNum);
            return contractRepo.save(c);
        });
    }

    private void ensureRegistration(User studentUser, String code, Building prefBldg, String roomType, String note) {
        if (studentUser == null || registrationRepo.findByRegistrationCode(code).isPresent()) return;
        Student st = studentRepo.findByUserId(studentUser.getId()).orElse(null);
        if (st == null) return;
        RoomRegistration reg = new RoomRegistration();
        reg.setRegistrationCode(code);
        reg.setStudentId(st.getId());
        reg.setPreferredBuildingId(prefBldg != null ? prefBldg.getId() : null);
        reg.setPreferredRoomType(roomType);
        reg.setRequestedStartDate(LocalDate.now());
        reg.setRequestedEndDate(LocalDate.now().plusMonths(10));
        reg.setSubmittedAt(LocalDateTime.now().minusDays(1));
        reg.setStatus("pending");
        reg.setNote(note);
        registrationRepo.save(reg);
    }

    private void saveInvoiceItem(Long invoiceId, String itemType, String desc, BigDecimal amount) {
        InvoiceItem item = new InvoiceItem();
        item.setInvoiceId(invoiceId);
        item.setItemType(itemType);
        item.setDescription(desc);
        item.setQuantity(BigDecimal.ONE);
        item.setUnitPrice(amount);
        item.setAmount(amount);
        invoiceItemRepo.save(item);
    }
}
