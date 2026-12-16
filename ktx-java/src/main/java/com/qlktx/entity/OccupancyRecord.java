package com.qlktx.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "occupancy_records")
public class OccupancyRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contract_id", nullable = false, unique = true)
    private Long contractId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", insertable = false, updatable = false)
    private Contract contract;

    @Column(name = "checked_in_at")
    private LocalDateTime checkedInAt;

    @Column(name = "checked_in_by_user_id")
    private Long checkedInByUserId;

    @Column(name = "checkin_condition", columnDefinition = "json")
    private String checkinCondition;

    @Column(name = "checkin_note", columnDefinition = "TEXT")
    private String checkinNote;

    @Column(name = "expected_checkout_date", nullable = false)
    private LocalDate expectedCheckoutDate;

    @Column(name = "checked_out_at")
    private LocalDateTime checkedOutAt;

    @Column(name = "checked_out_by_user_id")
    private Long checkedOutByUserId;

    @Column(name = "checkout_condition", columnDefinition = "json")
    private String checkoutCondition;

    @Column(name = "checkout_note", columnDefinition = "TEXT")
    private String checkoutNote;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getContractId() { return contractId; }
    public void setContractId(Long contractId) { this.contractId = contractId; }
    public Contract getContract() { return contract; }
    public void setContract(Contract contract) { this.contract = contract; }
    public LocalDateTime getCheckedInAt() { return checkedInAt; }
    public void setCheckedInAt(LocalDateTime checkedInAt) { this.checkedInAt = checkedInAt; }
    public Long getCheckedInByUserId() { return checkedInByUserId; }
    public void setCheckedInByUserId(Long checkedInByUserId) { this.checkedInByUserId = checkedInByUserId; }
    public String getCheckinCondition() { return checkinCondition; }
    public void setCheckinCondition(String checkinCondition) { this.checkinCondition = checkinCondition; }
    public String getCheckinNote() { return checkinNote; }
    public void setCheckinNote(String checkinNote) { this.checkinNote = checkinNote; }
    public LocalDate getExpectedCheckoutDate() { return expectedCheckoutDate; }
    public void setExpectedCheckoutDate(LocalDate expectedCheckoutDate) { this.expectedCheckoutDate = expectedCheckoutDate; }
    public LocalDateTime getCheckedOutAt() { return checkedOutAt; }
    public void setCheckedOutAt(LocalDateTime checkedOutAt) { this.checkedOutAt = checkedOutAt; }
    public Long getCheckedOutByUserId() { return checkedOutByUserId; }
    public void setCheckedOutByUserId(Long checkedOutByUserId) { this.checkedOutByUserId = checkedOutByUserId; }
    public String getCheckoutCondition() { return checkoutCondition; }
    public void setCheckoutCondition(String checkoutCondition) { this.checkoutCondition = checkoutCondition; }
    public String getCheckoutNote() { return checkoutNote; }
    public void setCheckoutNote(String checkoutNote) { this.checkoutNote = checkoutNote; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
