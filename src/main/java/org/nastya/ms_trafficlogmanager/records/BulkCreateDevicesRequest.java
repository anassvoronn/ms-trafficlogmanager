package org.nastya.ms_trafficlogmanager.records;

public record BulkCreateDevicesRequest(int numberOfDevices,
                                       int rulesPerDevice,
                                       long randomSeed) {
}
