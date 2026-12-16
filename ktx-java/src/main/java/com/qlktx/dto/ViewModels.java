package com.qlktx.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ViewModels {

    public static class DashboardViewModel {
        public boolean isStudent;
        public boolean canManageRooms;
        public boolean canReviewRegistrations;
        public boolean canManageContracts;
        public boolean canManageRepairs;
        public boolean canSeePayments;
        public boolean canManageUsers;
        public boolean canManageRoles;
        public int pendingRegistrations;
        public int availableBeds;
        public int activeContracts;
        public int currentResidents;
        public int openRepairs;
        public BigDecimal outstanding = BigDecimal.ZERO;
        public String displayName = "";
        public List<StationViewModel> stations = new ArrayList<>();
        public List<DashboardTaskViewModel> tasks = new ArrayList<>();
        public List<BuildingOccupancyStat> buildingStats = new ArrayList<>();
        public StudentRoomInfoViewModel studentRoom;
    }

    public static class StudentRoomInfoViewModel {
        public String buildingName = "";
        public String roomNumber = "";
        public String bedNumber = "";
        public String roomType = "";
        public BigDecimal monthlyPrice = BigDecimal.ZERO;
        public String contractCode = "";
        public LocalDate startDate;
        public LocalDate endDate;
        public String studentName = "";
        public String studentCode = "";
        public String faculty = "";
        public Integer courseYear;
        public String gender = "";
        public String passCode = "";
        public List<StudentRoommateViewModel> roommates = new ArrayList<>();
    }

    public static class StudentRoommateViewModel {
        public String fullName = "";
        public String studentCode = "";
        public String bedNumber = "";

        public StudentRoommateViewModel() {}
        public StudentRoommateViewModel(String fullName, String studentCode, String bedNumber) {
            this.fullName = fullName;
            this.studentCode = studentCode;
            this.bedNumber = bedNumber;
        }
    }

    public static class StationViewModel {
        public String key;
        public String label;
        public int count;
        public String color;

        public StationViewModel(String key, String label, int count, String color) {
            this.key = key;
            this.label = label;
            this.count = count;
            this.color = color;
        }
    }

    public static class DashboardTaskViewModel {
        public String title;
        public String detail;
        public String state;
        public String href;

        public DashboardTaskViewModel(String title, String detail, String state, String href) {
            this.title = title;
            this.detail = detail;
            this.state = state;
            this.href = href;
        }
    }

    public static class ModuleViewModel {
        public String section = "";
        public String title = "";
        public String description = "";
        public String countLabel = "";
        public String activeStation;
        public boolean canManageRooms;
        public boolean canManageBeds;
        public boolean canManageContracts;
        public boolean canViewResidentDetails;
        public String filterQuery = "";
        public String filterStatus = "";
        public String filterBuilding = "";
        public String filterFloor = "";
        public String filterPriority = "";
        public int page = 1;
        public int pageCount = 1;
        public int totalCount;
        public List<SelectOptionViewModel> roomFilterBuildings = new ArrayList<>();
        public List<SelectOptionViewModel> roomFilterFloors = new ArrayList<>();
        public List<SelectOptionViewModel> filterStatusOptions = new ArrayList<>();
        public List<SelectOptionViewModel> meterRoomOptions = new ArrayList<>();
        public List<SelectOptionViewModel> meterServiceOptions = new ArrayList<>();
        public List<SelectOptionViewModel> buildingOptions = new ArrayList<>();
        public List<StationViewModel> stations = new ArrayList<>();
        public List<String> columns = new ArrayList<>();
        public List<ModuleRowViewModel> rows = new ArrayList<>();
        public List<FormFieldViewModel> fields = new ArrayList<>();
        public String formTitle;
        public String formHelp;
        public List<RoomMatrixGroupViewModel> roomGroups = new ArrayList<>();
        public RegistrationStatsViewModel registrationStats;
        public List<RegistrationItemViewModel> registrations = new ArrayList<>();
        public RegistrationItemViewModel myRegistration;
        public List<RegistrationAvailableBedOption> availableBedsList = new ArrayList<>();
        public AnalyticsReportViewModel analytics;
        public ContractStatsViewModel contractStats;
        public PaymentStatsViewModel paymentStats;
        public List<SelectOptionViewModel> systemRoles = new ArrayList<>();
        public List<RolePermissionViewModel> rolePermissionRows = new ArrayList<>();
        public String currentResidentInfo;
        public boolean canRequestRoomTransfer;
        public boolean hasPendingRegistration;
    }

    public static class ContractStatsViewModel {
        public int totalCount;
        public int activeCount;
        public int draftCount;
        public int expiredCount;
    }

    public static class PaymentStatsViewModel {
        public int totalInvoices;
        public BigDecimal totalBilled = BigDecimal.ZERO;
        public BigDecimal totalCollected = BigDecimal.ZERO;
        public BigDecimal totalOutstanding = BigDecimal.ZERO;
        public int paidCount;
        public int unpaidCount;
    }

    public static class AnalyticsReportViewModel {
        public int totalRooms;
        public int totalBeds;
        public int occupiedBeds;
        public int availableBeds;
        public double occupancyRate;
        public BigDecimal totalBilled = BigDecimal.ZERO;
        public BigDecimal totalCollected = BigDecimal.ZERO;
        public BigDecimal totalOutstanding = BigDecimal.ZERO;
        public int totalRepairs;
        public int resolvedRepairs;
        public double repairResolutionRate;
        public List<BuildingOccupancyStat> buildingStats = new ArrayList<>();
        public List<MonthlyFinanceStat> monthlyStats = new ArrayList<>();
        public List<PriorityStat> priorityStats = new ArrayList<>();
        public List<RepairTypeStat> repairStats = new ArrayList<>();
    }

    public static class BuildingOccupancyStat {
        public String buildingName = "";
        public String buildingCode = "";
        public int totalRooms;
        public int capacity;
        public int occupants;
        public int reserved;
        public int available;
        public double rate;
    }

    public static class MonthlyFinanceStat {
        public String monthLabel = "";
        public BigDecimal billed = BigDecimal.ZERO;
        public BigDecimal collected = BigDecimal.ZERO;
        public BigDecimal outstanding = BigDecimal.ZERO;
    }

    public static class PriorityStat {
        public String priorityTag = "";
        public int count;

        public PriorityStat(String priorityTag, int count) {
            this.priorityTag = priorityTag;
            this.count = count;
        }
    }

    public static class RepairTypeStat {
        public String status = "";
        public int count;

        public RepairTypeStat(String status, int count) {
            this.status = status;
            this.count = count;
        }
    }

    public static class ModuleRowViewModel {
        public long id;
        public List<String> cells = new ArrayList<>();
        public String state = "";
        public List<RowActionViewModel> actions = new ArrayList<>();
        public String detailLinkUrl;
        public List<AssetChecklistItemViewModel> roomAssets = new ArrayList<>();
        public BigDecimal depositBalance = BigDecimal.ZERO;
        public String checkinBaseline;
        public Integer assetQuantity;
        public String assetCondition;
        public String assetNote;
        public Long meterRoomId;
        public Long meterServiceId;
        public String meterInstalledAt;
        public String meterNote;
        public String bedNumber;
    }

    public static class AssetChecklistItemViewModel {
        public long id;
        public String name = "";
        public String assetTag;
        public int quantity;
    }

    public static class RowActionViewModel {
        public String label;
        public String operation;
        public boolean primary;

        public RowActionViewModel(String label, String operation, boolean primary) {
            this.label = label;
            this.operation = operation;
            this.primary = primary;
        }
    }

    public static class FormFieldViewModel {
        public String name;
        public String label;
        public String type;
        public boolean required;
        public List<SelectOptionViewModel> options;
        public String defaultValue;

        public FormFieldViewModel(String name, String label, String type, boolean required, List<SelectOptionViewModel> options) {
            this(name, label, type, required, options, null);
        }

        public FormFieldViewModel(String name, String label, String type, boolean required, List<SelectOptionViewModel> options, String defaultValue) {
            this.name = name;
            this.label = label;
            this.type = type;
            this.required = required;
            this.options = options != null ? options : new ArrayList<>();
            this.defaultValue = defaultValue;
        }
    }

    public static class SelectOptionViewModel {
        public String value;
        public String label;

        public SelectOptionViewModel(String value, String label) {
            this.value = value;
            this.label = label;
        }
    }

    public static class RolePermissionViewModel {
        public long roleId;
        public String roleCode;
        public String name;
        public String description;
        public List<PermissionGroupViewModel> groups = new ArrayList<>();
    }

    public static class PermissionGroupViewModel {
        public String name;
        public List<PermissionOptionViewModel> permissions = new ArrayList<>();
        public PermissionGroupViewModel(String name) { this.name = name; }
    }

    public static class PermissionOptionViewModel {
        public long id;
        public String code;
        public String name;
        public boolean assigned;
    }

    public static class RoomMatrixGroupViewModel {
        public String buildingName = "";
        public String buildingCode = "";
        public boolean buildingActive = true;
        public List<FloorMatrixViewModel> floors = new ArrayList<>();
    }

    public static class FloorMatrixViewModel {
        public int floorNumber;
        public List<RoomCardViewModel> rooms = new ArrayList<>();
    }

    public static class RoomCardViewModel {
        public long id;
        public Long buildingId;
        public String roomNumber = "";
        public Integer floorNumber;
        public String roomType = "";
        public int capacity;
        public int availableBeds;
        public boolean buildingActive = true;
        public boolean hasAssignedBeds;
        public boolean canOpenRoom;
        public boolean canCloseRoom;
        public boolean canSetMaintenance;
        public boolean canAddBed;
        public BigDecimal monthlyPrice = BigDecimal.ZERO;
        public String status = "";
        public String genderTarget = "Nam";
        public List<String> amenities = new ArrayList<>();
        public List<BedCardViewModel> beds = new ArrayList<>();
        public List<ResidentStudentViewModel> students = new ArrayList<>();
    }

    public static class BedCardViewModel {
        public long id;
        public String bedNumber = "";
        public String status = "";
        public String position = "Tầng 1 (Dưới)";
        public String proximity = "Gần cửa sổ";
        public String occupantName;
        public String occupantCode;
        public String occupantFaculty;
        public String occupantPhone;
        public String occupantEmail;
        public String occupantContract;
        public String startDate;
        public String endDate;
    }

    public static class ResidentStudentViewModel {
        public long studentId;
        public String studentCode = "";
        public String fullName = "";
        public String bedNumber = "";
        public String gender;
        public String faculty;
        public Integer courseYear;
        public String phone;
        public String email;
        public String contractCode;
        public String startDate;
        public String endDate;
        public String status = "Đang lưu trú";
    }

    public static class RegistrationStatsViewModel {
        public int totalCount;
        public int pendingCount;
        public int needsInfoCount;
        public int waitingListCount;
        public int contractedCount;
        public int rejectedCount;
    }

    public static class RegistrationItemViewModel {
        public long id;
        public String registrationCode = "";
        public long studentId;
        public Long preferredBuildingId;
        public String registrationType = "new_registration";
        public String studentName = "";
        public String studentCode = "";
        public String gender = "Nam";
        public String faculty = "";
        public String phone = "";
        public String preferredBuildingName = "Mọi tòa";
        public String preferredRoomType = "Mọi loại";
        public LocalDate startDate;
        public LocalDate endDate;
        public LocalDateTime submittedAt;
        public String status = "pending";
        public boolean priorityVerified;
        public String note;
        public String priorityType;
        public String priorityTag = "Tiêu chuẩn";
        public int score = 50;
        public String proofUrl;
        public int violationsCount;
        public BigDecimal pastDebt = BigDecimal.ZERO;
        public String bedPositionPref;
        public String floorPref;
        public String vehicleInfo;
        public String emergencyContact;
        public String emergencyContactName;
        public String emergencyContactPhone;
        public String additionalNote = "";
        public String assignedBedInfo;
        public String reviewDecision;
        public String reviewComment;
        public LocalDateTime reviewedAt;
        public String reviewerName;
        public Long contractId;
        public String contractCode;
    }

    public static class RegistrationAvailableBedOption {
        public long bedId;
        public String displayLabel = "";
        public String buildingName = "";
        public String roomNumber = "";
        public String bedNumber = "";
        public String roomType = "";
        public BigDecimal monthlyPrice = BigDecimal.ZERO;
    }
}
