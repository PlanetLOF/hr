package com.acme.hr.timeoff.internal;

import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import com.acme.hr.shared.id.EmployeeId;
import com.acme.hr.timeoff.api.BalanceView;
import com.acme.hr.timeoff.api.TimeOffApi;
import com.acme.hr.timeoff.api.TimeOffRequestStatus;
import com.acme.hr.timeoff.api.TimeOffRequestView;
import com.acme.hr.timeoff.api.TimeOffApproved;
import com.acme.hr.timeoff.api.TimeOffCancelled;
import com.acme.hr.timeoff.domain.LeaveLedgerEntry;
import com.acme.hr.timeoff.domain.LeaveType;
import com.acme.hr.timeoff.domain.LedgerEntryType;
import com.acme.hr.timeoff.domain.TimeOffRequest;
import com.acme.hr.timeoff.domain.WorkingDays;
import com.acme.hr.timeoff.persistence.LeaveLedgerEntryRepository;
import com.acme.hr.timeoff.persistence.LeaveTypeRepository;
import com.acme.hr.timeoff.persistence.TimeOffRequestRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Request workflow and balance ledger for time off.
 */
@Service
@Transactional
public class TimeOffService implements TimeOffApi {

    private static final List<TimeOffRequestStatus> BLOCKING_STATUSES =
            List.of(TimeOffRequestStatus.SUBMITTED, TimeOffRequestStatus.APPROVED);

    private final TimeOffRequestRepository requests;
    private final LeaveLedgerEntryRepository ledger;
    private final LeaveTypeRepository leaveTypes;
    private final EmployeeApi employees;
    private final ApplicationEventPublisher events;

    public TimeOffService(TimeOffRequestRepository requests, LeaveLedgerEntryRepository ledger,
                          LeaveTypeRepository leaveTypes, EmployeeApi employees,
                          ApplicationEventPublisher events) {
        this.requests = requests;
        this.ledger = ledger;
        this.leaveTypes = leaveTypes;
        this.employees = employees;
        this.events = events;
    }

    public TimeOffRequestView submit(UUID employeeId, UUID leaveTypeId, LocalDate startDate,
                                     LocalDate endDate, String reason) {
        if (!employees.isActiveEmployee(EmployeeId.of(employeeId))) {
            throw new BusinessRuleException("Employee %s is not active".formatted(employeeId));
        }
        LeaveType leaveType = requireLeaveType(leaveTypeId);
        if (!leaveType.isActive()) {
            throw new BusinessRuleException("Leave type %s is inactive".formatted(leaveType.getCode()));
        }
        BigDecimal days = WorkingDays.between(startDate, endDate);
        if (requests.countOverlapping(employeeId, startDate, endDate, BLOCKING_STATUSES) > 0) {
            throw new BusinessRuleException(
                    "A pending or approved request already covers this period");
        }
        BigDecimal available = availableDays(employeeId, leaveTypeId);
        if (available.compareTo(days) < 0) {
            throw new BusinessRuleException(
                    "Insufficient balance: requested %s day(s), available %s".formatted(days, available));
        }
        TimeOffRequest request = TimeOffRequest.submit(employeeId, leaveTypeId, startDate, endDate,
                days, reason, Instant.now());
        requests.save(request);
        return toView(request);
    }

    public TimeOffRequestView approve(UUID requestId, String approver) {
        TimeOffRequest request = requireRequest(requestId);
        request.approve(approver, Instant.now());
        LeaveType leaveType = requireLeaveType(request.getLeaveTypeId());

        ledger.save(new LeaveLedgerEntry(request.getEmployeeId(), request.getLeaveTypeId(),
                LedgerEntryType.USAGE, request.getDays().negate(), request.getStartDate(),
                usageReference(requestId), "Approved time off"));

        events.publishEvent(new TimeOffApproved(EmployeeId.of(request.getEmployeeId()), requestId,
                request.getLeaveTypeId(), request.getStartDate(), request.getEndDate(),
                request.getDays(), leaveType.isPaid(), Instant.now()));
        return toView(request);
    }

    public TimeOffRequestView reject(UUID requestId, String approver) {
        TimeOffRequest request = requireRequest(requestId);
        request.reject(approver, Instant.now());
        return toView(request);
    }

