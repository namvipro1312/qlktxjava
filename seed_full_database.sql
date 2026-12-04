-- SEED FULL DATABASE CHO CẢ 5 SPRINT KTX
USE qlktx;
SET NOCOUNT ON;
SET QUOTED_IDENTIFIER ON;
SET ANSI_NULLS ON;

PRINT '1. SEEDING ROOMS & BEDS (SPRINT 1)...';

-- Danh sách các phòng chuẩn cho Tòa A (Khu Nam) và Tòa B (Khu Nữ)
DECLARE @RoomsToSeed TABLE (
    bldg_code VARCHAR(10),
    room_num VARCHAR(20),
    floor_num INT,
    room_type NVARCHAR(50),
    capacity INT,
    price DECIMAL(18,2),
    status VARCHAR(20),
    occupied_beds INT
);

INSERT INTO @RoomsToSeed VALUES
-- Tòa A
('A', 'A-101', 1, N'4 người', 4, 650000, 'available', 0),
('A', 'A-102', 1, N'4 người', 4, 650000, 'available', 2),
('A', 'A-103', 1, N'6 người', 6, 520000, 'full', 6),
('A', 'A-104', 1, N'6 người', 6, 520000, 'maintenance', 0),
('A', 'A-201', 2, N'4 người', 4, 650000, 'available', 1),
('A', 'A-202', 2, N'4 người', 4, 650000, 'available', 0),
('A', 'A-203', 2, N'4 người', 4, 650000, 'available', 1),
('A', 'A-204', 2, N'6 người', 6, 520000, 'available', 0),
('A', 'A-301', 3, N'4 người', 4, 650000, 'available', 0),
('A', 'A-302', 3, N'6 người', 6, 520000, 'available', 3),
('A', 'A-303', 3, N'6 người', 6, 520000, 'full', 6),
('A', 'A-304', 3, N'6 người', 6, 520000, 'available', 0),
('A', 'A-401', 4, N'4 người', 4, 650000, 'available', 0),
('A', 'A-402', 4, N'6 người', 6, 520000, 'available', 2),
('A', 'A-403', 4, N'4 người', 4, 650000, 'available', 1),
('A', 'A-404', 4, N'6 người', 6, 520000, 'full', 6),
-- Tòa B
('B', 'B-101', 1, N'4 người', 4, 700000, 'available', 0),
('B', 'B-102', 1, N'4 người', 4, 700000, 'available', 1),
('B', 'B-103', 1, N'4 người', 4, 700000, 'full', 4),
('B', 'B-104', 1, N'6 người', 6, 550000, 'available', 0),
('B', 'B-105', 1, N'4 người', 4, 700000, 'available', 0),
('B', 'B-201', 2, N'4 người', 4, 700000, 'available', 0),
('B', 'B-202', 2, N'4 người', 4, 700000, 'available', 2),
('B', 'B-203', 2, N'6 người', 6, 550000, 'available', 0),
('B', 'B-204', 2, N'6 người', 6, 550000, 'maintenance', 0),
('B', 'B-301', 3, N'4 người', 4, 700000, 'available', 0),
('B', 'B-302', 3, N'6 người', 6, 550000, 'available', 2),
('B', 'B-303', 3, N'6 người', 6, 550000, 'full', 6),
('B', 'B-304', 3, N'4 người', 4, 700000, 'available', 0),
('B', 'B-401', 4, N'6 người', 6, 550000, 'available', 0),
('B', 'B-402', 4, N'6 người', 6, 550000, 'available', 3),
('B', 'B-403', 4, N'4 người', 4, 700000, 'available', 0),
('B', 'B-404', 4, N'6 người', 6, 550000, 'available', 2);

DECLARE @bldgA_id BIGINT = (SELECT id FROM buildings WHERE code = 'A');
DECLARE @bldgB_id BIGINT = (SELECT id FROM buildings WHERE code = 'B');

-- Thêm các phòng chưa có
INSERT INTO rooms (building_id, room_number, floor_number, room_type, capacity, monthly_price, status, description, created_at, updated_at)
SELECT 
    CASE WHEN r.bldg_code = 'A' THEN @bldgA_id ELSE @bldgB_id END,
    r.room_num, r.floor_num, r.room_type, r.capacity, r.price, r.status, N'Phòng ' + r.room_num, GETDATE(), GETDATE()
FROM @RoomsToSeed r
WHERE NOT EXISTS (SELECT 1 FROM rooms existing WHERE existing.room_number = r.room_num);

-- Sinh giường cho từng phòng nếu chưa có đủ
DECLARE @curr_room_id BIGINT, @curr_cap INT, @curr_occ INT;
DECLARE room_cursor CURSOR FOR 
SELECT rm.id, rm.capacity, ISNULL(rts.occupied_beds, 0)
FROM rooms rm
LEFT JOIN @RoomsToSeed rts ON rm.room_number = rts.room_num;

