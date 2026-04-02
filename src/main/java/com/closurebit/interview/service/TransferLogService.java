package com.closurebit.interview.service;

import com.closurebit.interview.entity.TransferLog;
import com.closurebit.interview.entity.TransferStatus;
import com.closurebit.interview.repository.TransferLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransferLogService {

    private final TransferLogRepository transferLogRepository;

    public void logSuccess(Long imageArchiveId, int responseCode, int attemptNumber) {
        TransferLog log = new TransferLog();
        log.setImageArchiveId(imageArchiveId);
        log.setStatus(TransferStatus.SUCCESS);
        log.setResponseCode(responseCode);
        log.setAttemptNumber(attemptNumber);
        log.setSentAt(LocalDateTime.now());
        transferLogRepository.save(log);
    }

    public void logFailure(Long imageArchiveId, String errorMessage,
                           Integer responseCode, int attemptNumber) {
        TransferLog log = new TransferLog();
        log.setImageArchiveId(imageArchiveId);
        log.setStatus(TransferStatus.FAILED);
        log.setErrorMessage(errorMessage);
        log.setResponseCode(responseCode);
        log.setAttemptNumber(attemptNumber);
        log.setSentAt(LocalDateTime.now());
        transferLogRepository.save(log);
    }

    public int getNextAttemptNumber(Long imageArchiveId) {
        Integer maxAttempt = transferLogRepository.findMaxAttemptNumberByImageArchiveId(imageArchiveId);
        if (maxAttempt != null) {
            return maxAttempt + 1;
        }
        return 1;
    }
}