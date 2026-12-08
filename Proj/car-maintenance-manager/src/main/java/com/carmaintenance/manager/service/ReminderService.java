package com.carmaintenance.manager.service;

import com.carmaintenance.manager.model.Car;
import com.carmaintenance.manager.model.Reminder;
import com.carmaintenance.manager.model.Reminder.ReminderType;
import com.carmaintenance.manager.repository.CarRepository;
import com.carmaintenance.manager.repository.ReminderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final CarRepository carRepository;

    public ReminderService(
            ReminderRepository reminderRepository,
            CarRepository carRepository) {

        this.reminderRepository = reminderRepository;
        this.carRepository = carRepository;
    }

    public List<Reminder> getAllReminders() {

        return reminderRepository.findAllByOrderByDueDateAsc();
    }

    public Reminder getReminderById(Long id) {

        return reminderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reminder not found with ID: " + id
                ));
    }

    private Car getCarById(Long carId) {

        return carRepository.findById(carId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Car not found with ID: " + carId
                ));
    }

    public List<Reminder> getRemindersByCar(Long carId) {

        getCarById(carId);

        return reminderRepository
                .findByCarIdOrderByDueDateAsc(carId);
    }

    public List<Reminder> getRemindersByType(
            Long carId, ReminderType type) {

        getCarById(carId);

        return reminderRepository
                .findByCarIdAndTypeOrderByDueDateAsc(carId, type);
    }

    public List<Reminder> getRemindersByCompleted(
            Long carId, boolean completed) {

        getCarById(carId);

        return reminderRepository
                .findByCarIdAndCompletedOrderByDueDateAsc(
                        carId, completed);
    }

    @Transactional
    public Reminder addReminder(
            Long carId, Reminder reminder) {

        Car car = getCarById(carId);

        reminder.setId(null);
        reminder.setCar(car);
        reminder.setCompleted(false);

        return reminderRepository.save(reminder);
    }

    @Transactional
    public Reminder updateReminder(
            Long id, Reminder updatedReminder) {

        Reminder existingReminder = getReminderById(id);

        existingReminder.setType(updatedReminder.getType());
        existingReminder.setTitle(updatedReminder.getTitle());
        existingReminder.setDescription(
                updatedReminder.getDescription());
        existingReminder.setDueDate(
                updatedReminder.getDueDate());
        existingReminder.setDueMileage(
                updatedReminder.getDueMileage());

        return reminderRepository.save(existingReminder);
    }

    @Transactional
    public Reminder completeReminder(Long id) {

        Reminder reminder = getReminderById(id);

        reminder.setCompleted(true);

        return reminderRepository.save(reminder);
    }

    @Transactional
    public Reminder reopenReminder(Long id) {

        Reminder reminder = getReminderById(id);

        reminder.setCompleted(false);

        return reminderRepository.save(reminder);
    }

    @Transactional
    public void deleteReminder(Long id) {

        Reminder reminder = getReminderById(id);

        reminderRepository.delete(reminder);
    }

    public String getReminderStatus(Reminder reminder) {

        if (reminder.isCompleted()) {
            return "COMPLETED";
        }

        LocalDate today = LocalDate.now();

        Long currentMileage = reminder.getCar().getMileage();
        Long dueMileage = reminder.getDueMileage();

        if (reminder.getDueDate().isBefore(today)
                || (dueMileage != null
                && currentMileage > dueMileage)) {

            return "OVERDUE";
        }

        if (!reminder.getDueDate().isAfter(today.plusDays(7))
                || (dueMileage != null
                && dueMileage - currentMileage <= 500)) {

            return "DUE_SOON";
        }

        return "UPCOMING";
    }

    public List<Reminder> getOverdueReminders() {

        return reminderRepository
                .findByCompletedFalseOrderByDueDateAsc()
                .stream()
                .filter(reminder ->
                        getReminderStatus(reminder)
                                .equals("OVERDUE"))
                .toList();
    }

    public List<Reminder> getUpcomingReminders() {

        return reminderRepository
                .findByCompletedFalseOrderByDueDateAsc()
                .stream()
                .filter(reminder ->
                        !getReminderStatus(reminder)
                                .equals("OVERDUE"))
                .toList();
    }

    public List<Reminder> getDueSoonReminders() {

        return reminderRepository
                .findByCompletedFalseOrderByDueDateAsc()
                .stream()
                .filter(reminder ->
                        getReminderStatus(reminder)
                                .equals("DUE_SOON"))
                .toList();
    }
}
