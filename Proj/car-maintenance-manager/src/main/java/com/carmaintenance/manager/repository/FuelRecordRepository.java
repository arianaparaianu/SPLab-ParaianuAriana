
package com.carmaintenance.manager.repository;

import com.carmaintenance.manager.model.FuelRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FuelRecordRepository
        extends JpaRepository<FuelRecord, Long> {

    List<FuelRecord> findByCarIdOrderByDateDesc(Long carId);

    List<FuelRecord> findByCarIdOrderByMileageAscDateAscIdAsc(
            Long carId);

    boolean existsByCarId(Long carId);

    void deleteByCarId(Long carId);
}
