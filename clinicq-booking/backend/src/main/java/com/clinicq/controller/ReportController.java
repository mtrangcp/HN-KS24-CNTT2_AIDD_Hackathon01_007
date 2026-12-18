package com.clinicq.controller;

import com.clinicq.service.AppointmentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
  private final AppointmentService service;

  public ReportController(AppointmentService service) {
    this.service = service;
  }

  @GetMapping("/doctors")
  public AppointmentService.DoctorReport doctors(@RequestParam(required = false) String from,
      @RequestParam(required = false) String to) {
    return service.doctorReport(from, to);
  }
}
