
package com.carmaintenance.manager.service;

import com.carmaintenance.manager.model.Car;
import com.carmaintenance.manager.model.MaintenanceRecord;
import com.carmaintenance.manager.model.FuelRecord;
import com.carmaintenance.manager.model.Reminder;
import com.carmaintenance.manager.repository.CarRepository;
import com.carmaintenance.manager.repository.MaintenanceRecordRepository;
import com.carmaintenance.manager.repository.FuelRecordRepository;
import com.carmaintenance.manager.repository.ReminderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final CarRepository carRepository;
    private final MaintenanceRecordRepository maintenanceRepository;
    private final FuelRecordRepository fuelRepository;
    private final ReminderRepository reminderRepository;
    private final FuelRecordService fuelRecordService;
    private final ReminderService reminderService;
    private final TreeService treeService;

    public DashboardService(
            CarRepository carRepository,
            MaintenanceRecordRepository maintenanceRepository,
            FuelRecordRepository fuelRepository,
            ReminderRepository reminderRepository,
            FuelRecordService fuelRecordService,
            ReminderService reminderService,
            TreeService treeService) {

        this.carRepository = carRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.fuelRepository = fuelRepository;
        this.reminderRepository = reminderRepository;
        this.fuelRecordService = fuelRecordService;
        this.reminderService = reminderService;
        this.treeService = treeService;
    }

    public Map<String, Object> getDashboard() {

        List<Car> cars = carRepository.findAll();

        List<MaintenanceRecord> maintenanceRecords =
                maintenanceRepository.findAll();

        List<FuelRecord> fuelRecords =
                fuelRepository.findAll();

        List<Reminder> reminders =
                reminderRepository.findAll();

        BigDecimal serviceCost = BigDecimal.ZERO;
        BigDecimal repairCost = BigDecimal.ZERO;
        BigDecimal fuelCost = BigDecimal.ZERO;
        BigDecimal totalLiters = BigDecimal.ZERO;

        for (MaintenanceRecord record : maintenanceRecords) {

            if ("SERVICE".equalsIgnoreCase(record.getType())) {
                serviceCost = serviceCost.add(record.getCost());

            } else if ("REPAIR".equalsIgnoreCase(record.getType())) {
                repairCost = repairCost.add(record.getCost());
            }
        }

        for (FuelRecord record : fuelRecords) {

            fuelCost = fuelCost.add(record.getTotalCost());
            totalLiters = totalLiters.add(record.getLiters());
        }

        BigDecimal maintenanceCost = serviceCost.add(repairCost);
        BigDecimal totalExpenses = maintenanceCost.add(fuelCost);

        long activeReminders = reminders.stream()
                .filter(r -> !r.isCompleted())
                .count();

        long overdueReminders = reminders.stream()
                .filter(r -> "OVERDUE".equals(
                        reminderService.getReminderStatus(r)))
                .count();

        long dueSoonReminders = reminders.stream()
                .filter(r -> "DUE_SOON".equals(
                        reminderService.getReminderStatus(r)))
                .count();

        Map<String, Object> dashboard = new LinkedHashMap<>();

        dashboard.put("totalCars", cars.size());
        dashboard.put("totalExpenses", totalExpenses);
        dashboard.put("totalMaintenanceCost", maintenanceCost);
        dashboard.put("totalServiceCost", serviceCost);
        dashboard.put("totalRepairCost", repairCost);
        dashboard.put("totalFuelCost", fuelCost);
        dashboard.put("totalLiters", totalLiters);
        dashboard.put("totalMaintenanceRecords", maintenanceRecords.size());
        dashboard.put("totalFuelRecords", fuelRecords.size());
        dashboard.put("totalReminders", reminders.size());
        dashboard.put("activeReminders", activeReminders);
        dashboard.put("overdueReminders", overdueReminders);
        dashboard.put("dueSoonReminders", dueSoonReminders);
        dashboard.put("averageConsumption", calculateAverageConsumption(cars));
        dashboard.put("monthlyExpenses", getMonthlyExpenses());
        dashboard.put("carSummaries", getCarSummaries());

        return dashboard;
    }

    private BigDecimal calculateAverageConsumption(List<Car> cars) {

        BigDecimal total = BigDecimal.ZERO;
        int validCars = 0;

        for (Car car : cars) {

            Number consumption =
                    fuelRecordService.getAverageConsumption(car.getId());

            if (consumption != null) {

                total = total.add(
                        new BigDecimal(consumption.toString())
                );

                validCars++;
            }
        }

        if (validCars == 0) {
            return null;
        }

        return total.divide(
                BigDecimal.valueOf(validCars),
                2,
                RoundingMode.HALF_UP
        );
    }

    public List<Map<String, Object>> getMonthlyExpenses() {

        List<MaintenanceRecord> maintenanceRecords =
                maintenanceRepository.findAll();

        List<FuelRecord> fuelRecords =
                fuelRepository.findAll();

        List<Map<String, Object>> monthlyExpenses =
                new ArrayList<>();

        YearMonth currentMonth = YearMonth.now();

        for (int i = 5; i >= 0; i--) {

            YearMonth month = currentMonth.minusMonths(i);

            BigDecimal serviceCost = BigDecimal.ZERO;
            BigDecimal repairCost = BigDecimal.ZERO;
            BigDecimal fuelCost = BigDecimal.ZERO;

            for (MaintenanceRecord record : maintenanceRecords) {

                if (YearMonth.from(record.getDate()).equals(month)) {

                    if ("SERVICE".equalsIgnoreCase(record.getType())) {

                        serviceCost = serviceCost.add(record.getCost());

                    } else if ("REPAIR".equalsIgnoreCase(record.getType())) {

                        repairCost = repairCost.add(record.getCost());
                    }
                }
            }

            for (FuelRecord record : fuelRecords) {

                if (YearMonth.from(record.getDate()).equals(month)) {

                    fuelCost = fuelCost.add(record.getTotalCost());
                }
            }

            Map<String, Object> monthData = new LinkedHashMap<>();

            monthData.put("month", month.toString());
            monthData.put("serviceCost", serviceCost);
            monthData.put("repairCost", repairCost);
            monthData.put("fuelCost", fuelCost);

            monthData.put(
                    "totalCost",
                    serviceCost.add(repairCost).add(fuelCost)
            );

            monthlyExpenses.add(monthData);
        }

        return monthlyExpenses;
    }

    public List<Map<String, Object>> getCarSummaries() {

        List<Map<String, Object>> summaries = new ArrayList<>();

        for (Car car : carRepository.findAll()) {

            var tree = treeService.getCarTree(car.getId());

            Map<String, Object> summary = new LinkedHashMap<>();

            summary.put("carId", car.getId());
            summary.put("brand", car.getBrand());
            summary.put("model", car.getModel());
            summary.put("registrationNumber", car.getRegistrationNumber());
            summary.put("manufacturingYear", car.getManufacturingYear());
            summary.put("fuelType", car.getFuelType());
            summary.put("mileage", car.getMileage());
            summary.put("totalExpenses", tree.getTotalCost());
            summary.put("recordCount", tree.getRecordCount());

            summary.put(
                    "totalFuelCost",
                    fuelRecordService.getTotalFuelCost(car.getId())
            );

            summary.put(
                    "averageConsumption",
                    fuelRecordService.getAverageConsumption(car.getId())
            );

            summaries.add(summary);
        }

        return summaries;
    }
}
