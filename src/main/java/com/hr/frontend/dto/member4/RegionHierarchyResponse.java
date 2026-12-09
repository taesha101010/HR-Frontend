package com.hr.frontend.dto.member4;
import java.math.BigDecimal;
import java.util.List;
public record RegionHierarchyResponse(BigDecimal regionId, String regionName, int totalCountries, int totalLocations, List<CountryHierarchyResponse> countries) {}
