package com.closurebit.interview.listener;

import com.closurebit.interview.dto.ImageArchiveDto;
import com.closurebit.interview.entity.ImageArchiveEntity;
import com.closurebit.interview.service.Broadcaster;
import com.closurebit.interview.service.JWTService;
import com.closurebit.interview.service.TransferLogService;
import com.closurebit.interview.repository.ImageArchiveRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class ListenerQueue {

    private static final String QUEUE_NAME = "object-transmit-queue";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final JWTService jwtService;
    private final ImageArchiveRepository imageArchiveRepository;
    private final TransferLogService transferLogService;
    private final Broadcaster broadcaster;

    @Value("${rest.service.url}")
    private String restUrl;

    @JmsListener(destination = QUEUE_NAME, containerFactory = "jmsListenerContainerFactory")
    public void receiveAndTransmit(String jsonMessage) {
        Long imageArchiveId = null;
        int attemptNumber = 1;

        try {
            ImageArchiveDto dto = objectMapper.readValue(jsonMessage, ImageArchiveDto.class);

            ImageArchiveEntity entity = imageArchiveRepository.findByFullNameAndDateAndRating(
                    dto.getFullName(),
                    dto.getDate(),
                    dto.getRating()
            );

            if (entity == null) {
                throw new RuntimeException("Запись не найдена в БД: " + dto.getFullName());
            }

            imageArchiveId = entity.getId();
            attemptNumber = transferLogService.getNextAttemptNumber(imageArchiveId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(jwtService.generateJwt());

            HttpEntity<ImageArchiveDto> request = new HttpEntity<>(dto, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(restUrl, request, String.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                transferLogService.logSuccess(imageArchiveId, response.getStatusCode().value(), attemptNumber);
                log.info("✅ Объект {} успешно отправлен на REST-сервис. Попытка: {}, Код: {}",
                        imageArchiveId, attemptNumber, response.getStatusCode());

                broadcaster.broadcastMessage(imageArchiveId, "✅ Сообщение успешно отправлено");
            } else {
                String errorMsg = "HTTP ошибка: " + response.getStatusCode();
                transferLogService.logFailure(imageArchiveId, errorMsg, response.getStatusCode().value(), attemptNumber);
                log.error("❌ Ошибка отправки объекта {}. Попытка: {}, Ошибка: {}",
                        imageArchiveId, attemptNumber, errorMsg);
                throw new RuntimeException("Bad status: " + response.getStatusCode());
            }
        } catch (HttpClientErrorException.Unauthorized e) {
            if (imageArchiveId != null) {
                transferLogService.logFailure(imageArchiveId, "401 Unauthorized", e.getStatusCode().value(), attemptNumber);
                broadcaster.broadcastMessage(imageArchiveId, "❌ Ошибка авторизации (401) при отправке на внешний сервис");
                log.error("❌ Ошибка 401 для объекта {}. Попытка: {}", imageArchiveId, attemptNumber);
            } else {
                log.error("❌ Ошибка 401 при обработке сообщения без идентификатора записи");
            }
            return;
        } catch (HttpClientErrorException e) {
            if (imageArchiveId != null) {
                transferLogService.logFailure(imageArchiveId, "HTTP ошибка: " + e.getStatusCode(), e.getStatusCode().value(), attemptNumber);
                log.error("❌ Ошибка HTTP {} для объекта {}. Попытка: {}", e.getStatusCode(), imageArchiveId, attemptNumber);
            } else {
                log.error("❌ Ошибка HTTP {} при обработке сообщения", e.getStatusCode());
            }
            throw new RuntimeException(e);
        } catch (Exception e) {
            if (imageArchiveId != null) {
                transferLogService.logFailure(imageArchiveId, "Ошибка: " + e.getMessage(), null, attemptNumber);
                log.error("❌ Ошибка отправки объекта {}. Попытка: {}, Ошибка: {}",
                        imageArchiveId, attemptNumber, e.getMessage());
            } else {
                log.error("❌ Ошибка обработки сообщения из очереди: {}", e.getMessage());
            }
            throw new RuntimeException(e);
        }
    }
}