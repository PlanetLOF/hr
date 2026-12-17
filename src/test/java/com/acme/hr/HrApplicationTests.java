package com.acme.hr;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

import static org.assertj.core.api.Assertions.assertThat;

class HrApplicationTests {

    static final ApplicationModules MODULES = ApplicationModules.of(HrApplication.class);

    @Test
    void verifiesModularStructure() {
        MODULES.verify();
    }

    @Test
    void containsTheBusinessModules() {
        assertThat(MODULES.stream().map(module -> module.getBasePackage().getName()))
                .contains("com.acme.hr.employees", "com.acme.hr.attendance", "com.acme.hr.timeoff",
                        "com.acme.hr.payroll", "com.acme.hr.recruitment",
                        "com.acme.hr.reporting", "com.acme.hr.notification");
    }
}
