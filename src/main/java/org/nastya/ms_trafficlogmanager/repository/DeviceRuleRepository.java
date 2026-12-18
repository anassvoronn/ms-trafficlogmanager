package org.nastya.ms_trafficlogmanager.repository;

import org.nastya.ms_trafficlogmanager.entity.DeviceRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DeviceRuleRepository extends JpaRepository<DeviceRule, UUID> {

    boolean existsByDeviceIdAndTemplateId(UUID deviceId, UUID templateId);

    List<DeviceRule> findAllByDeviceId(UUID deviceId);

    int deleteByIdAndDeviceId(UUID ruleId, UUID deviceId);
}