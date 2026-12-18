package com.clinicq.service;

import com.clinicq.dto.CreateAppointmentRequest;
import com.clinicq.exception.ApiException;
import com.clinicq.model.Appointment;
import com.clinicq.model.AppointmentStatus;
import com.clinicq.model.Doctor;
import com.clinicq.model.Specialty;
import com.clinicq.model.RescheduleHistory;
import com.clinicq.repository.AppointmentRepository;
import com.clinicq.repository.DoctorRepository;
import com.clinicq.repository.RescheduleHistoryRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {
  public static final LocalTime MORNING_FIRST_SLOT = LocalTime.of(8, 0);
  public static final LocalTime MORNING_LAST_SLOT = LocalTime.of(11, 30);
  public static final LocalTime AFTERNOON_FIRST_SLOT = LocalTime.of(13, 30);
  public static final LocalTime AFTERNOON_LAST_SLOT = LocalTime.of(16, 30);
  /** Every status except CANCELLED keeps the doctor's slot. */
  private static final List<AppointmentStatus> SLOT_HOLDING_STATUSES =
      List.of(AppointmentStatus.BOOKED, AppointmentStatus.CHECKED_IN, AppointmentStatus.COMPLETED);

  private final AppointmentRepository appointmentRepository;
  private final DoctorRepository doctorRepository;
  private final RescheduleHistoryRepository historyRepository;
  private final String configuredToday;

  public AppointmentService(
      AppointmentRepository appointmentRepository,
      DoctorRepository doctorRepository,
      RescheduleHistoryRepository historyRepository,
      @Value("${clinicq.today:2026-12-23}") String configuredToday) {
    this.appointmentRepository = appointmentRepository;
    this.doctorRepository = doctorRepository;
    this.historyRepository = historyRepository;
    this.configuredToday = configuredToday;
  }

  public LocalDate getToday() {
    return LocalDate.parse(configuredToday);
  }

  public LocalDate parseStrictDate(String rawDate, String fieldName) {
    if (rawDate == null || !rawDate.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " must be a valid YYYY-MM-DD date");
    }
    try {
      return LocalDate.parse(rawDate);
    } catch (DateTimeParseException ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " is not a valid calendar date");
    }
  }

  /** Any real clock time written as HH:mm (00:00 - 23:59). */
  public LocalTime parseClockTime(String rawTime, String fieldName) {
    if (rawTime == null || !rawTime.matches("^\\d{2}:\\d{2}$")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " must be a valid HH:mm time");
    }
    try {
      return LocalTime.parse(rawTime);
    } catch (DateTimeParseException ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " is not a valid time");
    }
  }

  /** A slot starts at :00 or :30, from 08:00 to 11:30 or from 13:30 to 16:30, and lasts 30 minutes. */
  public LocalTime parseSlotTime(String rawTime, String fieldName) {
    LocalTime time = parseClockTime(rawTime, fieldName);
    boolean onGrid = time.getMinute() == 0 || time.getMinute() == 30;
    boolean morning = !time.isBefore(MORNING_FIRST_SLOT) && !time.isAfter(MORNING_LAST_SLOT);
    boolean afternoon = !time.isBefore(AFTERNOON_FIRST_SLOT) && !time.isAfter(AFTERNOON_LAST_SLOT);
    if (!onGrid || !(morning || afternoon)) {
      throw new ApiException(HttpStatus.BAD_REQUEST,
          fieldName + " must be a slot at :00 or :30, 08:00-11:30 or 13:30-16:30");
    }
    return time;
  }

  public List<Doctor> listDoctors() {
    return doctorRepository.findAllByOrderByIdAsc();
  }

  public List<Appointment> listAppointments(String statusFilter, String patientFilter, String specialtyFilter) {
    AppointmentStatus status = null;
    if (statusFilter != null && !statusFilter.isEmpty()) {
      try {
        status = AppointmentStatus.valueOf(statusFilter);
      } catch (IllegalArgumentException ex) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid status filter");
      }
    }

    Specialty specialty = null;
    if (specialtyFilter != null && !specialtyFilter.isEmpty()) {
      try {
        specialty = Specialty.valueOf(specialtyFilter);
      } catch (IllegalArgumentException ex) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid specialty filter");
      }
    }
    String patient = patientFilter == null ? "" : patientFilter.strip().toLowerCase(Locale.ROOT);
    List<Appointment> appointments = appointmentRepository.findAllByOrderByIdAsc();
    if (status != null) {
      final AppointmentStatus targetStatus = status;
      appointments = appointments.stream().filter(a -> a.getStatus() == targetStatus).toList();
    }
    if (!patient.isEmpty()) {
      appointments = appointments.stream()
          .filter(a -> a.getPatientName().toLowerCase(Locale.ROOT).contains(patient))
          .toList();
    }
    if (specialty != null) {
      Specialty target = specialty;
      appointments = appointments.stream().filter(a -> a.getDoctor().getSpecialty() == target).toList();
    }
    return appointments;
  }

  @Transactional
  public Appointment checkIn(Long id, String rawArrivalTime) {
    LocalTime arrival = parseClockTime(rawArrivalTime, "arrivalTime");
    Appointment appointment = lockAppointment(id, AppointmentStatus.BOOKED);
    if (!appointment.getAppointmentDate().equals(getToday())) {
      throw new ApiException(HttpStatus.CONFLICT, "Check-in is only allowed on the appointment date");
    }
    if (arrival.isAfter(appointment.getStartTime().plusMinutes(15))) {
      throw new ApiException(HttpStatus.CONFLICT,
          "Arrival is more than 15 minutes late. Check available slots to reschedule.");
    }
    appointment.setArrivalTime(arrival);
    appointment.setStatus(AppointmentStatus.CHECKED_IN);
    return appointment;
  }

  private Appointment lockAppointment(Long id, AppointmentStatus expectedStatus) {
    Appointment appointment = appointmentRepository.findForUpdate(id)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Appointment not found"));
    if (appointment.getStatus() != expectedStatus) {
      throw new ApiException(HttpStatus.CONFLICT, "Appointment must be " + expectedStatus);
    }
    return appointment;
  }

  private boolean hasConflict(Long doctorId, LocalDate date, LocalTime startTime) {
    return !appointmentRepository
        .findByDoctorIdAndAppointmentDateAndStartTimeAndStatusIn(doctorId, date, startTime, SLOT_HOLDING_STATUSES)
        .isEmpty();
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public Appointment createAppointment(CreateAppointmentRequest request) {
    if (request == null || request.getPatientName() == null || request.getPatientName().isBlank()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "patientName is required");
    }
    if (request.getDoctorId() == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "doctorId is required");
    }
    Doctor doctor = doctorRepository.findForUpdate(request.getDoctorId())
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Doctor not found"));
    LocalDate appointmentDate = parseStrictDate(request.getAppointmentDate(), "appointmentDate");
    LocalTime startTime = parseSlotTime(request.getStartTime(), "startTime");
    if (appointmentDate.isBefore(getToday())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "appointmentDate cannot be in the past");
    }
    if (hasConflict(doctor.getId(), appointmentDate, startTime)) {
      throw new ApiException(HttpStatus.CONFLICT, "Doctor already has an appointment in this slot");
    }

    Appointment appointment = new Appointment();
    appointment.setDoctor(doctor);
    appointment.setPatientName(request.getPatientName().trim());
    appointment.setAppointmentDate(appointmentDate);
    appointment.setStartTime(startTime);
    appointment.setConsultationFee(doctor.getConsultationFee());
    appointment.setStatus(AppointmentStatus.BOOKED);
    return appointmentRepository.save(appointment);
  }
  @Transactional(isolation = Isolation.READ_COMMITTED)
  public RescheduleResult reschedule(Long id, String rawDate, String rawTime) {
    Appointment appointment = lockAppointment(id, AppointmentStatus.BOOKED);
    LocalDate today = getToday();
    LocalDate oldDate = appointment.getAppointmentDate();
    LocalTime oldTime = appointment.getStartTime();
    if (oldDate.isBefore(today)) {
      throw new ApiException(HttpStatus.CONFLICT, "The appointment date has passed");
    }
    LocalDate date = parseStrictDate(rawDate, "newDate");
    LocalTime time = parseSlotTime(rawTime, "newStartTime");
    if (!date.isAfter(today) || date.isAfter(today.plusDays(14))) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "newDate must be between tomorrow and 14 days from today");
    }
    if (date.equals(oldDate) && time.equals(oldTime)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "The appointment already has this date and time");
    }
    if (appointment.getRescheduleCount() >= 2) {
      throw new ApiException(HttpStatus.CONFLICT, "Maximum of two reschedules reached");
    }

    Long doctorId = appointment.getDoctor().getId();
    // Use the same doctor-row lock as create before checking the destination slot.
    doctorRepository.findForUpdate(doctorId).orElseThrow();
    if (hasConflict(doctorId, date, time)) {
      throw new ApiException(HttpStatus.CONFLICT, "Doctor already has an appointment in this slot");
    }

    long noticeDays = ChronoUnit.DAYS.between(today, oldDate);
    int percent = noticeDays == 0 ? 30 : noticeDays <= 2 ? 15 : 0;
    int fee = roundPercentToThousand(appointment.getConsultationFee(), percent);
    historyRepository.save(new RescheduleHistory(appointment, oldDate, oldTime, date, time, fee, today));
    appointment.setAppointmentDate(date);
    appointment.setStartTime(time);
    appointment.setRescheduleCount(appointment.getRescheduleCount() + 1);
    appointment.setRescheduleFee(currencyAmount((long) appointment.getRescheduleFee() + fee));
    return new RescheduleResult(appointment, fee, historyRepository.findByAppointmentIdOrderById(id));
  }

  @Transactional(readOnly = true)
  public List<RescheduleHistory> history(Long id) {
    if (!appointmentRepository.existsById(id)) {
      throw new ApiException(HttpStatus.NOT_FOUND, "Appointment not found");
    }
    return historyRepository.findByAppointmentIdOrderById(id);
  }

  @Transactional
  public Appointment complete(Long id, int serviceFee, String discountCode) {
    Appointment appointment = lockAppointment(id, AppointmentStatus.CHECKED_IN);
    long base = (long) appointment.getConsultationFee() + serviceFee;
    boolean hasDiscount = discountCode != null && !discountCode.isEmpty();
    if (hasDiscount && !discountCode.equals("HEALTH10")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid discount code");
    }
    int discount = hasDiscount ? Math.min(50_000, roundPercentToThousand(base, 10)) : 0;
    int total = currencyAmount(base + appointment.getRescheduleFee() - discount);
    appointment.setServiceFee(serviceFee);
    appointment.setDiscountCode(hasDiscount ? discountCode : null);
    appointment.setDiscountAmount(discount);
    appointment.setTotalAmount(total);
    appointment.setCompletedDate(getToday());
    appointment.setStatus(AppointmentStatus.COMPLETED);
    return appointment;
  }

  @Transactional(readOnly = true)
  public DoctorReport doctorReport(String rawFrom, String rawTo) {
    LocalDate from = parseStrictDate(rawFrom, "from");
    LocalDate to = parseStrictDate(rawTo, "to");
    if (from.isAfter(to)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "from must not be after to");
    }

    Map<Long, DoctorTotals> totals = new HashMap<>();
    List<AppointmentStatus> reportStatuses = List.of(AppointmentStatus.COMPLETED, AppointmentStatus.CANCELLED);
    for (Appointment appointment : appointmentRepository.findByAppointmentDateBetweenAndStatusIn(from, to, reportStatuses)) {
      DoctorTotals total = totals.computeIfAbsent(appointment.getDoctor().getId(), id -> new DoctorTotals());
      if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
        total.completed++;
        total.revenue += appointment.getTotalAmount();
      } else {
        total.cancelled++;
      }
    }
    List<DoctorReportRow> rows = listDoctors().stream()
        .map(doctor -> {
          DoctorTotals total = totals.getOrDefault(doctor.getId(), new DoctorTotals());
          return new DoctorReportRow(doctor.getId(), doctor.getName(), doctor.getSpecialty(),
              total.completed, total.cancelled, total.revenue);
        })
        .toList();
    return new DoctorReport(from, to, rows);
  }

  private static class DoctorTotals {
    private long completed;
    private long cancelled;
    private long revenue;
  }

  public record DoctorReport(LocalDate from, LocalDate to, List<DoctorReportRow> doctors) {}
  public record DoctorReportRow(Long doctorId, String doctorName, Specialty specialty,
      long completedCount, long cancelledCount, long revenue) {}

  private static int roundPercentToThousand(long base, int percent) {
    return currencyAmount((base * percent + 50_000) / 100_000 * 1_000);
  }

  private static int currencyAmount(long amount) {
    if (amount < 0 || amount > Integer.MAX_VALUE) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Amount exceeds the supported VND range");
    }
    return (int) amount;
  }

  public record RescheduleResult(Appointment appointment, int fee, List<RescheduleHistory> history) {}
}
