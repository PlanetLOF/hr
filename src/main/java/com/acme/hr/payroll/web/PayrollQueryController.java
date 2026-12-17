package com.acme.hr.payroll.web;

import com.acme.hr.employees.api.EmployeeApi;
import com.acme.hr.employees.api.EmployeeView;
import com.acme.hr.payroll.domain.PayRun;
import com.acme.hr.payroll.domain.Payslip;
import com.acme.hr.payroll.internal.PayRunService;
import com.acme.hr.payroll.internal.PayrollInputService;
import com.acme.hr.shared.id.EmployeeId;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payroll")
public class PayrollQueryController {

    private final PayRunService payRuns;
    private final PayrollInputService inputs;
    private final EmployeeApi employees;

    public PayrollQueryController(PayRunService payRuns, PayrollInputService inputs,
                                  EmployeeApi employees) {
        this.payRuns = payRuns;
        this.inputs = inputs;
        this.employees = employees;
    }

    @GetMapping("/payslips/{id}")
    @PreAuthorize("hasAnyRole('HR_ADMIN','PAYROLL_ADMIN')")
    public PayrollViews.PayslipView payslip(@PathVariable UUID id) {
        return PayrollViews.PayslipView.from(payRuns.payslip(id));
    }

    @GetMapping(value = "/payslips/{id}/document", produces = MediaType.TEXT_HTML_VALUE)
    @PreAuthorize("hasAnyRole('HR_ADMIN','PAYROLL_ADMIN')")
    public ResponseEntity<String> payslipDocument(@PathVariable UUID id) {
        Payslip payslip = payRuns.payslip(id);
        PayRun run = payRuns.get(payslip.getPayRunId());
        EmployeeView employee = employees.findById(EmployeeId.of(payslip.getEmployeeId())).orElse(null);
        String html = PayslipDocuments.html(payslip, run.getPeriodStart(), run.getPeriodEnd(),
                employee, "Acme Myanmar Co., Ltd.");
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }

    @GetMapping("/employees/{employeeId}/inputs")
    @PreAuthorize("hasAnyRole('HR_ADMIN','PAYROLL_ADMIN')")
    public PayrollViews.EmployeeInputsView inputs(@PathVariable UUID employeeId) {
        return new PayrollViews.EmployeeInputsView(employeeId,
                inputs.attendanceInputs(employeeId).stream()
                        .map(PayrollViews.AttendanceInputView::from).toList(),
                inputs.leaveInputs(employeeId).stream()
                        .map(PayrollViews.LeaveInputView::from).toList());
    }
}
