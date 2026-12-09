
package com.hr.frontend.controller;

import com.hr.frontend.dto.member4.*;
import com.hr.frontend.service.Member4Service;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Controller
@RequestMapping("/member4/regions")
public class RegionPageController {

    private final Member4Service service;

    public RegionPageController(Member4Service service) {
        this.service = service;
    }

    // =====================================================
    // REGION MANAGEMENT
    // =====================================================

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Region Management");

        try {
            model.addAttribute("regions", service.getRegions());
        } catch (RestClientException ex) {
            model.addAttribute("regions", List.of());
            model.addAttribute("error",
                    "Unable to load regions. Please try again.");
        }

        return "member4/regions";
    }

    // Open Add Region form
    @GetMapping("/add")
    public String addRegion(Model model) {
        model.addAttribute("editing", false);
        return "member4/region-form";
    }

    // Save new Region
    @PostMapping
    public String createRegion(
            @RequestParam BigDecimal regionId,
            @RequestParam String regionName,
            RedirectAttributes flash) {

        try {
            service.createRegion(
                    new RegionRequest(regionId, regionName.trim())
            );

            flash.addFlashAttribute(
                    "success", "Region added successfully."
            );

            return "redirect:/member4/regions";

        } catch (RestClientResponseException ex) {
            flash.addFlashAttribute(
                    "error", friendlyError(ex, "region")
            );
            flash.addFlashAttribute("regionName", regionName);
            flash.addFlashAttribute("regionId", regionId);

            return "redirect:/member4/regions/add";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to add region. Please try again."
            );
            return "redirect:/member4/regions/add";
        }
    }

    // Open Edit Region form
    @GetMapping("/{id}/edit")
    public String editRegion(
            @PathVariable BigDecimal id,
            Model model,
            RedirectAttributes flash) {

        try {
            RegionResponse region = service.getRegion(id);

            model.addAttribute("region", region);
            model.addAttribute("editing", true);

            return "member4/region-form";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to find the selected region."
            );

            return "redirect:/member4/regions";
        }
    }

    // Update Region
    @PostMapping("/{id}/edit")
    public String saveRegion(
            @PathVariable BigDecimal id,
            @RequestParam String regionName,
            RedirectAttributes flash) {

        try {
            service.updateRegion(
                    id, new RegionUpdateRequest(regionName.trim())
            );

            flash.addFlashAttribute(
                    "success", "Region updated successfully."
            );

        } catch (RestClientResponseException ex) {
            flash.addFlashAttribute(
                    "error", friendlyError(ex, "region")
            );
            return "redirect:/member4/regions/" + id + "/edit";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to update region. Please try again."
            );
            return "redirect:/member4/regions/" + id + "/edit";
        }

        return "redirect:/member4/regions";
    }

    // Region dashboard
    @GetMapping("/{id}")
    public String dashboard(
            @PathVariable BigDecimal id,
            Model model,
            RedirectAttributes flash) {

        try {
            RegionResponse region = service.getRegion(id);
            RegionHierarchyResponse hierarchy = service.getHierarchy(id);
            List<RegionEmployeeResponse> employees =
                    service.getEmployees(id);

            model.addAttribute("region", region);
            model.addAttribute("hierarchy", hierarchy);
            model.addAttribute("employeeCount", employees.size());
            model.addAttribute("employees", employees);

            return "member4/region-dashboard";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to load region details."
            );
            return "redirect:/member4/regions";
        }
    }

    // =====================================================
    // COUNTRY MANAGEMENT
    // =====================================================

    @GetMapping("/{id}/countries")
    public String countries(
            @PathVariable BigDecimal id,
            Model model,
            RedirectAttributes flash) {

        try {
            RegionResponse region = service.getRegion(id);
            RegionHierarchyResponse hierarchy = service.getHierarchy(id);
            List<RegionEmployeeResponse> employees =
                    service.getEmployees(id);

            List<CountryHierarchyResponse> countries =
                    hierarchy.countries() == null
                            ? List.of()
                            : hierarchy.countries();

            Map<String, Long> employeeCounts = new HashMap<>();

            for (CountryHierarchyResponse country : countries) {

                Set<BigDecimal> locationIds = new HashSet<>();

                if (country.locations() != null) {
                    country.locations().forEach(
                            location -> locationIds.add(
                                    location.locationId()
                            )
                    );
                }

                long count = employees.stream()
                        .filter(employee ->
                                employee.locationId() != null
                                        && locationIds.contains(
                                        employee.locationId()
                                ))
                        .count();

                employeeCounts.put(country.countryId(), count);
            }

            model.addAttribute("region", region);
            model.addAttribute("countries", countries);
            model.addAttribute("employeeCounts", employeeCounts);

            return "member4/countries";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to load countries. Please try again."
            );

            return "redirect:/member4/regions/" + id;
        }
    }

    // Open Add Country form
    @GetMapping("/{id}/countries/add")
    public String addCountry(
            @PathVariable BigDecimal id,
            Model model,
            RedirectAttributes flash) {

        try {
            RegionResponse region = service.getRegion(id);

            model.addAttribute("region", region);
            model.addAttribute("regionId", id);
            model.addAttribute("editing", false);

            return "member4/country-form";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to open Add Country form."
            );

            return "redirect:/member4/regions/" + id + "/countries";
        }
    }

    // Save Country
    @PostMapping("/{id}/countries")
    public String createCountry(
            @PathVariable BigDecimal id,
            @RequestParam String countryId,
            @RequestParam String countryName,
            RedirectAttributes flash) {

        try {
            service.createCountry(
                    new CountryRequest(
                            countryId.trim().toUpperCase(),
                            countryName.trim(),
                            id
                    )
            );

            flash.addFlashAttribute(
                    "success", "Country added successfully."
            );

            return "redirect:/member4/regions/" + id + "/countries";

        } catch (RestClientResponseException ex) {
            flash.addFlashAttribute(
                    "error", friendlyError(ex, "country")
            );

            flash.addFlashAttribute("countryId", countryId);
            flash.addFlashAttribute("countryName", countryName);

            return "redirect:/member4/regions/" + id + "/countries/add";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to add country. Please try again."
            );

            return "redirect:/member4/regions/" + id + "/countries/add";
        }
    }

    // Open Edit Country form
    @GetMapping("/{id}/countries/{countryId}/edit")
    public String editCountry(
            @PathVariable BigDecimal id,
            @PathVariable String countryId,
            Model model,
            RedirectAttributes flash) {

        try {
            RegionResponse region = service.getRegion(id);
            RegionHierarchyResponse hierarchy = service.getHierarchy(id);

            CountryHierarchyResponse country =
                    hierarchy.countries() == null
                            ? null
                            : hierarchy.countries().stream()
                            .filter(item ->
                                    item.countryId().equalsIgnoreCase(countryId))
                            .findFirst()
                            .orElse(null);

            if (country == null) {
                flash.addFlashAttribute(
                        "error", "Country not found in this region."
                );

                return "redirect:/member4/regions/" + id + "/countries";
            }

            model.addAttribute("region", region);
            model.addAttribute("regionId", id);
            model.addAttribute("countryId", country.countryId());
            model.addAttribute("countryName", country.countryName());
            model.addAttribute("editing", true);

            return "member4/country-form";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to open Edit Country form."
            );

            return "redirect:/member4/regions/" + id + "/countries";
        }
    }

    // Update Country
    @PostMapping("/{id}/countries/{countryId}/edit")
    public String saveCountry(
            @PathVariable BigDecimal id,
            @PathVariable String countryId,
            @RequestParam String countryName,
            RedirectAttributes flash) {

        try {
            service.updateCountry(
                    countryId,
                    new CountryUpdateRequest(countryName.trim(), id)
            );

            flash.addFlashAttribute(
                    "success", "Country updated successfully."
            );

        } catch (RestClientResponseException ex) {
            flash.addFlashAttribute(
                    "error", friendlyError(ex, "country")
            );

            flash.addFlashAttribute("countryName", countryName);

            return "redirect:/member4/regions/" + id
                    + "/countries/" + countryId + "/edit";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to update country. Please try again."
            );

            return "redirect:/member4/regions/" + id
                    + "/countries/" + countryId + "/edit";
        }

        return "redirect:/member4/regions/" + id + "/countries";
    }

    // Employees belonging to a Country
    @GetMapping("/{id}/countries/{countryId}/employees")
    public String countryEmployees(
            @PathVariable BigDecimal id,
            @PathVariable String countryId,
            Model model,
            RedirectAttributes flash) {

        try {
            RegionResponse region = service.getRegion(id);
            RegionHierarchyResponse hierarchy = service.getHierarchy(id);

            List<CountryHierarchyResponse> countries =
                    hierarchy.countries() == null
                            ? List.of()
                            : hierarchy.countries();

            CountryHierarchyResponse selected = countries.stream()
                    .filter(country ->
                            country.countryId().equalsIgnoreCase(countryId))
                    .findFirst()
                    .orElse(null);

            if (selected == null) {
                flash.addFlashAttribute(
                        "error", "Country not found in this region."
                );

                return "redirect:/member4/regions/" + id + "/countries";
            }

            Set<BigDecimal> locationIds = new HashSet<>();

            if (selected.locations() != null) {
                selected.locations().forEach(
                        location -> locationIds.add(location.locationId())
                );
            }

            List<RegionEmployeeResponse> employees =
                    service.getEmployees(id).stream()
                            .filter(employee ->
                                    employee.locationId() != null
                                            && locationIds.contains(
                                            employee.locationId()
                                    ))
                            .toList();

            model.addAttribute("region", region);
            model.addAttribute("country", selected);
            model.addAttribute("employees", employees);

            return "member4/country-employees";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to load employees for this country."
            );

            return "redirect:/member4/regions/" + id + "/countries";
        }
    }

    // =====================================================
    // LOCATION MANAGEMENT
    // =====================================================

    @GetMapping("/{id}/locations")
    public String locations(
            @PathVariable BigDecimal id,
            Model model,
            RedirectAttributes flash) {

        try {
            RegionResponse region = service.getRegion(id);
            RegionHierarchyResponse hierarchy = service.getHierarchy(id);
            List<RegionEmployeeResponse> employees =
                    service.getEmployees(id);

            List<LocationHierarchyResponse> locations =
                    service.getRegionLocations(id);

            Map<BigDecimal, String> locationCountryNames = new HashMap<>();
            Map<BigDecimal, String> locationCountryIds = new HashMap<>();

            if (hierarchy.countries() != null) {
                for (CountryHierarchyResponse country : hierarchy.countries()) {
                    if (country.locations() != null) {
                        for (LocationHierarchyResponse location : country.locations()) {
                            locationCountryIds.put(
                                    location.locationId(), country.countryId()
                            );
                            locationCountryNames.put(
                                    location.locationId(), country.countryName()
                            );
                        }
                    }
                }
            }

            Map<BigDecimal, Long> employeeCounts = new HashMap<>();

            for (LocationHierarchyResponse location : locations) {
                long count = employees.stream()
                        .filter(employee ->
                                location.locationId().equals(employee.locationId()))
                        .count();

                employeeCounts.put(location.locationId(), count);
            }

            model.addAttribute("region", region);
            model.addAttribute("locations", locations);
            model.addAttribute("locationCountryIds", locationCountryIds);
            model.addAttribute("locationCountryNames", locationCountryNames);
            model.addAttribute("employeeCounts", employeeCounts);

            return "member4/locations";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to load locations. Please try again."
            );

            return "redirect:/member4/regions/" + id;
        }
    }

    // Open Add Location form
    @GetMapping("/{id}/locations/add")
    public String addLocation(
            @PathVariable BigDecimal id,
            Model model,
            RedirectAttributes flash) {

        try {
            model.addAttribute("regionId", id);
            model.addAttribute("countries", service.getHierarchy(id).countries());
            model.addAttribute("editing", false);

            return "member4/location-form";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to open Add Location form."
            );

            return "redirect:/member4/regions/" + id + "/locations";
        }
    }

    // Save Location
    @PostMapping("/{id}/locations")
    public String createLocation(
            @PathVariable BigDecimal id,
            @RequestParam BigDecimal locationId,
            @RequestParam String streetAddress,
            @RequestParam(required = false) String postalCode,
            @RequestParam String city,
            @RequestParam(required = false) String stateProvince,
            @RequestParam String countryId,
            RedirectAttributes flash) {

        try {
            service.createLocation(
                    new LocationRequest(
                            locationId, streetAddress, postalCode,
                            city, stateProvince, countryId
                    )
            );

            flash.addFlashAttribute(
                    "success", "Location added successfully."
            );

        } catch (RestClientResponseException ex) {
            flash.addFlashAttribute(
                    "error", friendlyError(ex, "location")
            );

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to add location. Please check the entered details."
            );
        }

        return "redirect:/member4/regions/" + id + "/locations";
    }

    // Open Edit Location form
    @GetMapping("/{id}/locations/{locationId}/edit")
    public String editLocation(
            @PathVariable BigDecimal id,
            @PathVariable BigDecimal locationId,
            Model model,
            RedirectAttributes flash) {

        try {
            model.addAttribute("regionId", id);
            model.addAttribute("locationId", locationId);
            model.addAttribute("countries", service.getHierarchy(id).countries());
            model.addAttribute("editing", true);

            return "member4/location-form";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to open Edit Location form."
            );

            return "redirect:/member4/regions/" + id + "/locations";
        }
    }

    // Update Location
    @PostMapping("/{id}/locations/{locationId}/edit")
    public String saveLocation(
            @PathVariable BigDecimal id,
            @PathVariable BigDecimal locationId,
            @RequestParam String streetAddress,
            @RequestParam(required = false) String postalCode,
            @RequestParam String city,
            @RequestParam(required = false) String stateProvince,
            @RequestParam String countryId,
            RedirectAttributes flash) {

        try {
            service.updateLocation(
                    locationId,
                    new LocationUpdateRequest(
                            streetAddress, postalCode, city,
                            stateProvince, countryId
                    )
            );

            flash.addFlashAttribute(
                    "success", "Location updated successfully."
            );

        } catch (RestClientResponseException ex) {
            flash.addFlashAttribute(
                    "error", friendlyError(ex, "location")
            );

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to update location. Please try again."
            );
        }

        return "redirect:/member4/regions/" + id + "/locations";
    }

    // Employees belonging to a Location
    @GetMapping("/{id}/locations/{locationId}/employees")
    public String locationEmployees(
            @PathVariable BigDecimal id,
            @PathVariable BigDecimal locationId,
            Model model,
            RedirectAttributes flash) {

        try {
            RegionResponse region = service.getRegion(id);

            List<LocationHierarchyResponse> locations =
                    service.getRegionLocations(id);

            LocationHierarchyResponse selected = locations.stream()
                    .filter(location ->
                            location.locationId().compareTo(locationId) == 0)
                    .findFirst()
                    .orElse(null);

            if (selected == null) {
                flash.addFlashAttribute(
                        "error", "Location not found in this region."
                );

                return "redirect:/member4/regions/" + id + "/locations";
            }

            List<RegionEmployeeResponse> employees =
                    service.getEmployees(id).stream()
                            .filter(employee ->
                                    locationId.equals(employee.locationId()))
                            .toList();

            model.addAttribute("region", region);
            model.addAttribute("location", selected);
            model.addAttribute("employees", employees);

            return "member4/location-employees";

        } catch (RestClientException ex) {
            flash.addFlashAttribute(
                    "error", "Unable to load employees for this location."
            );

            return "redirect:/member4/regions/" + id + "/locations";
        }
    }

    // =====================================================
    // COMMON USER-FRIENDLY ERROR HANDLING
    // =====================================================

    private String friendlyError(
            RestClientResponseException ex,
            String entity) {

        String message = extractMessage(ex.getResponseBodyAsString());
        String lower = message.toLowerCase(Locale.ROOT);

        if (ex.getStatusCode().value() == 409) {

            if ("country".equals(entity)) {
                return "Country ID already exists. Please use another ID.";
            }

            if ("region".equals(entity)) {
                return "Region ID already exists. Please use another ID.";
            }

            if ("location".equals(entity)) {
                return "Location ID already exists. Please use another ID.";
            }

            return "This record already exists.";
        }

        if (lower.contains("already exists")) {
            return switch (entity) {
                case "country" ->
                        "Country ID already exists. Please use another ID.";
                case "region" ->
                        "Region ID already exists. Please use another ID.";
                case "location" ->
                        "Location ID already exists. Please use another ID.";
                default -> "This record already exists.";
            };
        }

        if (ex.getStatusCode().value() == 404) {
            return "The requested record was not found.";
        }

        if (ex.getStatusCode().value() == 400) {
            return "Please check the entered details and try again.";
        }

        return "Unable to complete this operation. Please try again.";
    }

    // Extract only the message field from backend JSON
    private String extractMessage(String responseBody) {

        if (responseBody == null || responseBody.isBlank()) {
            return "";
        }

        Pattern pattern = Pattern.compile(
                "\"message\"\\s*:\\s*\"([^\"]*)\""
        );

        Matcher matcher = pattern.matcher(responseBody);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return "";
    }
}
