package com.hr.frontend.dto.member4;
import java.math.BigDecimal;
public record LocationRequest(BigDecimal locationId, String streetAddress, String postalCode, String city, String stateProvince, String countryId) {}
