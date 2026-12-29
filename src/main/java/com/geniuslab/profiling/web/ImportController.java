package com.geniuslab.profiling.web;

import com.geniuslab.profiling.dto.ImportResponse;
import com.geniuslab.profiling.service.ImportService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/imports")
@PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
public class ImportController {

    private final ImportService service;

    public ImportController(ImportService service) {
        this.service = service;
    }

    /** 202 (traitement asynchrone), 400, 415 */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResponse> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.accepted().body(service.start(file));
    }

    /** Suivi du statut de l'import : 200, 404 */
    @GetMapping("/{id}")
    public ImportResponse status(@PathVariable Long id) {
        return service.get(id);
    }
}
