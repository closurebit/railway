package com.closurebit.interview.service;

import com.closurebit.interview.dto.ImageArchiveDto;
import com.closurebit.interview.entity.ImageArchiveEntity;
import com.closurebit.interview.repository.ImageArchiveRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ImageArchiveService {

    private final ImageArchiveRepository repository;
    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;

    private static final String QUEUE_NAME = "object-transmit-queue";

    @Transactional
    public ImageArchiveEntity saveImage(ImageArchiveEntity entity) {
        ImageArchiveEntity saved = repository.save(entity);

        ImageArchiveDto dto = new ImageArchiveDto(
                saved.getRating(),
                saved.getFullName(),
                saved.getDate(),
                saved.getImageData()
        );

        try {
            String json = objectMapper.writeValueAsString(dto);
            jmsTemplate.convertAndSend(QUEUE_NAME, json);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при сериализации DTO или отправке сообщения", e);
        }

        return saved;
    }
}