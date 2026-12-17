package com.acme.hr.employees.internal;

import com.acme.hr.employees.domain.Location;
import com.acme.hr.employees.domain.OrgUnit;
import com.acme.hr.employees.domain.Position;
import com.acme.hr.employees.persistence.LocationRepository;
import com.acme.hr.employees.persistence.OrgUnitRepository;
import com.acme.hr.employees.persistence.PositionRepository;
import com.acme.hr.shared.error.BusinessRuleException;
import com.acme.hr.shared.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Maintains the reference data employees are assigned to.
 */
@Service
@Transactional
public class ReferenceDataService {

    private final OrgUnitRepository orgUnits;
    private final PositionRepository positions;
    private final LocationRepository locations;

    public ReferenceDataService(OrgUnitRepository orgUnits, PositionRepository positions,
                                LocationRepository locations) {
        this.orgUnits = orgUnits;
        this.positions = positions;
        this.locations = locations;
    }

    public OrgUnit createOrgUnit(String code, String name, UUID parentId) {
        if (orgUnits.existsByCode(code)) {
            throw new BusinessRuleException("Org unit code %s already exists".formatted(code));
        }
        if (parentId != null && !orgUnits.existsById(parentId)) {
            throw NotFoundException.of("Org unit", parentId);
        }
        return orgUnits.save(new OrgUnit(code, name, parentId));
    }

    @Transactional(readOnly = true)
    public List<OrgUnit> orgUnits() {
        return orgUnits.findAllByOrderByCode();
    }

    public Position createPosition(String code, String title, UUID orgUnitId) {
        if (positions.existsByCode(code)) {
            throw new BusinessRuleException("Position code %s already exists".formatted(code));
        }
        if (orgUnitId != null && !orgUnits.existsById(orgUnitId)) {
            throw NotFoundException.of("Org unit", orgUnitId);
        }
        return positions.save(new Position(code, title, orgUnitId));
    }

    @Transactional(readOnly = true)
    public List<Position> positions() {
        return positions.findAllByOrderByCode();
    }

    public Location createLocation(String code, String name, String timeZone) {
        if (locations.existsByCode(code)) {
            throw new BusinessRuleException("Location code %s already exists".formatted(code));
        }
        return locations.save(new Location(code, name, timeZone));
    }

    @Transactional(readOnly = true)
    public List<Location> locations() {
        return locations.findAllByOrderByCode();
    }
}
