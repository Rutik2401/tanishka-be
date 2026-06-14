package com.tanishka.school.api;

import com.tanishka.common.web.ApiResponse;
import com.tanishka.school.api.dto.GeoNode;
import com.tanishka.school.service.GeoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/geo")
@Tag(name = "Geography", description = "Drill-down spine: state → district → taluka → village")
public class GeoController {

    private final GeoService geoService;

    public GeoController(GeoService geoService) {
        this.geoService = geoService;
    }

    @GetMapping("/states")
    @Operation(summary = "List states")
    public ApiResponse<List<GeoNode>> states() {
        return ApiResponse.ok(geoService.listStates());
    }

    @GetMapping("/districts")
    @Operation(summary = "List districts in a state")
    public ApiResponse<List<GeoNode>> districts(@RequestParam("stateId") Long stateId) {
        return ApiResponse.ok(geoService.listDistricts(stateId));
    }

    @GetMapping("/talukas")
    @Operation(summary = "List talukas in a district")
    public ApiResponse<List<GeoNode>> talukas(@RequestParam("districtId") Long districtId) {
        return ApiResponse.ok(geoService.listTalukas(districtId));
    }

    @GetMapping("/villages")
    @Operation(summary = "List villages in a taluka")
    public ApiResponse<List<GeoNode>> villages(@RequestParam("talukaId") Long talukaId) {
        return ApiResponse.ok(geoService.listVillages(talukaId));
    }
}
