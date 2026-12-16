package com.qlktx.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

@Component("ktxUtil")
public class KtxUtil {
    private static final ObjectMapper JSON = new ObjectMapper();

    private static final Locale VI_VN = Locale.forLanguageTag("vi-VN");

    public static String formatMoney(BigDecimal amount) {
        if (amount == null) return "0";
        NumberFormat nf = NumberFormat.getNumberInstance(VI_VN);
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    public static String statusText(String value) {
        if (value == null) return "—";
        return switch (value.toLowerCase()) {
            case "pending", "submitted" -> "Chờ thẩm định";
            case "needs_info" -> "Yêu cầu bổ sung minh chứng";
            case "waiting_list" -> "Danh sách chờ phân bổ";
            case "approved" -> "Đã thẩm định phê duyệt";
            case "reserved" -> "Tạm khóa chờ nộp cọc (48h)";
            case "rejected" -> "Từ chối tiếp nhận";
            case "cancelled" -> "Đã hủy hồ sơ";
            case "contracted" -> "Đã giao kết hợp đồng";
            case "active" -> "Đang hiệu lực lưu trú";
            case "expired" -> "Hết hạn hợp đồng";
            case "terminated" -> "Đã thanh lý hợp đồng";
            case "draft" -> "Bản nháp chờ giao kết";
            case "available" -> "Sẵn sàng tiếp nhận";
            case "occupied" -> "Đang lưu trú";
            case "full" -> "Kín chỗ định mức";
            case "maintenance" -> "Tạm ngưng bảo trì";
            case "inactive" -> "Ngưng vận hành";
            case "accepted" -> "Đã tiếp nhận xử lý";
            case "in_progress" -> "Đang xử lý kỹ thuật";
            case "completed" -> "Hoàn tất nghiệm thu";
            case "checked_in" -> "Đang lưu trú thực tế";
            case "recorded" -> "Đã lập biên bản vụ việc";
            case "under_review" -> "Đang thẩm tra kỷ luật";
            case "resolved" -> "Đã xử lý dứt điểm";
            case "appealed" -> "Đang thụ lý khiếu nại";
            case "new" -> "Mới 100%";
            case "good" -> "Chất lượng tốt";
            case "worn" -> "Hao mòn tự nhiên";
            case "damaged" -> "Hư hỏng cần sửa";
            case "disposed" -> "Đã xuất thanh lý";
            case "paid" -> "Đã quyết toán";
            case "partially_paid" -> "Quyết toán một phần";
            case "issued" -> "Đã phát hành hóa đơn";
            case "overdue" -> "Công nợ quá hạn";
            case "urgent" -> "Mức độ khẩn cấp";
            case "high" -> "Mức độ cao";
            case "normal" -> "Tiêu chuẩn";
            case "low" -> "Mức độ thấp";
            case "paused" -> "Tạm dừng cung cấp";
            case "ended" -> "Đã chấm dứt";
            case "failed" -> "Giao dịch thất bại";
            case "refunded" -> "Đã hoàn trả tiền cọc";
            case "collected" -> "Ký quỹ thành công";
            case "deducted" -> "Khấu trừ nghĩa vụ nợ";
            case "cash" -> "Tiền mặt";
            case "bank_transfer" -> "Chuyển khoản VietQR";
            case "online" -> "Thanh toán trực tuyến";
            case "other" -> "Khác";
            case "report" -> "Báo cáo tổng hợp";
            default -> value;
        };
    }

    public static int calculatePriorityScore(String note) {
        if (note == null || note.isBlank()) return 50;
        String lower = note.toLowerCase();
        if (lower.contains("thương binh") || lower.contains("liệt sĩ") || lower.contains("có công")) return 100;
        if (lower.contains("khuyết tật")) return 95;
        if (lower.contains("hộ nghèo") || lower.contains("cận nghèo")) return 90;
        if (lower.contains("vùng sâu") || lower.contains("hải đảo") || lower.contains("biên giới")) return 80;
        if (lower.contains("ngoại tỉnh")) return 75;
        if (lower.contains("tân sinh viên")) return 70;
        if (lower.contains("đoàn") || lower.contains("hội")) return 65;
        return 50;
    }

    public static int calculatePriorityScore(String note, boolean verified) {
        return verified ? calculatePriorityScore(note) : 50;
    }

    public static String calculatePriorityTag(String note) {
        if (note == null || note.isBlank()) return "Tiêu chuẩn";
        String lower = note.toLowerCase();
        if (lower.contains("thương binh") || lower.contains("liệt sĩ") || lower.contains("có công")) return "Chính sách / TB-LS";
        if (lower.contains("khuyết tật")) return "Khuyết tật";
        if (lower.contains("hộ nghèo") || lower.contains("cận nghèo")) return "Hộ nghèo";
        if (lower.contains("vùng sâu") || lower.contains("hải đảo") || lower.contains("biên giới")) return "Vùng sâu / Hải đảo";
        if (lower.contains("ngoại tỉnh")) return "Ngoại tỉnh xa";
        if (lower.contains("tân sinh viên")) return "Tân sinh viên";
        if (lower.contains("đoàn") || lower.contains("hội")) return "Cán bộ Đoàn - Hội";
        return "Tiêu chuẩn";
    }

    public static String extractNoteField(String note, String prefix) {
        if (note == null || note.isBlank()) return null;
        int startIdx = note.toLowerCase().indexOf(prefix.toLowerCase());
        if (startIdx < 0) return null;
        startIdx += prefix.length();
        int endIdx = note.indexOf(']', startIdx);
        if (endIdx < 0) endIdx = note.length();
        String val = note.substring(startIdx, endIdx).trim();
        return val.isBlank() ? null : val;
    }

    public static String conditionSummary(String value) {
        if (value == null || value.isBlank()) return value;
        try {
            JsonNode root = JSON.readTree(value);
            if (root.isTextual()) return root.asText();
            JsonNode summary = root.path("summary");
            return summary.isTextual() ? summary.asText() : value;
        } catch (Exception ignored) {
            return value;
        }
    }
}
