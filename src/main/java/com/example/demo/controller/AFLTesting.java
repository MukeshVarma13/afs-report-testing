package com.example.demo.controller;

import com.example.demo.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;


@Controller
@RequestMapping
public class AFLTesting {

    private final ReportService reportService;

    public AFLTesting(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping(value = "/afl", produces = "text/plain")
    public ResponseEntity<StreamingResponseBody> afl(
            @RequestParam String demo,
            @RequestParam int port
    ) {
        return ResponseEntity.ok(reportService.checkAFL(demo, port));
    }

    @GetMapping(value = "/geometry", produces = "text/plain")
    public ResponseEntity<StreamingResponseBody> geometry(
            @RequestParam String demo,
            @RequestParam int port
    ) {
        return ResponseEntity.ok(reportService.checkGeometry(demo, port));
    }
}
