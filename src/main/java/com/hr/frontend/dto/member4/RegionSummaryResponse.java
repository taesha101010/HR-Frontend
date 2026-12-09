package com.hr.frontend.dto.member4;

import java.math.BigDecimal;

public record RegionSummaryResponse(
        BigDecimal regionId,
        String regionName,
        long totalCountries,
        long totalLocations,
        long totalEmployees
) {
}