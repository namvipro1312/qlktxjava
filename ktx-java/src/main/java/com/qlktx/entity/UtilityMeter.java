package com.qlktx.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "utility_meters")
public class UtilityMeter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "room_id", insertable = false, updatable = false)
    private Room room;

    @Column(name = "service_id", nullable = false)
    private Long serviceId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "service_id", insertable = false, updatable = false)
    private ServiceEntity service;

    @Column(name = "meter_code", nullable = false, unique = true, length = 50)
    private String meterCode;

    @Column(name = "installed_at")
    private LocalDate installedAt;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(length = 500)
    private String note;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
    public ServiceEntity getService() { return service; }
    public void setService(ServiceEntity service) { this.service = service; }
    public String getMeterCode() { return meterCode; }
    public void setMeterCode(String meterCode) { this.meterCode = meterCode; }
    public LocalDate getInstalledAt() { return installedAt; }
    public void setInstalledAt(LocalDate installedAt) { this.installedAt = installedAt; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
