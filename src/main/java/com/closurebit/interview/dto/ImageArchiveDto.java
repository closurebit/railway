package com.closurebit.interview.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ImageArchiveDto {
    private Integer rating;
    private String fullName;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate date;

    private String imageData;

    public ImageArchiveDto() {
    }

    public ImageArchiveDto(Integer rating, String fullName, LocalDate date, byte[] imageData) {
        this.rating = rating;
        this.fullName = fullName;
        this.date = date;
        this.imageData = java.util.Base64.getEncoder().encodeToString(imageData);
    }

    @JsonIgnore
    public byte[] getImageDataAsBytes() {
        if (imageData == null || imageData.isEmpty()) {
            return null;
        }
        return java.util.Base64.getDecoder().decode(imageData);
    }
}