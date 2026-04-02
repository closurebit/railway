package com.closurebit.interview.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "transfer_log")
public class TransferLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "image_archive_id", nullable = false)
    private Long imageArchiveId;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt = LocalDateTime.now();

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    @Column(name = "error_message")
    private String errorMessage;  // Может быть NULL

    @Column(name = "response_code")
    private Integer responseCode;  // Может быть NULL

    @Column(name = "attempt_number", nullable = false)
    private Integer attemptNumber = 1;
}