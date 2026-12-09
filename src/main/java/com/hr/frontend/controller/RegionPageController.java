package com.hr.frontend.controller;

import com.hr.frontend.dto.member4.*;
import com.hr.frontend.service.Member4Service;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/member4/regions")
public class RegionPageController {

    private final Member4Service service;

    public RegionPageController(Member4Service service) {
        this.service = service;
    }

    @GetMapping
    public String regions(Model model) {
        model.addAttribute("pageTitle", "Region Management");
        return "member4/regions";
    }

    @GetMapping("/data")
    @ResponseBody
    public List<RegionSummaryResponse> regionsData() {

        List<RegionSummaryResponse> result = new ArrayList<>();

        for (RegionResponse region : service.getRegions()) {

            RegionHierarchyResponse hierarchy =
                    service.getHierarchy(region.regionId());

            List<RegionEmployeeResponse> employees =
                    service.getEmployees(region.regionId());

            result.add(new RegionSummaryResponse(
                    region.regionId(),
                    region.regionName(),
                    hierarchy == null ? 0 : hierarchy.totalCountries(),
                    hierarchy == null ? 0 : hierarchy.totalLocations(),
                    employees.size()
            ));
        }

        return result;
    }

    @GetMapping("/add")
    public String addRegion(Model model) {

        model.addAttribute("editing", false);
        model.addAttribute("nextRegionId", nextRegionId());
        model.addAttribute("existingCountries", List.of());

        return "member4/region-form";
    }

    @PostMapping
    public String createRegion(
            @RequestParam BigDecimal regionId,
            @RequestParam String regionName,
            @RequestParam MultiValueMap<String, String> form,
            RedirectAttributes flash) {

        try {

            String cleanedName = regionName.trim();

            if (cleanedName.isBlank()) {
                flash.addFlashAttribute(
                        "error",
                        "Region name is required."
                );

                flash.addFlashAttribute("regionName", regionName);
                flash.addFlashAttribute("regionId", regionId);

                return "redirect:/member4/regions/add";
            }

            // Check whether the Region ID already exists.
            if (regionIdExists(regionId)) {

                flash.addFlashAttribute(
                        "error",
                        "Region ID " + regionId
                                + " already exists. Please choose a different ID."
                );

                flash.addFlashAttribute("regionName", regionName);
                flash.addFlashAttribute("regionId", regionId);

                return "redirect:/member4/regions/add";
            }

            // Check whether the Region name already exists.
            if (regionNameExists(cleanedName, null)) {

                flash.addFlashAttribute(
                        "error",
                        "A region named '" + cleanedName
                                + "' already exists. Please enter a different name."
                );

                flash.addFlashAttribute("regionName", regionName);
                flash.addFlashAttribute("regionId", regionId);

                return "redirect:/member4/regions/add";
            }

            service.createRegion(
                    new RegionRequest(regionId, cleanedName)
            );

            List<String> childErrors =
                    saveOptionalChildren(regionId, form);

            if (childErrors.isEmpty()) {

                flash.addFlashAttribute(
                        "success",
                        "Region and optional country/location entries saved successfully."
                );

            } else {

                flash.addFlashAttribute(
                        "warning",
                        "Region was created, but some optional entries could not be saved: "
                                + String.join("; ", childErrors)
                );
            }

            return "redirect:/member4/regions";

        } catch (RestClientResponseException ex) {

            flash.addFlashAttribute(
                    "error",
                    friendlyError(ex, "region")
            );

            flash.addFlashAttribute("regionName", regionName);
            flash.addFlashAttribute("regionId", regionId);

            return "redirect:/member4/regions/add";

        } catch (RestClientException ex) {

            flash.addFlashAttribute(
                    "error",
                    "Unable to create the region. Check that the backend is running and try again."
            );

            flash.addFlashAttribute("regionName", regionName);
            flash.addFlashAttribute("regionId", regionId);

            return "redirect:/member4/regions/add";
        }
    }

    @GetMapping("/{id}/edit")
    public String editRegion(
            @PathVariable BigDecimal id,
            Model model,
            RedirectAttributes flash) {

        try {

            RegionResponse region = service.getRegion(id);

            RegionHierarchyResponse hierarchy =
                    service.getHierarchy(id);

            model.addAttribute("region", region);
            model.addAttribute("editing", true);

            model.addAttribute(
                    "existingCountries",
                    hierarchy == null || hierarchy.countries() == null
                            ? List.of()
                            : hierarchy.countries()
            );

            return "member4/region-form";

        } catch (RestClientException ex) {

            flash.addFlashAttribute(
                    "error",
                    "Unable to load this region. Please try again."
            );

            return "redirect:/member4/regions";
        }
    }

