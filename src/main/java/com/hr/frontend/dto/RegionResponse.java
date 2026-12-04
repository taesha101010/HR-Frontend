package com.hr.frontend.dto;

import java.math.BigDecimal;

public record RegionResponse(
        BigDecimal regionId,
        String regionName
) {
}
