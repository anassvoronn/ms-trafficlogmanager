package org.nastya.ms_trafficlogmanager.records;

import org.nastya.ms_trafficlogmanager.enums.Protocol;
import org.nastya.ms_trafficlogmanager.enums.RuleAction;

import java.time.Instant;
import java.util.UUID;

public record TrafficLog(
        Instant intervalStart,
        Instant timestamp,
        UUID deviceId,
        String srcIp,
        int srcPort,
        String dstIp,
        int dstPort,
        Protocol protocol,
        RuleAction action,
        long bytesIn,
        long bytesOut,
        UUID ruleId
) {}