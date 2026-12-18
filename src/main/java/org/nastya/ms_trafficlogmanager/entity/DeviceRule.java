package org.nastya.ms_trafficlogmanager.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import org.nastya.ms_trafficlogmanager.enums.Protocol;
import org.nastya.ms_trafficlogmanager.enums.RuleAction;

import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(
        name = "device_rules",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"device_id", "template_id"}
                )
        }
)
public class DeviceRule {

    @Id
    private UUID id;

    private UUID deviceId;

    private UUID templateId;

    private String name;

    @Enumerated(EnumType.STRING)
    private Protocol protocol;

    private Integer port;

    @Enumerated(EnumType.STRING)
    private RuleAction action;

    private Instant assignedAt;

    protected DeviceRule() {
    }

    public DeviceRule(UUID uuid, UUID deviceId, UUID id, String name, Protocol protocol, Integer port, RuleAction action, Instant now) {
        this.id = uuid;
        this.deviceId = deviceId;
        this.templateId = id;
        this.name = name;
        this.protocol = protocol;
        this.port = port;
        this.action = action;
        this.assignedAt = now;
    }
}