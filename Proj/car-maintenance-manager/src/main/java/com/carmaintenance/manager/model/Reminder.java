
package com.carmaintenance.manager.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Entity
@Table(name = "reminders")
public class Reminder {

    public enum ReminderType {
        INSURANCE,
        TECHNICAL_INSPECTION,
        ROAD_TAX,
        SERVICE,
        OIL_CHANGE,
        OTHER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReminderType type;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @NotNull
    @Column(nullable = false)
    private LocalDate dueDate;

    @PositiveOrZero
    private Long dueMileage;

    @Column(nullable = false)
    private Boolean completed = false;

    public Reminder() {
    }

    public Reminder(Car car,
                    ReminderType type,
                    String title,
                    String description,
                    LocalDate dueDate,
                    Long dueMileage,
                    Boolean completed) {

        this.car = car;
        this.type = type;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.dueMileage = dueMileage;
        this.completed = Boolean.TRUE.equals(completed);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public ReminderType getType() {
        return type;
    }

    public void setType(ReminderType type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Long getDueMileage() {
        return dueMileage;
    }

    public void setDueMileage(Long dueMileage) {
        this.dueMileage = dueMileage;
    }

    public Boolean isCompleted() {
        return Boolean.TRUE.equals(completed);
    }

    public void setCompleted(Boolean completed) {
        this.completed = Boolean.TRUE.equals(completed);
    }
}