    @PostMapping("/{id}/edit")
    public String updateRegion(
            @PathVariable BigDecimal id,
            @RequestParam String regionName,
            @RequestParam MultiValueMap<String, String> form,
            RedirectAttributes flash) {

        try {

            String cleanedName = regionName.trim();

            if (cleanedName.isBlank()) {

                flash.addFlashAttribute(
                        "error",
                        "Region name is required."
                );

                return "redirect:/member4/regions/" + id + "/edit";
            }

            if (regionNameExists(cleanedName, id)) {

                flash.addFlashAttribute(
                        "error",
                        "A region named '" + cleanedName
                                + "' already exists. Please enter a different name."
                );

                return "redirect:/member4/regions/" + id + "/edit";
            }

            service.updateRegion(
                    id,
                    new RegionUpdateRequest(cleanedName)
            );

            List<String> childErrors =
                    saveOptionalChildren(id, form);

            if (childErrors.isEmpty()) {

                flash.addFlashAttribute(
                        "success",
                        "Region updated successfully."
                );

            } else {

                flash.addFlashAttribute(
                        "warning",
                        "Region was updated, but some optional entries could not be saved: "
                                + String.join("; ", childErrors)
                );
            }

        } catch (RestClientResponseException ex) {

            flash.addFlashAttribute(
                    "error",
                    friendlyError(ex, "region")
            );

            return "redirect:/member4/regions/" + id + "/edit";

        } catch (RestClientException ex) {

            flash.addFlashAttribute(
                    "error",
                    "Unable to update the region. Please try again."
            );

            return "redirect:/member4/regions/" + id + "/edit";
        }

        return "redirect:/member4/regions";
    }

    // Checks whether a Region ID already exists.
    private boolean regionIdExists(BigDecimal regionId) {

        return service.getRegions().stream()
                .anyMatch(region ->
                        region.regionId() != null
                                && region.regionId().compareTo(regionId) == 0
                );
    }

    // Checks duplicate region names without case sensitivity.
    // During editing, the current region ID is excluded.
    private boolean regionNameExists(
            String regionName,
            BigDecimal excludedId) {

        return service.getRegions().stream()
                .filter(region -> excludedId == null
                        || region.regionId().compareTo(excludedId) != 0)
                .anyMatch(region -> region.regionName() != null
                        && region.regionName().trim()
                        .equalsIgnoreCase(regionName.trim()));
    }

    // A region opens directly into its employee directory.
    @GetMapping("/{id}")
    public String regionOverview(@PathVariable BigDecimal id) {

        return "redirect:/member4/regions/" + id + "/employees";
    }

    @GetMapping("/{id}/employees")
    public String employeeDirectory(
            @PathVariable BigDecimal id,
            Model model) {

        model.addAttribute("regionId", id);

        return "member4/region-dashboard";
    }

    @GetMapping("/{id}/employees/data")
    @ResponseBody
    public RegionEmployeeDirectoryResponse employeeDirectoryData(
            @PathVariable BigDecimal id) {

        RegionResponse region = service.getRegion(id);

        RegionHierarchyResponse hierarchy = service.getHierarchy(id);

        List<RegionEmployeeResponse> employees =
                service.getEmployees(id);

        int totalCountries = hierarchy == null
                ? 0
                : hierarchy.totalCountries();

        int totalLocations = hierarchy == null
                ? 0
                : hierarchy.totalLocations();

        List<String> countries = employees.stream()
                .map(RegionEmployeeResponse::countryName)
                .filter(Objects::nonNull)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        Map<BigDecimal, String> locationLabels = new TreeMap<>();

        for (RegionEmployeeResponse employee : employees) {

            if (employee.locationId() != null) {

                String city = employee.city() == null
                        ? "Unknown city"
                        : employee.city();

                String country = employee.countryName() == null
                        ? "Unknown country"
                        : employee.countryName();

                locationLabels.put(
                        employee.locationId(),
                        city + ", " + country
                );
            }
        }

        List<RegionLocationFilterOption> locations =
                locationLabels.entrySet().stream()
                        .map(entry -> new RegionLocationFilterOption(
                                entry.getKey(),
                                entry.getValue()
                        ))
                        .toList();

        return new RegionEmployeeDirectoryResponse(
                region,
                employees.size(),
                totalCountries,
                totalLocations,
                countries,
                locations,
                employees
        );
    }

