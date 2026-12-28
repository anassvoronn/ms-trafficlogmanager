package org.nastya.ms_trafficlogmanager.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.nastya.ms_trafficlogmanager.entity.Device;
import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;
import org.nastya.ms_trafficlogmanager.enums.DeviceType;
import org.nastya.ms_trafficlogmanager.enums.FirewallBrand;
import org.nastya.ms_trafficlogmanager.repository.DeviceRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.random.RandomGenerator;
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceService {
    private final DeviceRepository deviceRepository;
    private final RuleService deviceRuleService;
    private final RuleTemplateService ruleTemplateService;

    private static final List<UUID> TENANT_IDS = List.of(
            UUID.fromString("11111111-1111-1111-1111-111111111111"),
            UUID.fromString("22222222-2222-2222-2222-222222222222"),
            UUID.fromString("33333333-3333-3333-3333-333333333333"),
            UUID.fromString("44444444-4444-4444-4444-444444444444"),
            UUID.fromString("55555555-5555-5555-5555-555555555555")
    );

    public Device create(String name, DeviceType type, UUID tenantId, FirewallBrand firewallBrand) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Device name cannot be empty");
        }

        if (type == null) {
            throw new IllegalArgumentException("Device type cannot be null");
        }

        Device device = new Device(UUID.randomUUID(), name, type, tenantId, firewallBrand);

        return deviceRepository.save(device);
    }

    public List<Device> getAllByTenantId(UUID tenantId) {
        return deviceRepository.findAllByTenantId(tenantId);
    }

    public Device getById(UUID deviceId) {
        return deviceRepository.findById(deviceId).orElseThrow(() -> new IllegalArgumentException("Device not found: " + deviceId));
    }

    public List<Device> getAll() {
        return deviceRepository.findAll();
    }

    public List<Device> createBulk(int numberOfDevices, int rulesPerDevice, long randomSeed) {
        if (numberOfDevices <= 0 || rulesPerDevice <= 0) {
            throw new IllegalArgumentException("Numbers must be positive");
        }

        List<RuleTemplate> templates = ruleTemplateService.getAll();

        if (templates.size() < rulesPerDevice) {
            throw new IllegalArgumentException("Not enough rule templates");
        }

        RandomGenerator random = new SplittableRandom(randomSeed);

        List<Device> devices = new ArrayList<>();

        DeviceType[] types = DeviceType.values();
        FirewallBrand[] brands = FirewallBrand.values();

        for (int i = 0; i < numberOfDevices; i++) {

            DeviceType type = types[random.nextInt(types.length)];
            FirewallBrand brand = brands[random.nextInt(brands.length)];

            UUID tenantId = TENANT_IDS.get(random.nextInt(TENANT_IDS.size()));

            Device device = create("Device-" + (i + 1), type, tenantId, brand);

            List<RuleTemplate> selectedTemplates = selectRandomTemplates(templates, rulesPerDevice, random);

            deviceRuleService.assignTemplates(device.getId(), selectedTemplates);

            devices.add(device);

            log.info("Created device: name={}, type={}, tenantId={}, firewallBrand={}, rules={}", device.getName(), type, tenantId, brand, selectedTemplates.size());
        }

        return devices;
    }

    private List<RuleTemplate> selectRandomTemplates(List<RuleTemplate> templates, int count, RandomGenerator random) {
        List<RuleTemplate> shuffled = new ArrayList<>(templates);

        for (int i = shuffled.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Collections.swap(shuffled, i, j);
        }

        return shuffled.subList(0, count);
    }
}