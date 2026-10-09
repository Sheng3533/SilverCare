package com.example.silvercareapi.repository;

import com.example.silvercareapi.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> findByElderUserId(Long elderUserId);
    Optional<Device> findByDeviceSn(String deviceSn);
}
