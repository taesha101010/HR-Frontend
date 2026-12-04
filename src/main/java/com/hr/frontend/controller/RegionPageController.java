
package com.hr.frontend.controller;

import com.hr.frontend.dto.RegionResponse;
import com.hr.frontend.service.RegionService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.client.RestClientResponseException;

@Controller
public class RegionPageController {

    private final RegionService regionService;

    public RegionPageController(RegionService regionService) {
        this.regionService = regionService;
    }

    @GetMapping("/test/regions")
    public String showRegions(
            @RequestParam(required = false) String regionId,
            Model model) {

        // Get all regions
        model.addAttribute(
                "regions",
                regionService.getAllRegions()
        );

        // Get region by ID if entered
        if (regionId != null && !regionId.isBlank()) {

            try {
                RegionResponse region =
                        regionService.getRegionById(regionId);

                model.addAttribute("searchedRegion", region);

            } catch (RestClientResponseException e) {

                if (e.getStatusCode().value() == 404) {
                    model.addAttribute(
                            "error",
                            "Region not found!"
                    );
                } else {
                    model.addAttribute(
                            "error",
                            "Backend request failed!"
                    );
                }

            }
        }

        return "regions-test";
    }
}
