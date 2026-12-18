package com.clinicq.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reschedule_history")
public class RescheduleHistory {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "appointment_id", nullable = false)
  private Appointment appointment;

  @Column(nullable = false)
  private LocalDate oldDate;

  @JsonFormat(pattern = "HH:mm")
  @Column(nullable = false)
  private LocalTime oldStartTime;

  @Column(nullable = false)
  private LocalDate newDate;

  @JsonFormat(pattern = "HH:mm")
  @Column(nullable = false)
  private LocalTime newStartTime;

  @Column(nullable = false)
  private int fee;

  @Column(nullable = false)
  private LocalDate performedOn;

  protected RescheduleHistory() {}

  public RescheduleHistory(Appointment appointment, LocalDate oldDate, LocalTime oldStartTime,
      LocalDate newDate, LocalTime newStartTime, int fee, LocalDate performedOn) {
    this.appointment = appointment;
    this.oldDate = oldDate;
    this.oldStartTime = oldStartTime;
    this.newDate = newDate;
    this.newStartTime = newStartTime;
    this.fee = fee;
    this.performedOn = performedOn;
  }

  public Long getId() { return id; }
  public LocalDate getOldDate() { return oldDate; }
  public LocalTime getOldStartTime() { return oldStartTime; }
  public LocalDate getNewDate() { return newDate; }
  public LocalTime getNewStartTime() { return newStartTime; }
  public int getFee() { return fee; }
  public LocalDate getPerformedOn() { return performedOn; }
}