    /*
     * Creates optional countries and locations after the region exists.
     *
     * Country/location identifiers are kept out of the visible UI.
     * Country Code is supplied because the backend requires countryId.
     * Region and location numeric IDs are allocated from the current
     * maximum IDs returned by the existing APIs.
     */
    private List<String> saveOptionalChildren(
            BigDecimal regionId,
            MultiValueMap<String, String> form) {

        List<String> errors = new ArrayList<>();

        int countryCount = parseInt(
                form.getFirst("countryCount"),
                0
        );

        BigDecimal nextLocation = null;

        for (int i = 0; i < countryCount; i++) {

            String code = value(form, "countryCode_" + i);
            String name = value(form, "countryName_" + i);

            boolean existing = Boolean.parseBoolean(
                    value(form, "existingCountry_" + i)
            );

            int locationCount = parseInt(
                    form.getFirst("locationCount_" + i),
                    0
            );

            if (!existing
                    && code.isBlank()
                    && name.isBlank()
                    && locationCount == 0) {

                continue;
            }

            if (!existing && (code.isBlank() || name.isBlank())) {

                errors.add(
                        "Country entry " + (i + 1)
                                + " needs both a country code and name"
                );

                continue;
            }

            if (!existing) {

                try {

                    service.createCountry(
                            new CountryRequest(
                                    code.trim().toUpperCase(Locale.ROOT),
                                    name.trim(),
                                    regionId
                            )
                    );

                } catch (RestClientException ex) {

                    errors.add(
                            "Country " + (name.isBlank() ? code : name)
                                    + " could not be created: "
                                    + friendlyError(ex, "country")
                    );

                    continue;
                }
            }

            for (int j = 0; j < locationCount; j++) {

                String city = value(
                        form,
                        "locationCity_" + i + "_" + j
                );

                if (city.isBlank()) {
                    continue;
                }

                try {

                    if (nextLocation == null) {
                        nextLocation = nextLocationId();
                    }

                    LocationRequest request = new LocationRequest(
                            nextLocation,
                            value(form, "locationStreet_" + i + "_" + j),
                            value(form, "locationPostal_" + i + "_" + j),
                            city,
                            value(form, "locationState_" + i + "_" + j),
                            code.trim().toUpperCase(Locale.ROOT)
                    );

                    service.createLocation(request);

                } catch (RestClientException ex) {

                    errors.add(
                            "Location in " + (name.isBlank() ? code : name)
                                    + " could not be created: "
                                    + friendlyError(ex, "location")
                    );

                } finally {

                    if (nextLocation != null) {
                        nextLocation = nextLocation.add(BigDecimal.ONE);
                    }
                }
            }
        }

        return errors;
    }

    private BigDecimal nextRegionId() {

        return service.getRegions().stream()
                .map(RegionResponse::regionId)
                .filter(Objects::nonNull)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO)
                .add(BigDecimal.ONE);
    }

    private BigDecimal nextLocationId() {

        BigDecimal max = BigDecimal.ZERO;

        for (RegionResponse region : service.getRegions()) {

            RegionHierarchyResponse hierarchy =
                    service.getHierarchy(region.regionId());

            if (hierarchy == null || hierarchy.countries() == null) {
                continue;
            }

            for (CountryHierarchyResponse country : hierarchy.countries()) {

                if (country.locations() == null) {
                    continue;
                }

                for (LocationHierarchyResponse location : country.locations()) {

                    if (location.locationId() != null
                            && location.locationId().compareTo(max) > 0) {

                        max = location.locationId();
                    }
                }
            }
        }

        return max.add(BigDecimal.ONE);
    }

    private String value(
            MultiValueMap<String, String> form,
            String key) {

        String value = form.getFirst(key);

        return value == null ? "" : value.trim();
    }

    private int parseInt(String value, int fallback) {

        try {

            return value == null
                    ? fallback
                    : Integer.parseInt(value);

        } catch (NumberFormatException ex) {

            return fallback;
        }
    }

    // Converts backend errors into readable messages.
    private String friendlyError(
            RestClientException ex,
            String entity) {

        if (ex instanceof RestClientResponseException responseException) {

            String body = responseException.getResponseBodyAsString();

            if (body != null && !body.isBlank()) {

                java.util.regex.Matcher matcher =
                        java.util.regex.Pattern
                                .compile("\"(?:message|detail|error)\"\\s*:\\s*\"([^\"]+)\"")
                                .matcher(body);

                if (matcher.find()) {
                    return matcher.group(1);
                }

                // Avoid showing raw JSON or a generic HTTP error.
                if (!body.trim().startsWith("{")) {
                    return body.length() > 220
                            ? body.substring(0, 220) + "..."
                            : body;
                }
            }

            if (responseException.getStatusCode().value() == 400) {
                return "You can only enter letters and spaces in the region name.";
            }
            if (responseException.getStatusCode().value() == 409) {
                return "This " + entity
                        + " already exists. Please use different details.";
            }

        }

        return "Unable to save " + entity
                + ". Please check the entered details and try again.";
    }
}