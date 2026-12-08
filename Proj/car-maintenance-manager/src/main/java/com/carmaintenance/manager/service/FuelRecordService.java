
package com.carmaintenance.manager.service;

import com.carmaintenance.manager.model.Car;
import com.carmaintenance.manager.model.FuelRecord;
import com.carmaintenance.manager.repository.CarRepository;
import com.carmaintenance.manager.repository.FuelRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
public class FuelRecordService {

    private final FuelRecordRepository fuelRecordRepository;
    private final CarRepository carRepository;

    public FuelRecordService(
            FuelRecordRepository fuelRecordRepository,
            CarRepository carRepository) {

        this.fuelRecordRepository = fuelRecordRepository;
        this.carRepository = carRepository;
    }

    public List<FuelRecord> getAllRecords() {
        return fuelRecordRepository.findAll();
    }

    public List<FuelRecord> getRecordsByCar(Long carId) {
        getCar(carId);

        return fuelRecordRepository
                .findByCarIdOrderByDateDesc(carId);
    }

    public FuelRecord getRecordById(Long id) {
        return fuelRecordRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Fuel record not found with ID: " + id
                ));
    }

    public FuelRecord addRecord(Long carId, FuelRecord record) {

        Car car = getCar(carId);

        record.setId(null);
        record.setCar(car);

        calculateTotalCost(record);
        updateCarMileage(car, record.getMileage());

        return fuelRecordRepository.save(record);
    }

    public FuelRecord updateRecord(
            Long id, FuelRecord updatedRecord) {

        FuelRecord existingRecord = getRecordById(id);

        existingRecord.setDate(updatedRecord.getDate());
        existingRecord.setLiters(updatedRecord.getLiters());
        existingRecord.setPricePerLiter(
                updatedRecord.getPricePerLiter());
        existingRecord.setMileage(updatedRecord.getMileage());
        existingRecord.setFullTank(updatedRecord.isFullTank());
        existingRecord.setGasStation(updatedRecord.getGasStation());
        existingRecord.setNotes(updatedRecord.getNotes());

        calculateTotalCost(existingRecord);

        updateCarMileage(
                existingRecord.getCar(),
                existingRecord.getMileage()
        );

        return fuelRecordRepository.save(existingRecord);
    }

    public void deleteRecord(Long id) {
        FuelRecord record = getRecordById(id);

        fuelRecordRepository.delete(record);
    }

    public BigDecimal getTotalFuelCost(Long carId) {

        return getRecordsByCar(carId).stream()
                .map(FuelRecord::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalLiters(Long carId) {

        return getRecordsByCar(carId).stream()
                .map(FuelRecord::getLiters)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getAverageConsumption(Long carId) {

        getCar(carId);

        List<FuelRecord> records = fuelRecordRepository
                .findByCarIdOrderByMileageAscDateAscIdAsc(carId);

        Long previousFullMileage = null;

        BigDecimal intervalLiters = BigDecimal.ZERO;
        BigDecimal totalConsumedLiters = BigDecimal.ZERO;

        long totalDistance = 0;

        for (FuelRecord record : records) {

            if (previousFullMileage == null) {

                if (record.isFullTank()) {
                    previousFullMileage = record.getMileage();
                }

                continue;
            }

            intervalLiters = intervalLiters.add(
                    record.getLiters());

            if (record.isFullTank()) {

                long distance = record.getMileage()
                        - previousFullMileage;

                if (distance > 0) {

                    totalDistance += distance;

                    totalConsumedLiters = totalConsumedLiters
                            .add(intervalLiters);

                    previousFullMileage = record.getMileage();
                    intervalLiters = BigDecimal.ZERO;
                }
            }
        }

        if (totalDistance == 0) {
            return null;
        }

        return totalConsumedLiters
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(totalDistance),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    private void calculateTotalCost(FuelRecord record) {

        BigDecimal totalCost = record.getLiters()
                .multiply(record.getPricePerLiter())
                .setScale(2, RoundingMode.HALF_UP);

        record.setTotalCost(totalCost);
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
