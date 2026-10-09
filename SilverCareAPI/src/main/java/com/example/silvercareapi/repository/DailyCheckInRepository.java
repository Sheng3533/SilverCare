package com.example.silvercareapi.repository;

import com.example.silvercareapi.entity.DailyCheckIn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyCheckInRepository extends JpaRepository<DailyCheckIn, Long> {

    Optional<DailyCheckIn> findByUserIdAndCheckInDate(Long userId, LocalDate checkInDate);

    List<DailyCheckIn> findByUserIdOrderByCheckInDateDesc(Long userId);
}
