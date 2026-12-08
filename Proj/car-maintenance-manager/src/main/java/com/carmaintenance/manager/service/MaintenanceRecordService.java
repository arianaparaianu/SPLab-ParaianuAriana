
package com.carmaintenance.manager.service;

import com.carmaintenance.manager.model.Car;
import com.carmaintenance.manager.model.MaintenanceRecord;
import com.carmaintenance.manager.repository.CarRepository;
import com.carmaintenance.manager.repository.MaintenanceRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class MaintenanceRecordService {

    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final CarRepository carRepository;

    public MaintenanceRecordService(
            MaintenanceRecordRepository maintenanceRecordRepository,
            CarRepository carRepository) {

        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.carRepository = carRepository;
    }

    public List<MaintenanceRecord> getAllRecords() {
        return maintenanceRecordRepository.findAll();
    }

    public List<MaintenanceRecord> getRecordsByCar(Long carId) {
        getCar(carId);

        return maintenanceRecordRepository
                .findByCarIdOrderByDateDesc(carId);
    }

    public List<MaintenanceRecord> getRecordsByCarAndType(
            Long carId, String type) {

        getCar(carId);

        String normalizedType = type.trim()
                .toUpperCase(Locale.ROOT);

        if (!normalizedType.equals("SERVICE")
                && !normalizedType.equals("REPAIR")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Type must be SERVICE or REPAIR"
            );
        }

        return maintenanceRecordRepository
                .findByCarIdAndTypeOrderByDateDesc(
                        carId, normalizedType);
    }

    public MaintenanceRecord getRecordById(Long id) {
        return maintenanceRecordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Maintenance record not found with ID: " + id
                ));
    }

    public MaintenanceRecord addRecord(
            Long carId, MaintenanceRecord record) {

        Car car = getCar(carId);

        record.setId(null);
        record.setCar(car);

        updateCarMileage(car, record.getMileage());

        return maintenanceRecordRepository.save(record);
    }

    public MaintenanceRecord updateRecord(
            Long id, MaintenanceRecord updatedRecord) {

        MaintenanceRecord existingRecord = getRecordById(id);

        existingRecord.setType(updatedRecord.getType());
        existingRecord.setTitle(updatedRecord.getTitle());
        existingRecord.setDescription(updatedRecord.getDescription());
        existingRecord.setDate(updatedRecord.getDate());
        existingRecord.setCost(updatedRecord.getCost());
        existingRecord.setMileage(updatedRecord.getMileage());
        existingRecord.setWorkshop(updatedRecord.getWorkshop());

        updateCarMileage(
                existingRecord.getCar(),
                updatedRecord.getMileage()
        );

        return maintenanceRecordRepository.save(existingRecord);
    }

    public void deleteRecord(Long id) {
        MaintenanceRecord record = getRecordById(id);

        maintenanceRecordRepository.delete(record);
    }

    private Car getCar(Long carId) {
        return carRepository.findById(carId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Car not found with ID: " + carId
                ));
    }

    private void updateCarMileage(Car car, Long mileage) {
        if (mileage != null && mileage > car.getMileage()) {
            car.setMileage(mileage);
            carRepository.save(car);
        }
    }
}
