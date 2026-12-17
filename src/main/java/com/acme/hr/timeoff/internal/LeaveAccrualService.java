package com.acme.hr.timeoff.internal;

import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.shared.id.EmployeeId;
import com.acme.hr.timeoff.domain.LeaveLedgerEntry;
import com.acme.hr.timeoff.domain.LeaveType;
import com.acme.hr.timeoff.domain.LedgerEntryType;
import com.acme.hr.timeoff.persistence.LeaveLedgerEntryRepository;
import com.acme.hr.timeoff.persistence.LeaveTypeRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;

/**
 * Monthly accrual of each leave type's annual entitlement.
 *
 * <p>Idempotent: the ledger reference {@code accrual:<employee>:<type>:<yyyy-MM>}
 * is unique, so a re-run (or a second instance) cannot double-accrue.
 */
@Service
public class LeaveAccrualService {

    static final ZoneId YANGON = ZoneId.of("Asia/Yangon");

    private final EmployeeApi employees;
    private final LeaveTypeRepository leaveTypes;
    private final LeaveLedgerEntryRepository ledger;

    public LeaveAccrualService(EmployeeApi employees, LeaveTypeRepository leaveTypes,
                               LeaveLedgerEntryRepository ledger) {
        this.employees = employees;
        this.leaveTypes = leaveTypes;
        this.ledger = ledger;
    }

    @Scheduled(cron = "0 0 1 1 * *", zone = "Asia/Yangon")
    public void accrueCurrentMonth() {
        accrue(LocalDate.now(YANGON).withDayOfMonth(1));
    }

    /**
     * Accrues one month of entitlement for every active employee and leave type.
     *
     * @param accrualDate first day of the month to accrue
     * @return number of ledger entries created
     */
    @Transactional
    public int accrue(LocalDate accrualDate) {
        String period = YearMonth.from(accrualDate).toString();
        int created = 0;
        for (LeaveType leaveType : leaveTypes.findByActiveTrueOrderByCode()) {
            BigDecimal monthly = leaveType.getAnnualEntitlementDays()
                    .divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
            if (monthly.signum() <= 0) {
                continue;
            }
            for (EmployeeId employeeId : employees.listActiveEmployeeIds()) {
                String reference = "accrual:%s:%s:%s".formatted(employeeId, leaveType.getId(), period);
                if (ledger.existsByReference(reference)) {
                    continue;
                }
                ledger.save(new LeaveLedgerEntry(employeeId.value(), leaveType.getId(),
                        LedgerEntryType.ACCRUAL, monthly, accrualDate, reference,
                        "Monthly accrual " + period));
                created++;
            }
        }
        return created;
    }
}
