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

@Controller
@RequestMapping("/member4/regions")
public class RegionPageController {
    private final Member4Service service;
    public RegionPageController(Member4Service service) { this.service = service; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Region Management");
        try { model.addAttribute("regions", service.getRegions()); }
        catch (RestClientException ex) { model.addAttribute("regions", List.of()); model.addAttribute("error", "Unable to load regions. Check the backend connection."); }
        return "member4/regions";
    }

    @GetMapping("/{id}")
    public String dashboard(@PathVariable BigDecimal id, Model model, RedirectAttributes flash) {
        try {
            RegionResponse region = service.getRegion(id);
            RegionHierarchyResponse hierarchy = service.getHierarchy(id);
            List<RegionEmployeeResponse> employees = service.getEmployees(id);
            model.addAttribute("region", region); model.addAttribute("hierarchy", hierarchy);
            model.addAttribute("employeeCount", employees.size());
            model.addAttribute("employees", employees);
            return "member4/region-dashboard";
        } catch (RestClientException ex) { flash.addFlashAttribute("error", "Unable to load region details. Check the backend connection."); return "redirect:/member4/regions"; }
    }


    @GetMapping("/{id}/countries")
    public String countries(@PathVariable BigDecimal id, Model model, RedirectAttributes flash) {
        try {
            RegionResponse region = service.getRegion(id);
            RegionHierarchyResponse hierarchy = service.getHierarchy(id);
            List<RegionEmployeeResponse> employees = service.getEmployees(id);
            List<CountryHierarchyResponse> countries = hierarchy.countries() == null ? List.of() : hierarchy.countries();

            Map<String, Long> employeeCounts = new HashMap<>();
            for (CountryHierarchyResponse country : countries) {
                Set<BigDecimal> countryLocationIds = new HashSet<>();
                if (country.locations() != null) {
                    country.locations().forEach(location -> countryLocationIds.add(location.locationId()));
                }
                long count = employees.stream()
                        .filter(employee -> employee.locationId() != null && countryLocationIds.contains(employee.locationId()))
                        .count();
                employeeCounts.put(country.countryId(), count);
            }

            model.addAttribute("region", region);
            model.addAttribute("countries", countries);
            model.addAttribute("employeeCounts", employeeCounts);
            return "member4/countries";
        } catch (RestClientException ex) {
            flash.addFlashAttribute("error", "Unable to load countries. Check the backend connection.");
            return "redirect:/member4/regions/" + id;
        }
    }

    @GetMapping("/{id}/countries/{countryId}/employees")
    public String countryEmployees(@PathVariable BigDecimal id, @PathVariable String countryId,
                                   Model model, RedirectAttributes flash) {
        try {
            RegionResponse region = service.getRegion(id);
            RegionHierarchyResponse hierarchy = service.getHierarchy(id);
            List<CountryHierarchyResponse> countries = hierarchy.countries() == null ? List.of() : hierarchy.countries();
            CountryHierarchyResponse selected = countries.stream()
                    .filter(country -> country.countryId().equalsIgnoreCase(countryId))
                    .findFirst().orElse(null);
            if (selected == null) {
                flash.addFlashAttribute("error", "Country not found in this region.");
                return "redirect:/member4/regions/" + id + "/countries";
            }

            Set<BigDecimal> locationIds = new HashSet<>();
            if (selected.locations() != null) {
                selected.locations().forEach(location -> locationIds.add(location.locationId()));
            }
            List<RegionEmployeeResponse> employees = service.getEmployees(id).stream()
                    .filter(employee -> employee.locationId() != null && locationIds.contains(employee.locationId()))
                    .toList();

            model.addAttribute("region", region);
            model.addAttribute("country", selected);
            model.addAttribute("employees", employees);
            return "member4/country-employees";
        } catch (RestClientException ex) {
            flash.addFlashAttribute("error", "Unable to load employees for this country.");
            return "redirect:/member4/regions/" + id + "/countries";
        }
    }

