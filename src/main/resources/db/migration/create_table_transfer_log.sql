CREATE TABLE transfer_log (
    id BIGSERIAL PRIMARY KEY,
    -- Ссылка на запись в image_archive, которая отправлялась
    image_archive_id BIGINT NOT NULL,

    -- Когда была попытка отправки
    sent_at TIMESTAMP NOT NULL DEFAULT NOW(),

    -- Статус: SUCCESS, FAILED, RETRY
    status VARCHAR(20) NOT NULL,

    -- Сообщение об ошибке (если была)
    error_message TEXT,

    -- HTTP код ответа от REST сервиса
    response_code INT,

    -- Номер попытки отправки этой записи
    attempt_number INT NOT NULL DEFAULT 1,

    CONSTRAINT fk_transfer_log
    FOREIGN KEY (image_archive_id) REFERENCES image_archive(id)
);