package com.example.demo.controller;

import com.example.demo.service.*;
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
    private final EditGeometry editGeometry;
    private final ViaviEndface viaviEndface;

    public AFLTesting(ReportService reportService,
                      EndfaceService endfaceService,
                      GeometryService geometryService,
                      EndfaceEditService endfaceEditService, EditGeometry editGeometry, ViaviEndface viaviEndface
    ) {
        this.reportService = reportService;
        this.endfaceService = endfaceService;
        this.geometryService = geometryService;
        this.endfaceEditService = endfaceEditService;
        this.editGeometry = editGeometry;
        this.viaviEndface = viaviEndface;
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
    ) {
       return ResponseEntity.ok(endfaceEditService.editFolder(path, month, date));
    }

    @GetMapping(value = "/edit-geometry", produces = "text/plain")
    public ResponseEntity<StreamingResponseBody> editGeo(
            @RequestParam String path,
            @RequestParam String targetText,
            @RequestParam String text
    ) {
        return ResponseEntity.ok(editGeometry.editFolder(path, targetText, text, 88,96,105));
    }

    @GetMapping(value = "/viavi-endface", produces = "text/plain")
    public ResponseEntity<StreamingResponseBody> viaviEndface(
            @RequestParam String demo,
            @RequestParam int port
    ) {
        return ResponseEntity.ok(viaviEndface.checkAFL(demo, port));
    }

//    @GetMapping("/coordination")
    public void coordinate(
            @RequestParam String path
    ) throws IOException {
        reportService.extractCoordinates(new File(path));
    }
}
