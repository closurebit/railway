package com.closurebit.interview.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "image_archive")
public class ImageArchiveEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "date")
    private LocalDate date;

    @Lob
    @JdbcTypeCode(java.sql.Types.BINARY)
    @Column(name = "image_data")
    private byte[] imageData;
}
