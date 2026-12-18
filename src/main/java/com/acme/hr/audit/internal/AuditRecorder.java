package com.acme.hr.audit.internal;

import com.acme.hr.audit.domain.AuditEntry;
import com.acme.hr.audit.persistence.AuditEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Writes the append-only audit trail. Uses its own transaction so a
 * failed business request (rolled back) still leaves an audit record.
 */
@Service
public class AuditRecorder {

    private final AuditEntryRepository entries;

    public AuditRecorder(AuditEntryRepository entries) {
        this.entries = entries;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public AuditEntry record(String actor, String httpMethod, String path, int status) {
        return entries.save(new AuditEntry(actor, httpMethod, path, status));
    }
}
