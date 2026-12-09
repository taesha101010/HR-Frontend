package com.hr.frontend.dto.member4;

import java.math.BigDecimal;

public record RegionResponse(
        BigDecimal regionId,
        String regionName
) {}