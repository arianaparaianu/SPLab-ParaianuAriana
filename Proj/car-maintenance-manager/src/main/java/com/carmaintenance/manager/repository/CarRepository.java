package com.carmaintenance.manager.repository;

import com.carmaintenance.manager.model.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {

    boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);
}
