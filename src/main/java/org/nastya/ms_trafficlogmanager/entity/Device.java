package org.nastya.ms_trafficlogmanager.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import org.nastya.ms_trafficlogmanager.enums.DeviceType;
import org.nastya.ms_trafficlogmanager.enums.FirewallBrand;

import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(name = "devices")
public class Device {

    @Id
    private UUID id;

    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceType type;

    private Instant createdAt;

    @Column(nullable = false)
    private UUID tenantId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FirewallBrand firewallBrand;

    protected Device() {
    }

    public Device(UUID id, String name, DeviceType type, UUID tenantId, FirewallBrand firewallBrand) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.tenantId = tenantId;
        this.firewallBrand = firewallBrand;
        this.createdAt = Instant.now();
    }
}