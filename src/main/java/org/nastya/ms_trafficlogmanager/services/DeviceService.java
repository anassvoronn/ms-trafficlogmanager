package org.nastya.ms_trafficlogmanager.services;

import lombok.RequiredArgsConstructor;
import org.nastya.ms_trafficlogmanager.entity.Device;
import org.nastya.ms_trafficlogmanager.entity.RuleTemplate;
import org.nastya.ms_trafficlogmanager.enums.DeviceType;
import org.nastya.ms_trafficlogmanager.repository.DeviceRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SplittableRandom;
import java.util.UUID;
import java.util.random.RandomGenerator;

@Service
@RequiredArgsConstructor
public class DeviceService {
    private final DeviceRepository deviceRepository;
    private final DeviceRuleService deviceRuleService;
    private final RuleTemplateService ruleTemplateService;

    public Device create(String name, DeviceType type) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Device name cannot be empty");
        }

        if (type == null) {
            throw new IllegalArgumentException("Device type cannot be null");
        }

        Device device = new Device(UUID.randomUUID(), name, type);

        return deviceRepository.save(device);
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

        for (int i = 0; i < numberOfDevices; i++) {

            DeviceType type = types[random.nextInt(types.length)];

            Device device = create("Device-" + (i + 1), type);

            List<RuleTemplate> selectedTemplates = selectRandomTemplates(templates, rulesPerDevice, random);

            deviceRuleService.assignTemplates(device.getId(), selectedTemplates);

            devices.add(device);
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