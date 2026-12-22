package com.tdb.prasadam.controller;

import com.tdb.prasadam.dto.DailyCollectionReport;
import com.tdb.prasadam.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Reports", description = "Finance reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/temples/{templeCode}/reports/daily-collection")
    @Operation(summary = "Total amount and count per item for orders placed on a date (IST), excluding cancelled")
    public DailyCollectionReport dailyCollection(
            @PathVariable String templeCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reportService.dailyCollection(templeCode, date);
    }
}
