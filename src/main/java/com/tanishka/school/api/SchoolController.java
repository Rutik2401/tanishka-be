package com.tanishka.school.api;

import com.tanishka.common.web.ApiResponse;
import com.tanishka.notification.service.InquiryService;
import com.tanishka.school.api.dto.ClassCatalog;
import com.tanishka.school.api.dto.SchoolRequestRequest;
import com.tanishka.school.api.dto.SchoolSummary;
import com.tanishka.school.service.SchoolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/schools")
@Tag(name = "Schools", description = "School lookup and class drill-down (the core differentiator)")
public class SchoolController {

    private final SchoolService schoolService;
    private final InquiryService inquiryService;

    public SchoolController(SchoolService schoolService, InquiryService inquiryService) {
        this.schoolService = schoolService;
        this.inquiryService = inquiryService;
    }

    @GetMapping
    @Operation(summary = "List/search schools in a village (typeahead by name or UDISE)")
    public ApiResponse<List<SchoolSummary>> list(@RequestParam("villageId") Long villageId,
                                                 @RequestParam(value = "q", required = false) String q) {
        return ApiResponse.ok(schoolService.search(villageId, q));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a school by id")
    public ApiResponse<SchoolSummary> get(@PathVariable Long id) {
        return ApiResponse.ok(schoolService.get(id));
    }

    @GetMapping("/{id}/classes")
    @Operation(summary = "List class labels offered by a school")
    public ApiResponse<List<String>> classes(@PathVariable Long id) {
        return ApiResponse.ok(schoolService.classes(id));
    }

    @GetMapping("/{id}/classes/{classLabel}/catalog")
    @Operation(summary = "Approved products for a school + class")
    public ApiResponse<ClassCatalog> classCatalog(@PathVariable Long id, @PathVariable String classLabel) {
        return ApiResponse.ok(schoolService.classCatalog(id, classLabel));
    }

    @PostMapping("/requests")
    @Operation(summary = "Request to add a school (lead capture)")
    public ApiResponse<Map<String, Object>> requestSchool(@Valid @RequestBody SchoolRequestRequest body) {
        Long id = inquiryService.captureSchoolRequest(
                body.name(), body.phone(), body.schoolName(), body.village(), body.message());
        return ApiResponse.ok(Map.of("inquiryId", id, "status", "received"));
    }
}
