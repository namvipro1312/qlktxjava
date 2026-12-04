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
import java.util.List;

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
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(RoleRepository roleRepo, UserRepository userRepo, UserRoleRepository userRoleRepo,
                          StudentRepository studentRepo, AssetTypeRepository assetTypeRepo,
                          BuildingRepository buildingRepo, RoomRepository roomRepo, BedRepository bedRepo,
                          ServiceRepository serviceRepo, DormitoryRuleRepository ruleRepo,
                          RoomRegistrationRepository registrationRepo, ContractRepository contractRepo,
                          ServiceSubscriptionRepository subscriptionRepo, RepairRequestRepository repairRepo,
                          RuleAcknowledgementRepository ackRepo, InvoiceRepository invoiceRepo,
                          InvoiceItemRepository invoiceItemRepo, PaymentRepository paymentRepo,
                          DepositTransactionRepository depositRepo, PasswordEncoder passwordEncoder) {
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

    @Transactional
    public void seed() {
        ensureRole("system_admin", "Quản trị hệ thống");
        ensureRole("student", "Sinh viên");

        User admin = ensureUser("admin", "admin@qlktx.local", "Quản trị viên KTX", "Demo@123", "system_admin");
        User sv1User = ensureUser("sv001", "sv001@qlktx.local", "Nguyễn Minh Anh", "Demo@123", "student");
        User sv2User = ensureUser("sv002", "sv002@qlktx.local", "Trần Văn Bình", "Demo@123", "student");
        User sv3User = ensureUser("sv003", "sv003@qlktx.local", "Lê Thị Thu Thảo", "Demo@123", "student");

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
        seedSprintData(sv1User, sv2User, sv3User);
    }

    private void ensureRole(String code, String name) {
        if (roleRepo.findByCode(code).isEmpty()) {
            Role role = new Role();
            role.setCode(code);
            role.setName(name);
            roleRepo.save(role);
        }
    }

    private User ensureUser(String username, String email, String fullName, String password, String roleCode) {
        return userRepo.findByUsername(username).orElseGet(() -> {
            User u = new User();
            u.setUsername(username);
            u.setEmail(email);
            u.setFullName(fullName);
            u.setPasswordHash(passwordEncoder.encode(password));
            u.setActive(true);
            u = userRepo.save(u);

            Role role = roleRepo.findByCode(roleCode).orElseThrow();
            UserRole ur = new UserRole();
            ur.setUserId(u.getId());
            ur.setRoleId(role.getId());
            ur.setAssignedAt(LocalDateTime.now());
            userRoleRepo.save(ur);

            if ("student".equals(roleCode) && studentRepo.findByUserId(u.getId()).isEmpty()) {
                Student s = new Student();
                s.setUserId(u.getId());
                s.setStudentCode("SV" + String.format("%05d", u.getId()));
                s.setGender("sv003".equals(username) ? "female" : "male");
                s.setFaculty("Công nghệ thông tin");
                s.setCourseYear(2);
                s.setEmergencyContactName("Phụ huynh " + fullName);
                s.setEmergencyContactPhone("0912345678");
                studentRepo.save(s);
            }
            return u;
        });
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
            new RoomDef("A", "A-203", 2, "4 người", 4, 650000, "available", 1),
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
            new RoomDef("B", "B-102", 1, "4 người", 4, 700000, "available", 1),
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

    private void seedSprintData(User sv1User, User sv2User, User sv3User) {
        Student student1 = studentRepo.findByUserId(sv1User.getId()).orElse(null);
        Student student2 = studentRepo.findByUserId(sv2User.getId()).orElse(null);
        Student student3 = studentRepo.findByUserId(sv3User.getId()).orElse(null);
        if (student1 == null || student2 == null || student3 == null) return;

        Building bldgA = buildingRepo.findByCode("A").orElse(null);
        Room roomA203 = roomRepo.findByRoomNumber("A-203").orElse(null);
        Room roomB102 = roomRepo.findByRoomNumber("B-102").orElse(null);
        Bed bedA203_1 = roomA203 != null ? bedRepo.findByRoomIdAndBedNumber(roomA203.getId(), "G01").orElse(null) : null;
        Bed bedB102_1 = roomB102 != null ? bedRepo.findByRoomIdAndBedNumber(roomB102.getId(), "G01").orElse(null) : null;

        if (registrationRepo.findByRegistrationCode("DK-202611-DEMO01").isEmpty()) {
            RoomRegistration reg = new RoomRegistration();
            reg.setRegistrationCode("DK-202611-DEMO01");
            reg.setStudentId(student2.getId());
            reg.setPreferredBuildingId(bldgA != null ? bldgA.getId() : null);
            reg.setPreferredRoomType("4 người");
            reg.setRequestedStartDate(LocalDate.now());
            reg.setRequestedEndDate(LocalDate.now().plusMonths(10));
            reg.setSubmittedAt(LocalDateTime.now().minusDays(2));
            reg.setStatus("pending");
            reg.setNote("[Ưu tiên: Con thương binh, liệt sĩ] · [Tầng: 2] · [Gửi xe: 29B1-9988] · Nguyện vọng ở cùng bạn cùng lớp.");
            registrationRepo.save(reg);
        }

        Contract contract1 = contractRepo.findByStudentIdAndStatusOrderByStartDateDesc(student1.getId(), "active")
                .stream().findFirst().orElse(null);
        if (contract1 == null && bedA203_1 != null && roomA203 != null) {
            bedA203_1.setStatus("occupied");
            bedRepo.save(bedA203_1);

            contract1 = new Contract();
            contract1.setContractCode("HD-2026-A203-01");
            contract1.setStudentId(student1.getId());
            contract1.setBedId(bedA203_1.getId());
            contract1.setStartDate(LocalDate.now().minusMonths(2));
            contract1.setEndDate(LocalDate.now().plusMonths(8));
            contract1.setMonthlyPrice(roomA203.getMonthlyPrice());
            contract1.setDepositAmount(roomA203.getMonthlyPrice());
            contract1.setStatus("active");
            contract1.setSignedAt(LocalDateTime.now().minusMonths(2));
            contract1.setCreatedAt(LocalDateTime.now().minusMonths(2));
            contract1.setTerms("Hợp đồng lưu trú tiêu chuẩn phòng A-203");
            contract1 = contractRepo.save(contract1);
        }

        if (contractRepo.findByStudentIdOrderByCreatedAtDesc(student3.getId()).isEmpty()
                && bedB102_1 != null && roomB102 != null) {
            bedB102_1.setStatus("occupied");
            bedRepo.save(bedB102_1);

            Contract c3 = new Contract();
            c3.setContractCode("HD-2026-B102-01");
            c3.setStudentId(student3.getId());
            c3.setBedId(bedB102_1.getId());
            c3.setStartDate(LocalDate.now().minusMonths(1));
            c3.setEndDate(LocalDate.now().plusMonths(9));
            c3.setMonthlyPrice(roomB102.getMonthlyPrice());
            c3.setDepositAmount(roomB102.getMonthlyPrice());
            c3.setStatus("active");
            c3.setSignedAt(LocalDateTime.now().minusMonths(1));
            c3.setCreatedAt(LocalDateTime.now().minusMonths(1));
            c3.setTerms("Hợp đồng lưu trú tiêu chuẩn phòng B-102");
            contractRepo.save(c3);
        }

        ServiceEntity wifi = serviceRepo.findByCode("WIFI").orElse(null);
        ServiceEntity park = serviceRepo.findByCode("PARK").orElse(null);
        if (contract1 != null && wifi != null && subscriptionRepo.findByContractId(contract1.getId()).isEmpty()) {
            ServiceSubscription s1 = new ServiceSubscription();
            s1.setContractId(contract1.getId());
            s1.setServiceId(wifi.getId());
            s1.setStartDate(LocalDate.now().minusMonths(2));
            s1.setQuantity(BigDecimal.ONE);
            s1.setAgreedUnitPrice(wifi.getUnitPrice());
            s1.setStatus("active");
            s1.setNote("Gói Wifi cá nhân sinh viên");
            subscriptionRepo.save(s1);

            if (park != null) {
                ServiceSubscription s2 = new ServiceSubscription();
                s2.setContractId(contract1.getId());
                s2.setServiceId(park.getId());
                s2.setStartDate(LocalDate.now().minusMonths(2));
                s2.setQuantity(BigDecimal.ONE);
                s2.setAgreedUnitPrice(park.getUnitPrice());
                s2.setStatus("active");
                s2.setNote("Gửi xe máy biển 37B2-12345");
                subscriptionRepo.save(s2);
            }
        }

        if (roomA203 != null && repairRepo.count() == 0) {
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

        DormitoryRule firstRule = ruleRepo.findAllByOrderByEffectiveFromDesc().stream()
                .filter(DormitoryRule::isActive).findFirst().orElse(null);
        if (firstRule != null && !ackRepo.existsByRuleIdAndStudentId(firstRule.getId(), student1.getId())) {
            RuleAcknowledgement ack = new RuleAcknowledgement();
            ack.setRuleId(firstRule.getId());
            ack.setStudentId(student1.getId());
            ack.setAcknowledgedAt(LocalDateTime.now().minusMonths(2));
            ackRepo.save(ack);
        }

        if (contract1 != null && invoiceRepo.findByContractIdOrderByIssuedAtDesc(contract1.getId()).isEmpty()) {
            LocalDate prevStart = LocalDate.now().minusMonths(1);
            LocalDate prevEnd = LocalDate.now().minusDays(1);
            Invoice inv1 = new Invoice();
            inv1.setInvoiceCode("HD-202610-A203");
            inv1.setContractId(contract1.getId());
            inv1.setPeriodStart(prevStart);
            inv1.setPeriodEnd(prevEnd);
            inv1.setIssuedAt(LocalDateTime.now().minusMonths(1));
            inv1.setDueDate(prevStart.plusDays(10));
            inv1.setStatus("paid");
            inv1.setNote("Tiền phòng và dịch vụ tháng trước");
            inv1 = invoiceRepo.save(inv1);

            saveInvoiceItem(inv1.getId(), "room_rent", "Tiền phòng A-203 (Tháng trước)", contract1.getMonthlyPrice());
            saveInvoiceItem(inv1.getId(), "service", "Internet Wifi tốc độ cao", BigDecimal.valueOf(50000));
            saveInvoiceItem(inv1.getId(), "service", "Phí gửi xe máy", BigDecimal.valueOf(80000));

            BigDecimal total1 = contract1.getMonthlyPrice().add(BigDecimal.valueOf(130000));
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
            inv2.setContractId(contract1.getId());
            inv2.setPeriodStart(curStart);
            inv2.setPeriodEnd(curEnd);
            inv2.setIssuedAt(LocalDateTime.now());
            inv2.setDueDate(curStart.plusDays(10));
            inv2.setStatus("issued");
            inv2.setNote("Tiền phòng và điện nước tháng hiện tại");
            inv2 = invoiceRepo.save(inv2);

            saveInvoiceItem(inv2.getId(), "room_rent", "Tiền phòng A-203 (Tháng hiện tại)", contract1.getMonthlyPrice());
            saveInvoiceItem(inv2.getId(), "service", "Internet Wifi tốc độ cao", BigDecimal.valueOf(50000));
            saveInvoiceItem(inv2.getId(), "service", "Phí gửi xe máy", BigDecimal.valueOf(80000));

            DepositTransaction dep = new DepositTransaction();
            dep.setContractId(contract1.getId());
            dep.setTransactionCode("DC-2026-A203-01");
            dep.setTransactionType("collected");
            dep.setAmount(contract1.getDepositAmount());
            dep.setMethod("bank_transfer");
            dep.setStatus("completed");
            dep.setTransactionDate(LocalDateTime.now().minusMonths(2));
            dep.setReason("Tiền đặt cọc phòng khi ký hợp đồng lưu trú (1 tháng tiền phòng)");
            depositRepo.save(dep);
        }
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
