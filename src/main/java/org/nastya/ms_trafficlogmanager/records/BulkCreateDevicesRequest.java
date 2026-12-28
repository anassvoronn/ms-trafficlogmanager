package org.nastya.ms_trafficlogmanager.records;

import org.nastya.ms_trafficlogmanager.enums.FirewallBrand;

import java.util.UUID;

public record BulkCreateDevicesRequest(int numberOfDevices,
                                       int rulesPerDevice,
                                       long randomSeed,
                                       UUID tenantId,
                                       FirewallBrand firewallBrand) {
}
