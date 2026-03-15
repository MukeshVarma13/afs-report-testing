package com.example.demo.controller;

import com.example.demo.service.EndfaceEditService;
import com.example.demo.service.EndfaceService;
import com.example.demo.service.GeometryService;
import com.example.demo.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.File;
import java.io.IOException;


@Controller
@RequestMapping
//@RestController
public class AFLTesting {

    private final ReportService reportService;
    private final EndfaceService endfaceService;
    private final GeometryService geometryService;
    private final EndfaceEditService endfaceEditService;

    public AFLTesting(ReportService reportService,
                      EndfaceService endfaceService,
                      GeometryService geometryService,
                      EndfaceEditService endfaceEditService
    ) {
        this.reportService = reportService;
        this.endfaceService = endfaceService;
        this.geometryService = geometryService;
        this.endfaceEditService = endfaceEditService;
    }

    @GetMapping(value = "/endface-test", produces = "text/plain")
    public ResponseEntity<StreamingResponseBody> afl(
            @RequestParam String demo,
            @RequestParam int port
    ) {
        return ResponseEntity.ok(endfaceService.checkAFL(demo, port));
    }

    @GetMapping(value = "/geometry-test", produces = "text/plain")
    public ResponseEntity<StreamingResponseBody> geometry(
            @RequestParam String demo,
            @RequestParam int port
    ) {
        return ResponseEntity.ok(geometryService.checkGeometry(demo, port));
    }

    @GetMapping(value = "/edit-endface-test", produces = "text/plain")
    public ResponseEntity<StreamingResponseBody> edit(
            @RequestParam String path,
            @RequestParam int month,
            @RequestParam int date
    ) throws IOException {
       return ResponseEntity.ok(endfaceEditService.editFolder(path, month, date));
    }

    @GetMapping("/coordination")
    public void coordinate(
            @RequestParam String path
    ) throws IOException {
        reportService.extractCoordinates(new File(path));
    }
}
