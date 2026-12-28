package org.nastya.ms_trafficlogmanager.records;

import org.nastya.ms_trafficlogmanager.enums.DeviceType;
import org.nastya.ms_trafficlogmanager.enums.FirewallBrand;

import java.util.UUID;

public record DeviceRequest(String name,
                            DeviceType type,
                            UUID tenantId,
                            FirewallBrand firewallBrand) {
}
