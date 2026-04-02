package com.closurebit.interview.repository;

import com.closurebit.interview.entity.ImageArchiveEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface ImageArchiveRepository extends JpaRepository<ImageArchiveEntity, Long> {
    ImageArchiveEntity findByFullNameAndDateAndRating(String fullName, LocalDate date, Integer rating);
}
