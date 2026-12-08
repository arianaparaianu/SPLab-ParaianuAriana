
package com.carmaintenance.manager.repository;

import com.carmaintenance.manager.model.MaintenanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceRecordRepository
        extends JpaRepository<MaintenanceRecord, Long> {

    List<MaintenanceRecord> findByCarIdOrderByDateDesc(Long carId);

    List<MaintenanceRecord> findByCarIdAndTypeOrderByDateDesc(
            Long carId, String type);

    boolean existsByCarId(Long carId);

    void deleteByCarId(Long carId);
}
