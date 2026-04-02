package com.closurebit.interview.repository;

import com.closurebit.interview.entity.TransferLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransferLogRepository extends JpaRepository<TransferLog, Long> {
    List<TransferLog> findByImageArchiveIdOrderBySentAtDesc(Long imageArchiveId);

    @Query("SELECT MAX(t.attemptNumber) FROM TransferLog t WHERE t.imageArchiveId = :imageArchiveId")
    Integer findMaxAttemptNumberByImageArchiveId(@Param("imageArchiveId") Long imageArchiveId);
}
