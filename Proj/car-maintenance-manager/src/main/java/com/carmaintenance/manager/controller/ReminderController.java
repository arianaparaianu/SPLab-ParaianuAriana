package com.carmaintenance.manager.controller;

import com.carmaintenance.manager.model.Reminder;
import com.carmaintenance.manager.model.Reminder.ReminderType;
import com.carmaintenance.manager.service.ReminderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    private final ReminderService reminderService;

    public ReminderController(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    @GetMapping
    public List<Map<String, Object>> getAllReminders() {

        return reminderService.getAllReminders()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public Map<String, Object> getReminderById(
            @PathVariable Long id) {

        return toResponse(
                reminderService.getReminderById(id));
    }

    @GetMapping("/car/{carId}")
    public List<Map<String, Object>> getRemindersByCar(
            @PathVariable Long carId,
            @RequestParam(required = false) ReminderType type,
            @RequestParam(required = false) Boolean completed) {

        List<Reminder> reminders;

        if (type != null) {
            reminders = reminderService
                    .getRemindersByType(carId, type);
        } else if (completed != null) {
            reminders = reminderService
                    .getRemindersByCompleted(carId, completed);
        } else {
            reminders = reminderService
                    .getRemindersByCar(carId);
        }

        return reminders.stream()
                .filter(reminder -> completed == null
                        || reminder.isCompleted() == completed)
                .map(this::toResponse)
                .toList();
    }

    @PostMapping("/car/{carId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> addReminder(
            @PathVariable Long carId,
            @Valid @RequestBody Reminder reminder) {

        return toResponse(
                reminderService.addReminder(carId, reminder));
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateReminder(
            @PathVariable Long id,
            @Valid @RequestBody Reminder reminder) {

        return toResponse(
                reminderService.updateReminder(id, reminder));
    }

    @PatchMapping("/{id}/complete")
    public Map<String, Object> completeReminder(
            @PathVariable Long id) {

        return toResponse(
                reminderService.completeReminder(id));
    }

    @PatchMapping("/{id}/reopen")
    public Map<String, Object> reopenReminder(
            @PathVariable Long id) {

        return toResponse(
                reminderService.reopenReminder(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReminder(@PathVariable Long id) {

        reminderService.deleteReminder(id);
    }

    @GetMapping("/overdue")
    public List<Map<String, Object>> getOverdueReminders() {

        return reminderService.getOverdueReminders()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/upcoming")
    public List<Map<String, Object>> getUpcomingReminders() {

        return reminderService.getUpcomingReminders()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/due-soon")
    public List<Map<String, Object>> getDueSoonReminders() {

        return reminderService.getDueSoonReminders()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Map<String, Object> toResponse(Reminder reminder) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("id", reminder.getId());
        response.put("car", reminder.getCar());
        response.put("type", reminder.getType());
        response.put("title", reminder.getTitle());
        response.put("description", reminder.getDescription());
        response.put("dueDate", reminder.getDueDate());
        response.put("dueMileage", reminder.getDueMileage());
        response.put("completed", reminder.isCompleted());
        response.put("status",
                reminderService.getReminderStatus(reminder));

        return response;
    }
}
