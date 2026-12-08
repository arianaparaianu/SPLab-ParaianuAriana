
package com.carmaintenance.manager.service;

import com.carmaintenance.manager.composite.TreeComponent;
import com.carmaintenance.manager.composite.TreeComposite;
import com.carmaintenance.manager.composite.TreeLeaf;
import com.carmaintenance.manager.model.Car;
import com.carmaintenance.manager.model.MaintenanceRecord;
import com.carmaintenance.manager.model.FuelRecord;
import com.carmaintenance.manager.model.Reminder;
import com.carmaintenance.manager.repository.CarRepository;
import com.carmaintenance.manager.repository.MaintenanceRecordRepository;
import com.carmaintenance.manager.repository.FuelRecordRepository;
import com.carmaintenance.manager.repository.ReminderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class TreeService {

    private final CarRepository carRepository;
    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final FuelRecordRepository fuelRecordRepository;
    private final ReminderRepository reminderRepository;

    public TreeService(
            CarRepository carRepository,
            MaintenanceRecordRepository maintenanceRecordRepository,
            FuelRecordRepository fuelRecordRepository,
            ReminderRepository reminderRepository) {

        this.carRepository = carRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.fuelRecordRepository = fuelRecordRepository;
        this.reminderRepository = reminderRepository;
    }

    public TreeComponent getFullTree() {

        TreeComposite root = new TreeComposite(
                "Car Maintenance Manager", "ROOT");

        for (Car car : carRepository.findAll()) {
            root.add(buildCarTree(car));
        }

        return root;
    }

    public TreeComponent getCarTree(Long carId) {

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Car not found with ID: " + carId
                ));

        return buildCarTree(car);
    }

    private TreeComponent buildCarTree(Car car) {

        TreeComposite carNode = new TreeComposite(
                car.getBrand() + " " + car.getModel()
                        + " (" + car.getRegistrationNumber() + ")",
                "CAR"
        );

        TreeComposite maintenanceNode = new TreeComposite(
                "Maintenance", "CATEGORY");

        TreeComposite servicesNode = new TreeComposite(
                "Services", "CATEGORY");

        TreeComposite repairsNode = new TreeComposite(
                "Repairs", "CATEGORY");

        TreeComposite fuelNode = new TreeComposite(
                "Fuel Records", "CATEGORY");

        TreeComposite remindersNode = new TreeComposite(
                "Reminders", "CATEGORY");

        for (MaintenanceRecord record :
                maintenanceRecordRepository.findAll()) {

            if (!record.getCar().getId().equals(car.getId())) {
                continue;
            }

            TreeLeaf leaf = new TreeLeaf(
                    record.getTitle() + " - " + record.getDate(),
                    record.getType(),
                    record.getCost()
            );

            if ("SERVICE".equalsIgnoreCase(record.getType())) {
                servicesNode.add(leaf);
            } else {
                repairsNode.add(leaf);
            }
        }

        maintenanceNode.add(servicesNode);
        maintenanceNode.add(repairsNode);

        for (FuelRecord record :
                fuelRecordRepository.findAll()) {

            if (!record.getCar().getId().equals(car.getId())) {
                continue;
            }

            fuelNode.add(new TreeLeaf(
                    "Refueling - " + record.getLiters()
                            + " L - " + record.getDate(),
                    "FUEL",
                    record.getTotalCost()
            ));
        }

        for (Reminder reminder :
                reminderRepository
                        .findByCarIdOrderByDueDateAsc(car.getId())) {

            remindersNode.add(new TreeLeaf(
                    reminder.getTitle() + " - "
                            + reminder.getDueDate(),
                    "REMINDER",
                    BigDecimal.ZERO
            ));
        }

        carNode.add(maintenanceNode);
        carNode.add(fuelNode);
        carNode.add(remindersNode);

        return carNode;
    }
}
