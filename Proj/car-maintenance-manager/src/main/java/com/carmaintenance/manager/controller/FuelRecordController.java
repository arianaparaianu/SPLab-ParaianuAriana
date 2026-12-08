
package com.carmaintenance.manager.controller;

import com.carmaintenance.manager.model.FuelRecord;
import com.carmaintenance.manager.service.FuelRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/api/fuel")
public class FuelRecordController {

    private final FuelRecordService fuelRecordService;

    public FuelRecordController(
            FuelRecordService fuelRecordService) {

        this.fuelRecordService = fuelRecordService;
    }

    @GetMapping
    public List<FuelRecord> getAllRecords() {
        return fuelRecordService.getAllRecords();
    }

    @GetMapping("/{id}")
    public FuelRecord getRecordById(
            @PathVariable Long id) {

        return fuelRecordService.getRecordById(id);
    }

    @GetMapping("/car/{carId}")
    public List<FuelRecord> getRecordsByCar(
            @PathVariable Long carId) {

        return fuelRecordService.getRecordsByCar(carId);
    }

    @PostMapping("/car/{carId}")
    @ResponseStatus(HttpStatus.CREATED)
    public FuelRecord addRecord(
            @PathVariable Long carId,
            @Valid @RequestBody FuelRecord record) {

        return fuelRecordService.addRecord(carId, record);
    }

    @PutMapping("/{id}")
    public FuelRecord updateRecord(
            @PathVariable Long id,
            @Valid @RequestBody FuelRecord record) {

        return fuelRecordService.updateRecord(id, record);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecord(@PathVariable Long id) {

        fuelRecordService.deleteRecord(id);
    }

    @GetMapping("/car/{carId}/summary")
    public Map<String, Object> getFuelSummary(
            @PathVariable Long carId) {

        Map<String, Object> summary = new LinkedHashMap<>();

        summary.put("carId", carId);

        summary.put("totalFuelCost",
                fuelRecordService.getTotalFuelCost(carId));

        summary.put("totalLiters",
                fuelRecordService.getTotalLiters(carId));

        summary.put("averageConsumption",
                fuelRecordService.getAverageConsumption(carId));

        return summary;
    }
}
