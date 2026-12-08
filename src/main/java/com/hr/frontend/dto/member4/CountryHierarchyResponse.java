package com.hr.frontend.dto.member4;
import java.util.List;
public record CountryHierarchyResponse(String countryId, String countryName, List<LocationHierarchyResponse> locations) {}
