package org.nastya.ms_trafficlogmanager.records;

import org.nastya.ms_trafficlogmanager.enums.DeviceType;

public record DeviceRequest(String name,
                            DeviceType type) {
}