    @GetMapping("/{id}/locations")
    public String locations(@PathVariable BigDecimal id, Model model, RedirectAttributes flash) {
        try {
            RegionResponse region = service.getRegion(id);
            RegionHierarchyResponse hierarchy = service.getHierarchy(id);
            List<RegionEmployeeResponse> employees = service.getEmployees(id);
            List<LocationHierarchyResponse> locations = service.getRegionLocations(id);

            Map<BigDecimal, String> locationCountryNames = new HashMap<>();
            Map<BigDecimal, String> locationCountryIds = new HashMap<>();
            if (hierarchy.countries() != null) {
                for (CountryHierarchyResponse country : hierarchy.countries()) {
                    if (country.locations() != null) {
                        for (LocationHierarchyResponse location : country.locations()) {
                            locationCountryIds.put(location.locationId(), country.countryId());
                            locationCountryNames.put(location.locationId(), country.countryName());
                        }
                    }
                }
            }

            Map<BigDecimal, Long> employeeCounts = new HashMap<>();
            for (LocationHierarchyResponse location : locations) {
                long count = employees.stream()
                        .filter(employee -> location.locationId().equals(employee.locationId()))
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
            flash.addFlashAttribute("error", "Unable to load locations. Check the backend connection.");
            return "redirect:/member4/regions/" + id;
        }
    }

    @GetMapping("/{id}/locations/{locationId}/employees")
    public String locationEmployees(@PathVariable BigDecimal id, @PathVariable BigDecimal locationId,
                                    Model model, RedirectAttributes flash) {
        try {
            RegionResponse region = service.getRegion(id);
            List<LocationHierarchyResponse> locations = service.getRegionLocations(id);
            LocationHierarchyResponse selected = locations.stream()
                    .filter(location -> location.locationId().compareTo(locationId) == 0)
                    .findFirst().orElse(null);
            if (selected == null) {
                flash.addFlashAttribute("error", "Location not found in this region.");
                return "redirect:/member4/regions/" + id + "/locations";
            }

            List<RegionEmployeeResponse> employees = service.getEmployees(id).stream()
                    .filter(employee -> locationId.equals(employee.locationId()))
                    .toList();

            model.addAttribute("region", region);
            model.addAttribute("location", selected);
            model.addAttribute("employees", employees);
            return "member4/location-employees";
        } catch (RestClientException ex) {
            flash.addFlashAttribute("error", "Unable to load employees for this location.");
            return "redirect:/member4/regions/" + id + "/locations";
        }
    }

    @GetMapping("/{id}/locations/add") public String addLocation(@PathVariable BigDecimal id, Model model) {
        try { model.addAttribute("regionId", id); model.addAttribute("countries", service.getHierarchy(id).countries()); model.addAttribute("editing", false); return "member4/location-form"; }
        catch (RestClientException ex) { return "redirect:/member4/regions/" + id + "/locations"; }
    }
    @PostMapping("/{id}/locations") public String createLocation(@PathVariable BigDecimal id, @RequestParam BigDecimal locationId, @RequestParam String streetAddress, @RequestParam(required=false) String postalCode, @RequestParam String city, @RequestParam(required=false) String stateProvince, @RequestParam String countryId, RedirectAttributes flash) {
        try { service.createLocation(new LocationRequest(locationId, streetAddress, postalCode, city, stateProvince, countryId)); flash.addFlashAttribute("success", "Location created successfully."); }
        catch (RestClientException ex) { flash.addFlashAttribute("error", "Unable to create location. Check the values and country ID."); }
        return "redirect:/member4/regions/" + id + "/locations";
    }
    @GetMapping("/{id}/locations/{locationId}/edit") public String editLocation(@PathVariable BigDecimal id, @PathVariable BigDecimal locationId, Model model) {
        try { model.addAttribute("regionId", id); model.addAttribute("locationId", locationId); model.addAttribute("countries", service.getHierarchy(id).countries()); model.addAttribute("editing", true); return "member4/location-form"; }
        catch (RestClientException ex) { return "redirect:/member4/regions/" + id + "/locations"; }
    }
    @PostMapping("/{id}/locations/{locationId}/edit") public String saveLocation(@PathVariable BigDecimal id, @PathVariable BigDecimal locationId, @RequestParam String streetAddress, @RequestParam(required=false) String postalCode, @RequestParam String city, @RequestParam(required=false) String stateProvince, @RequestParam String countryId, RedirectAttributes flash) {
        try { service.updateLocation(locationId, new LocationUpdateRequest(streetAddress, postalCode, city, stateProvince, countryId)); flash.addFlashAttribute("success", "Location updated successfully."); }
        catch (RestClientException ex) { flash.addFlashAttribute("error", "Unable to update location."); }
        return "redirect:/member4/regions/" + id + "/locations";
    }
}
