package com.acme.hr.employees.web;

import com.acme.hr.employees.domain.Location;
import com.acme.hr.employees.domain.OrgUnit;
import com.acme.hr.employees.domain.Position;

import java.util.UUID;

/**
 * HTTP response payloads for reference data.
 */
public final class ReferenceDataViews {

    private ReferenceDataViews() {
    }

    public record OrgUnitView(UUID id, String code, String name, UUID parentId) {
        public static OrgUnitView from(OrgUnit orgUnit) {
            return new OrgUnitView(orgUnit.getId(), orgUnit.getCode(), orgUnit.getName(), orgUnit.getParentId());
        }
    }

    public record PositionView(UUID id, String code, String title, UUID orgUnitId) {
        public static PositionView from(Position position) {
            return new PositionView(position.getId(), position.getCode(), position.getTitle(),
                    position.getOrgUnitId());
        }
    }

    public record LocationView(UUID id, String code, String name, String timeZone) {
        public static LocationView from(Location location) {
            return new LocationView(location.getId(), location.getCode(), location.getName(),
                    location.getTimeZone());
        }
    }
}