    public TimeOffRequestView cancel(UUID requestId, String actor) {
        TimeOffRequest request = requireRequest(requestId);
        boolean wasApproved = request.cancel(actor, Instant.now());
        if (wasApproved) {
            ledger.save(new LeaveLedgerEntry(request.getEmployeeId(), request.getLeaveTypeId(),
                    LedgerEntryType.ADJUSTMENT, request.getDays(), request.getStartDate(),
                    cancellationReference(requestId), "Time off cancelled"));
            events.publishEvent(new TimeOffCancelled(EmployeeId.of(request.getEmployeeId()),
                    requestId, request.getDays(), true, Instant.now()));
        }
        return toView(request);
    }

    public LeaveLedgerEntry adjust(UUID employeeId, UUID leaveTypeId, BigDecimal days,
                                   LocalDate effectiveDate, String note) {
        employees.findById(EmployeeId.of(employeeId))
                .orElseThrow(() -> NotFoundException.of("Employee", employeeId));
        requireLeaveType(leaveTypeId);
        return ledger.save(new LeaveLedgerEntry(employeeId, leaveTypeId,
                LedgerEntryType.ADJUSTMENT, days, effectiveDate, null, note));
    }

    @Transactional(readOnly = true)
    public TimeOffRequestView get(UUID requestId) {
        return toView(requireRequest(requestId));
    }

    @Transactional(readOnly = true)
    public Page<TimeOffRequestView> requests(UUID employeeId, TimeOffRequestStatus status,
                                             int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "requestedAt"));
        Page<TimeOffRequest> result;
        if (employeeId != null && status != null) {
            result = requests.findByEmployeeIdAndStatus(employeeId, status, pageable);
        } else if (employeeId != null) {
            result = requests.findByEmployeeId(employeeId, pageable);
        } else if (status != null) {
            result = requests.findByStatus(status, pageable);
        } else {
            result = requests.findAll(pageable);
        }
        return result.map(TimeOffService::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BalanceView> balances(EmployeeId employeeId) {
        Map<UUID, BigDecimal> totals = ledger.sumDaysByLeaveType(employeeId.value()).stream()
                .collect(Collectors.toMap(
                        LeaveLedgerEntryRepository.LeaveTypeTotal::getLeaveTypeId,
                        LeaveLedgerEntryRepository.LeaveTypeTotal::getDays));
        return leaveTypes.findByActiveTrueOrderByCode().stream()
                .map(type -> {
                    BigDecimal balance = totals.getOrDefault(type.getId(), BigDecimal.ZERO);
                    BigDecimal pending = requests.sumDays(employeeId.value(), type.getId(),
                            TimeOffRequestStatus.SUBMITTED);
                    return new BalanceView(type.getId(), type.getCode(), type.getName(),
                            type.isPaid(), balance, pending, balance.subtract(pending));
                })
                .toList();
    }

    private BigDecimal availableDays(UUID employeeId, UUID leaveTypeId) {
        BigDecimal balance = ledger.sumDays(employeeId, leaveTypeId);
        BigDecimal pending = requests.sumDays(employeeId, leaveTypeId, TimeOffRequestStatus.SUBMITTED);
        return balance.subtract(pending);
    }

    private TimeOffRequest requireRequest(UUID requestId) {
        return requests.findById(requestId)
                .orElseThrow(() -> NotFoundException.of("Time off request", requestId));
    }

    private LeaveType requireLeaveType(UUID leaveTypeId) {
        return leaveTypes.findById(leaveTypeId)
                .orElseThrow(() -> NotFoundException.of("Leave type", leaveTypeId));
    }

    private static String usageReference(UUID requestId) {
        return "timeoff-usage:" + requestId;
    }

    private static String cancellationReference(UUID requestId) {
        return "timeoff-cancel:" + requestId;
    }

    private static TimeOffRequestView toView(TimeOffRequest request) {
        return new TimeOffRequestView(request.getId(), EmployeeId.of(request.getEmployeeId()),
                request.getLeaveTypeId(), request.getStartDate(), request.getEndDate(),
                request.getDays(), request.getReason(), request.getStatus(),
                request.getRequestedAt(), request.getDecidedBy(), request.getDecidedAt());
    }
}
