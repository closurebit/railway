package com.closurebit.interview.controller;

import com.closurebit.interview.dto.ImageArchiveDto;
import com.closurebit.interview.entity.ImageArchiveEntity;
import com.closurebit.interview.service.ImageArchiveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/archive")
@RequiredArgsConstructor
public class ImageArchiveController {

    private final ImageArchiveService imageArchiveService;

    @PostMapping
    public ResponseEntity<String> createArchive(@Valid @RequestBody ImageArchiveDto dto) {
        ImageArchiveEntity entity = new ImageArchiveEntity();
        entity.setRating(dto.getRating());
        entity.setFullName(dto.getFullName());
        entity.setDate(dto.getDate());
        entity.setImageData(dto.getImageDataAsBytes());

        ImageArchiveEntity saved = imageArchiveService.saveImage(entity);
        return ResponseEntity.ok(String.valueOf(saved.getId()));
    }
}