OPEN room_cursor;
FETCH NEXT FROM room_cursor INTO @curr_room_id, @curr_cap, @curr_occ;

WHILE @@FETCH_STATUS = 0
BEGIN
    DECLARE @bed_idx INT = 1;
    WHILE @bed_idx <= @curr_cap
    BEGIN
        DECLARE @bed_num VARCHAR(10) = 'G' + RIGHT('0' + CAST(@bed_idx AS VARCHAR), 2);
        IF NOT EXISTS (SELECT 1 FROM beds WHERE room_id = @curr_room_id AND bed_number = @bed_num)
        BEGIN
            INSERT INTO beds (room_id, bed_number, status)
            VALUES (@curr_room_id, @bed_num, CASE WHEN @bed_idx <= @curr_occ THEN 'occupied' ELSE 'available' END);
        END
        SET @bed_idx = @bed_idx + 1;
    END
    FETCH NEXT FROM room_cursor INTO @curr_room_id, @curr_cap, @curr_occ;
END

CLOSE room_cursor;
DEALLOCATE room_cursor;

PRINT '2. SEEDING SPRINT 2 (REGISTRATIONS)...';
DECLARE @student2_id BIGINT = (SELECT id FROM students WHERE user_id = 6); -- sv002
IF NOT EXISTS (SELECT 1 FROM room_registrations WHERE registration_code = 'DK-202611-DEMO01')
BEGIN
    INSERT INTO room_registrations (registration_code, student_id, preferred_building_id, preferred_room_type, requested_start_date, requested_end_date, submitted_at, status, note)
    VALUES ('DK-202611-DEMO01', @student2_id, @bldgA_id, N'4 người', CAST(GETDATE() AS DATE), CAST(DATEADD(MONTH, 10, GETDATE()) AS DATE), DATEADD(DAY, -2, GETDATE()), 'pending', N'[Ưu tiên: Con thương binh, liệt sĩ] · [Tầng: 2] · [Gửi xe: 29B1-9988] · Nguyện vọng ở cùng bạn cùng lớp.');
END

PRINT '3. SEEDING SPRINT 3 (CONTRACTS)...';
DECLARE @student1_id BIGINT = (SELECT id FROM students WHERE user_id = 2); -- sv001
DECLARE @roomA203_id BIGINT = (SELECT id FROM rooms WHERE room_number = 'A-203');
DECLARE @bedA203_1 BIGINT = (SELECT TOP 1 id FROM beds WHERE room_id = @roomA203_id AND bed_number = 'G01');

-- Kích hoạt hợp đồng mẫu số 1 thành active
UPDATE contracts 
SET status = 'active', 
    signed_at = DATEADD(MONTH, -2, GETDATE()),
    terms = N'Hợp đồng lưu trú tiêu chuẩn phòng A-203'
WHERE student_id = @student1_id;

UPDATE beds SET status = 'occupied' WHERE id = @bedA203_1;

DECLARE @active_contract_id BIGINT = (SELECT TOP 1 id FROM contracts WHERE student_id = @student1_id AND status = 'active');

PRINT '4. SEEDING SPRINT 4 (SERVICES, REPAIRS, RULES)...';
-- Dịch vụ đã đăng ký (Subscriptions)
DECLARE @wifi_id BIGINT = (SELECT TOP 1 id FROM services WHERE code = 'WIFI');
DECLARE @park_id BIGINT = (SELECT TOP 1 id FROM services WHERE code = 'PARK');

IF @active_contract_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM service_subscriptions WHERE contract_id = @active_contract_id)
BEGIN
    INSERT INTO service_subscriptions (contract_id, service_id, start_date, quantity, agreed_unit_price, status, note)
    VALUES 
    (@active_contract_id, @wifi_id, CAST(DATEADD(MONTH, -2, GETDATE()) AS DATE), 1, 50000, 'active', N'Internet Wifi tốc độ cao cá nhân'),
    (@active_contract_id, @park_id, CAST(DATEADD(MONTH, -2, GETDATE()) AS DATE), 1, 80000, 'active', N'Vé gửi xe máy tháng: Biển số 37B2-12345');
END

