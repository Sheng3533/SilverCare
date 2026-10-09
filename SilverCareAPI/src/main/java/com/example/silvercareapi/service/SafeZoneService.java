package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.SafeZoneRequest;
import com.example.silvercareapi.entity.SafeZone;
import com.example.silvercareapi.repository.SafeZoneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SafeZoneService {

    private final SafeZoneRepository safeZoneRepository;

    public SafeZoneService(SafeZoneRepository safeZoneRepository) {
        this.safeZoneRepository = safeZoneRepository;
    }

    public List<SafeZone> getSafeZones(Long elderUserId) {
        if (elderUserId != null) {
            return safeZoneRepository.findByElderUserId(elderUserId);
        }
        return safeZoneRepository.findAll();
    }

    @Transactional
    public SafeZone addSafeZone(SafeZoneRequest request) {
        SafeZone zone = new SafeZone();
        zone.setElderUserId(request.getElderUserId());
        zone.setName(request.getName());
        zone.setLatitude(request.getLatitude());
        zone.setLongitude(request.getLongitude());
        zone.setRadiusMeters(request.getRadiusMeters());
        zone.setAddress(request.getAddress());
        zone.setEnabled(request.getEnabled());
        return safeZoneRepository.save(zone);
    }

    @Transactional
    public SafeZone updateSafeZone(Long id, SafeZoneRequest request) {
        SafeZone zone = safeZoneRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("安全区域不存在"));
        if (request.getName() != null) zone.setName(request.getName());
        if (request.getLatitude() != null) zone.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) zone.setLongitude(request.getLongitude());
        if (request.getRadiusMeters() != null) zone.setRadiusMeters(request.getRadiusMeters());
        if (request.getAddress() != null) zone.setAddress(request.getAddress());
        if (request.getEnabled() != null) zone.setEnabled(request.getEnabled());
        return safeZoneRepository.save(zone);
    }

    @Transactional
    public void deleteSafeZone(Long id) {
        safeZoneRepository.deleteById(id);
    }
}
