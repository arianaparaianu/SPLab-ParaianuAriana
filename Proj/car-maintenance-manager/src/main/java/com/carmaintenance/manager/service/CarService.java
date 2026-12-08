
package com.carmaintenance.manager.service;

import com.carmaintenance.manager.model.Car;
import com.carmaintenance.manager.repository.CarRepository;
import com.carmaintenance.manager.repository.MaintenanceRecordRepository;
import com.carmaintenance.manager.repository.FuelRecordRepository;
import com.carmaintenance.manager.repository.ReminderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final FuelRecordRepository fuelRecordRepository;
    private final ReminderRepository reminderRepository;

    public CarService(
            CarRepository carRepository,
            MaintenanceRecordRepository maintenanceRecordRepository,
            FuelRecordRepository fuelRecordRepository,
            ReminderRepository reminderRepository) {

        this.carRepository = carRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.fuelRecordRepository = fuelRecordRepository;
        this.reminderRepository = reminderRepository;
    }

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    public Car getCarById(Long id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Car not found with ID: " + id
                ));
    }

    public Car addCar(Car car) {

        String registrationNumber = car.getRegistrationNumber()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (carRepository.existsByRegistrationNumberIgnoreCase(
                registrationNumber)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration number already exists"
            );
        }

        car.setId(null);
        car.setRegistrationNumber(registrationNumber);

        return carRepository.save(car);
    }

    public Car updateCar(Long id, Car updatedCar) {

        Car existingCar = getCarById(id);

        String registrationNumber = updatedCar.getRegistrationNumber()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!existingCar.getRegistrationNumber()
                .equalsIgnoreCase(registrationNumber)
                && carRepository.existsByRegistrationNumberIgnoreCase(
                registrationNumber)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration number already exists"
            );
        }

        existingCar.setBrand(updatedCar.getBrand());
        existingCar.setModel(updatedCar.getModel());
        existingCar.setManufacturingYear(
                updatedCar.getManufacturingYear());
        existingCar.setRegistrationNumber(registrationNumber);
        existingCar.setFuelType(updatedCar.getFuelType());
        existingCar.setMileage(updatedCar.getMileage());
        existingCar.setColor(updatedCar.getColor());
        existingCar.setVin(updatedCar.getVin());

        return carRepository.save(existingCar);
    }

    @Transactional
    public void deleteCar(Long id) {

        Car car = getCarById(id);

        maintenanceRecordRepository.deleteByCarId(id);

        fuelRecordRepository.deleteByCarId(id);

        reminderRepository.deleteByCarId(id);

        carRepository.delete(car);
    }
}
