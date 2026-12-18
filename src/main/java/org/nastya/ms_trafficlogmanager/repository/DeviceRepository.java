package org.nastya.ms_trafficlogmanager.repository;

import org.nastya.ms_trafficlogmanager.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {
}