-- Yêu cầu sửa chữa (Repairs)
IF NOT EXISTS (SELECT 1 FROM repair_requests WHERE request_code = 'SC-202611-001')
BEGIN
    INSERT INTO repair_requests (request_code, room_id, student_id, reported_by_user_id, title, description, priority, status, reported_at, resolution_note)
    VALUES 
    ('SC-202611-001', @roomA203_id, @student1_id, 2, N'Bóng đèn tuýp LED bàn học bị nhấp nháy', N'Đèn tuýp LED phía giường G01 chớp tắt liên tục, không đủ ánh sáng học bài buổi tối.', 'normal', 'in_progress', DATEADD(DAY, -3, GETDATE()), N'Đang giao kỹ thuật viên kiểm tra bóng đèn và dây nối'),
    ('SC-202611-002', @roomA203_id, @student1_id, 2, N'Vòi xịt vệ sinh bị rò rỉ nước', N'Vòi xịt áp lực trong nhà vệ sinh bị rò nước ở khớp nối van.', 'high', 'submitted', DATEADD(HOUR, -12, GETDATE()), NULL),
    ('SC-202610-001', @roomA203_id, @student1_id, 2, N'Kẹt ổ khóa tủ cá nhân G01', N'Ổ khóa tủ cá nhân bị kẹt chìa không mở được.', 'normal', 'completed', DATEADD(DAY, -20, GETDATE()), N'Kỹ thuật viên đã thay ổ khóa mới, sinh viên đã nghiệm thu');
END

-- Cam kết nội quy (Rule Acknowledgement)
DECLARE @rule_id BIGINT = (SELECT TOP 1 id FROM dormitory_rules WHERE is_active = 1);
IF @rule_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM rule_acknowledgements WHERE student_id = @student1_id)
BEGIN
    INSERT INTO rule_acknowledgements (rule_id, student_id, acknowledged_at)
    VALUES (@rule_id, @student1_id, DATEADD(MONTH, -2, GETDATE()));
END

PRINT '5. SEEDING SPRINT 5 (INVOICES, PAYMENTS, DEPOSITS)...';
IF @active_contract_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM invoices WHERE contract_id = @active_contract_id)
BEGIN
    -- Hóa đơn 1 (Kỳ trước): ĐÃ THANH TOÁN
    DECLARE @inv1_id BIGINT;
    INSERT INTO invoices (invoice_code, contract_id, period_start, period_end, issued_at, due_date, status, note)
    VALUES ('HD-202610-A203', @active_contract_id, CAST(DATEADD(MONTH, -1, GETDATE()) AS DATE), CAST(GETDATE() AS DATE), DATEADD(MONTH, -1, GETDATE()), CAST(DATEADD(DAY, -15, GETDATE()) AS DATE), 'paid', N'Tiền phòng và dịch vụ tháng trước');
    SET @inv1_id = SCOPE_IDENTITY();

    INSERT INTO invoice_items (invoice_id, item_type, description, quantity, unit_price, amount)
    VALUES 
    (@inv1_id, 'room_rent', N'Tiền phòng A-203 (Tháng 10/2026)', 1, 650000, 650000),
    (@inv1_id, 'service', N'Internet Wifi tốc độ cao', 1, 50000, 50000),
    (@inv1_id, 'service', N'Phí gửi xe máy', 1, 80000, 80000);

    INSERT INTO payments (invoice_id, payment_code, amount, method, status, paid_at, note)
    VALUES (@inv1_id, 'TT-202610-001', 780000, 'bank_transfer', 'completed', DATEADD(DAY, -18, GETDATE()), N'Thanh toán chuyển khoản VietQR NAPAS247 gạch nợ tự động');

    -- Hóa đơn 2 (Kỳ hiện tại): CHƯA THANH TOÁN (để demo VietQR)
    DECLARE @inv2_id BIGINT;
    INSERT INTO invoices (invoice_code, contract_id, period_start, period_end, issued_at, due_date, status, note)
    VALUES ('HD-202611-A203', @active_contract_id, CAST(GETDATE() AS DATE), CAST(DATEADD(MONTH, 1, GETDATE()) AS DATE), GETDATE(), CAST(DATEADD(DAY, 10, GETDATE()) AS DATE), 'issued', N'Tiền phòng và dịch vụ tháng 11/2026');
    SET @inv2_id = SCOPE_IDENTITY();

    INSERT INTO invoice_items (invoice_id, item_type, description, quantity, unit_price, amount)
    VALUES 
    (@inv2_id, 'room_rent', N'Tiền phòng A-203 (Tháng 11/2026)', 1, 650000, 650000),
    (@inv2_id, 'service', N'Internet Wifi tốc độ cao', 1, 50000, 50000),
    (@inv2_id, 'service', N'Phí gửi xe máy', 1, 80000, 80000);

    -- Giao dịch tiền đặt cọc
    IF NOT EXISTS (SELECT 1 FROM deposit_transactions WHERE contract_id = @active_contract_id)
    BEGIN
        INSERT INTO deposit_transactions (contract_id, transaction_code, transaction_type, amount, method, status, transaction_date, reason)
        VALUES (@active_contract_id, 'DC-2026-A203-01', 'collected', 650000, 'bank_transfer', 'completed', DATEADD(MONTH, -2, GETDATE()), N'Tiền đặt cọc nhận phòng lưu trú (1 tháng tiền phòng)');
    END
END

PRINT '=== SEEDING COMPLETED SUCCESSFULLY! ===';
