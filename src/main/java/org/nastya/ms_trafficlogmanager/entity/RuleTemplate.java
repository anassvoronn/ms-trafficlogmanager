package org.nastya.ms_trafficlogmanager.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import org.nastya.ms_trafficlogmanager.enums.Protocol;
import org.nastya.ms_trafficlogmanager.enums.RuleAction;

import java.time.Instant;
import java.util.UUID;

@Data
@Entity
@Table(name = "rule_templates")
public class RuleTemplate {

    @Id
    private UUID id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Protocol protocol;

    private Integer port;

    @Enumerated(EnumType.STRING)
    private RuleAction action;

    private Instant createdAt;

    private Integer source;

    private Integer destination;

    public RuleTemplate() {
    }
}