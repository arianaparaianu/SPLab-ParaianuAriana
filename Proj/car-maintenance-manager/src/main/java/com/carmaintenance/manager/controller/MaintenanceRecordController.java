package com.carmaintenance.manager.controller;

import com.carmaintenance.manager.model.MaintenanceRecord;
import com.carmaintenance.manager.service.MaintenanceRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceRecordController {

    private final MaintenanceRecordService maintenanceRecordService;

    public MaintenanceRecordController(
            MaintenanceRecordService maintenanceRecordService) {
        this.maintenanceRecordService = maintenanceRecordService;
    }

    @GetMapping
    public List<MaintenanceRecord> getAllRecords() {
        return maintenanceRecordService.getAllRecords();
    }

    @GetMapping("/{id}")
    public MaintenanceRecord getRecordById(
            @PathVariable Long id) {
        return maintenanceRecordService.getRecordById(id);
    }

    @GetMapping("/car/{carId}")
    public List<MaintenanceRecord> getRecordsByCar(
            @PathVariable Long carId,
            @RequestParam(required = false) String type) {

        if (type != null && !type.isBlank()) {
            return maintenanceRecordService
                    .getRecordsByCarAndType(carId, type);
        }

        return maintenanceRecordService.getRecordsByCar(carId);
    }

    @PostMapping("/car/{carId}")
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceRecord addRecord(
            @PathVariable Long carId,
            @Valid @RequestBody MaintenanceRecord record) {
        return maintenanceRecordService.addRecord(carId, record);
    }

    @PutMapping("/{id}")
    public MaintenanceRecord updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody MaintenanceRecord record) {
        return maintenanceRecordService.updateRecord(id, record);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecord(@PathVariable Long id) {
        maintenanceRecordService.deleteRecord(id);
    }
}
