package com.closurebit.interview.service;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.notification.Notification;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class Broadcaster {
    private final ConcurrentHashMap<Long, List<UI>> uiMap = new ConcurrentHashMap<>();

    public void register(Long imageId, UI ui) {
        uiMap.computeIfAbsent(imageId, k -> new CopyOnWriteArrayList<>()).add(ui);
        ui.addDetachListener(event -> unregister(imageId, ui));
    }

    public void unregister(Long imageId, UI ui) {
        List<UI> list = uiMap.get(imageId);
        if (list != null) {
            list.remove(ui);
            if (list.isEmpty()) {
                uiMap.remove(imageId);
            }
        }
    }

    public void broadcastMessage(Long imageId, String message) {
        List<UI> list = uiMap.get(imageId);
        if(list != null) {
            for (UI ui : list) {
                ui.access(() -> Notification.show(message, 5000, Notification.Position.MIDDLE));
            }
        }
    }
}