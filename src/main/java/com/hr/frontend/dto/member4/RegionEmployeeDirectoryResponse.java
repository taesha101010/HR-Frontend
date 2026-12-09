
package com.hr.frontend.dto.member4;

import java.util.List;

public record RegionEmployeeDirectoryResponse(
        RegionResponse region,
        int totalEmployees,
        int totalCountries,
        int totalLocations,
        List<String> countries,
        List<RegionLocationFilterOption> locations,
        List<RegionEmployeeResponse> employees
) {}
