package com.acme.hr.timeoff.api;

import com.acme.hr.shared.id.EmployeeId;

import java.util.List;

/**
 * Public contract of the Time Off module.
 */
public interface TimeOffApi {

    List<BalanceView> balances(EmployeeId employeeId);
}
