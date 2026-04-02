package com.closurebit.interview.components;

import com.closurebit.interview.dto.ImageArchiveDto;
import com.closurebit.interview.service.Broadcaster;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.UI;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;


@PageTitle("Создание объекта")
@Route("")
@CssImport("css/styles.css")
public class FormForCreateObject extends VerticalLayout {

    private final IntegerField rating;
    private final TextField fullName;
    private final DatePicker date;
    private byte[] imageData;
    private String fileName;
    private final Broadcaster broadcaster;
    private final ObjectMapper mapper;

    @Autowired
    public FormForCreateObject(Broadcaster broadcaster, ObjectMapper mapper) {
        this.broadcaster = broadcaster;
        this.mapper = mapper;

        addClassName("formForCreatingObject");
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        setSizeFull();

        H1 title = new H1("Заполните форму объекта");

        H3 label1 = new H3("Введите оценку:");
        rating = new IntegerField();
        rating.setMin(1);
        rating.setMax(10);

        H3 label2 = new H3("Введите ФИО:");
        fullName = new TextField();

        H3 label3 = new H3("Введите дату:");
        date = new DatePicker();

        H3 label4 = new H3("Загрузите изображение:");

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);

        upload.addSucceededListener(event -> {
            fileName = event.getFileName();
            try (InputStream inputStream = buffer.getInputStream()) {
                imageData = inputStream.readAllBytes();
                Notification.show("Файл успешно загружен: " + fileName);
            } catch (Exception e) {
                Notification.show("Ошибка при загрузке файла " + fileName);
                e.printStackTrace();
            }
        });

        upload.setAcceptedFileTypes("image/jpeg", "image/png", "image/gif");

        Button saveButton = new Button("Сохранить", event -> saveToDatabase());
        saveButton.addClassName("save-button");

        add(title, label1, rating, label2, fullName, label3, date, label4, upload, saveButton);
    }

    private void saveToDatabase() {
        try {
            if (rating.isEmpty() || fullName.isEmpty() || date.isEmpty() || imageData == null) {
                Notification.show("Заполните все поля!");
                return;
            }

            if (rating.getValue() < 1 || rating.getValue() > 10) {
                Notification.show("Оценка должна быть от 1 до 10");
                return;
            }

            if (imageData.length == 0) {
                Notification.show("Загружен пустой файл (0 байт) — загрузите нормальное изображение");
                return;
            }

            ImageArchiveDto dto = new ImageArchiveDto(
                    rating.getValue(),
                    fullName.getValue(),
                    date.getValue(),
                    imageData
            );
            
            String json = mapper.writeValueAsString(dto);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/api/archive"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpClient client = HttpClient.newHttpClient();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        // Возвращаемся в UI-поток для обновлений
                        getUI().ifPresent(ui -> ui.access(() -> {
                            if (response.statusCode() == 200) {
                                Long savedId = Long.parseLong(response.body());
                                broadcaster.register(savedId, UI.getCurrent());
                                Notification.show("Данные успешно сохранены в базу данных!");
                                clearForm();
                            } else {
                                Notification.show("Ошибка при сохранении: HTTP " + response.statusCode());
                            }
                        }));
                    })
                    .exceptionally(ex -> {
                        getUI().ifPresent(ui -> ui.access(() -> 
                            Notification.show("Ошибка: " + ex.getMessage())
                        ));
                        return null;
                    });

        } catch (Exception e) {
            Notification.show("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void clearForm() {
        rating.clear();
        fullName.clear();
        date.clear();
        imageData = null;
        fileName = null;
    }
}