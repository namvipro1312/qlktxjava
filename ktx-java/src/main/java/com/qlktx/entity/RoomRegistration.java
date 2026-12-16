package com.qlktx.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "room_registrations")
public class RoomRegistration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "registration_code", nullable = false, unique = true, length = 40)
    private String registrationCode;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", insertable = false, updatable = false)
    private Student student;

    @Column(name = "preferred_building_id")
    private Long preferredBuildingId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "preferred_building_id", insertable = false, updatable = false)
    private Building preferredBuilding;

    @Column(name = "preferred_room_type", length = 80)
    private String preferredRoomType;

    @Column(name = "registration_type", nullable = false, length = 30)
    private String registrationType = "new_registration";

    @Column(name = "priority_verified", nullable = false)
    private boolean priorityVerified;

    @Column(name = "requested_start_date", nullable = false)
    private LocalDate requestedStartDate;

    @Column(name = "requested_end_date", nullable = false)
    private LocalDate requestedEndDate;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    @Column(nullable = false, length = 30)
    private String status = "pending";

    @Column(columnDefinition = "TEXT")
    private String note;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRegistrationCode() { return registrationCode; }
    public void setRegistrationCode(String registrationCode) { this.registrationCode = registrationCode; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Long getPreferredBuildingId() { return preferredBuildingId; }
    public void setPreferredBuildingId(Long preferredBuildingId) { this.preferredBuildingId = preferredBuildingId; }
    public Building getPreferredBuilding() { return preferredBuilding; }
    public void setPreferredBuilding(Building preferredBuilding) { this.preferredBuilding = preferredBuilding; }
    public String getPreferredRoomType() { return preferredRoomType; }
    public void setPreferredRoomType(String preferredRoomType) { this.preferredRoomType = preferredRoomType; }
    public String getRegistrationType() { return registrationType; }
    public void setRegistrationType(String registrationType) { this.registrationType = registrationType; }
    public boolean isPriorityVerified() { return priorityVerified; }
    public void setPriorityVerified(boolean priorityVerified) { this.priorityVerified = priorityVerified; }
    public LocalDate getRequestedStartDate() { return requestedStartDate; }
    public void setRequestedStartDate(LocalDate requestedStartDate) { this.requestedStartDate = requestedStartDate; }
    public LocalDate getRequestedEndDate() { return requestedEndDate; }
    public void setRequestedEndDate(LocalDate requestedEndDate) { this.requestedEndDate = requestedEndDate; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
