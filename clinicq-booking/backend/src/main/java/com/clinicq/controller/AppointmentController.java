package com.clinicq.controller;

import com.clinicq.dto.CreateAppointmentRequest;
import com.clinicq.model.Appointment;
import com.clinicq.model.RescheduleHistory;
import com.clinicq.service.AppointmentService;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
  private final AppointmentService appointmentService;

  public AppointmentController(AppointmentService appointmentService) {
    this.appointmentService = appointmentService;
  }

  @GetMapping
  public Map<String, List<Appointment>> listAppointments(
      @RequestParam(required = false) String status,
      @RequestParam(required = false) String patient,
      @RequestParam(required = false) String specialty) {
    return Map.of("appointments", appointmentService.listAppointments(status, patient, specialty));
  }

  @PostMapping("/{id}/check-in")
  public Map<String, Appointment> checkIn(@PathVariable Long id,
      @RequestBody(required = false) CheckInRequest request) {
    return Map.of("appointment", appointmentService.checkIn(id, request == null ? null : request.arrivalTime()));
  }

  @PostMapping("/{id}/reschedule")
  public AppointmentService.RescheduleResult reschedule(@PathVariable Long id,
      @RequestBody(required = false) RescheduleRequest request) {
    String date = request == null ? null : request.newDate();
    String time = request == null ? null : request.newStartTime();
    return appointmentService.reschedule(id, date, time);
  }

  @GetMapping("/{id}/history")
  public Map<String, List<RescheduleHistory>> history(@PathVariable Long id) {
    return Map.of("history", appointmentService.history(id));
  }

  public record CheckInRequest(String arrivalTime) {}
  public record RescheduleRequest(String newDate, String newStartTime) {}

  @PostMapping
  public ResponseEntity<Map<String, Appointment>> createAppointment(@RequestBody CreateAppointmentRequest request) {
    Appointment created = appointmentService.createAppointment(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("appointment", created));
  }
}
