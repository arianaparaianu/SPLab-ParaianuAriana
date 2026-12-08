
package com.carmaintenance.manager.repository;

import com.carmaintenance.manager.model.Reminder;
import com.carmaintenance.manager.model.Reminder.ReminderType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReminderRepository
        extends JpaRepository<Reminder, Long> {

    List<Reminder> findByCarIdOrderByDueDateAsc(Long carId);

    List<Reminder> findByCarIdAndTypeOrderByDueDateAsc(
            Long carId, ReminderType type);

    List<Reminder> findByCarIdAndCompletedOrderByDueDateAsc(
            Long carId, boolean completed);

    List<Reminder> findByCompletedFalseOrderByDueDateAsc();

    List<Reminder> findAllByOrderByDueDateAsc();

    void deleteByCarId(Long carId);
}
