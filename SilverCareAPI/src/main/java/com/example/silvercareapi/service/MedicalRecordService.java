package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.MedicalRecordRequest;
import com.example.silvercareapi.entity.MedicalRecord;
import com.example.silvercareapi.repository.MedicalRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;

    public MedicalRecordService(MedicalRecordRepository medicalRecordRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
    }

    public List<MedicalRecord> getRecords(Long elderUserId) {
        if (elderUserId == null) {
            throw new RuntimeException("未指定老人");
        }
        return medicalRecordRepository.findByElderUserIdOrderByVisitDateDesc(elderUserId);
    }

    public MedicalRecord getRecord(Long id) {
        return medicalRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
    }

    @Transactional
    public MedicalRecord createRecord(MedicalRecordRequest request) {
        MedicalRecord record = new MedicalRecord();
        record.setElderUserId(request.getElderUserId());
        record.setHospital(request.getHospital().trim());
        record.setDepartment(blankToNull(request.getDepartment()));
        record.setDoctor(blankToNull(request.getDoctor()));
        record.setDiagnosis(blankToNull(request.getDiagnosis()));
        record.setVisitDate(parseDate(request.getVisitDate(), "就诊日期"));
        record.setNextVisitDate(parseDateOrNull(request.getNextVisitDate()));
        record.setNote(blankToNull(request.getNote()));
        return medicalRecordRepository.save(record);
    }

    @Transactional
    public MedicalRecord updateRecord(Long id, MedicalRecordRequest request) {
        MedicalRecord record = getRecord(id);
        record.setHospital(request.getHospital().trim());
        record.setDepartment(blankToNull(request.getDepartment()));
        record.setDoctor(blankToNull(request.getDoctor()));
        record.setDiagnosis(blankToNull(request.getDiagnosis()));
        record.setVisitDate(parseDate(request.getVisitDate(), "就诊日期"));
        record.setNextVisitDate(parseDateOrNull(request.getNextVisitDate()));
        record.setNote(blankToNull(request.getNote()));
        return medicalRecordRepository.save(record);
    }

    @Transactional
    public void deleteRecord(Long id) {
        MedicalRecord record = getRecord(id);
        medicalRecordRepository.delete(record);
    }

    private LocalDate parseDate(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new RuntimeException(field + "不能为空");
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new RuntimeException(field + "格式应为 yyyy-MM-dd");
        }
    }

    private LocalDate parseDateOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new RuntimeException("复诊日期格式应为 yyyy-MM-dd");
        }
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
