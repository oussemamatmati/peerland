package com.geniuslab.profiling.web;

import com.geniuslab.profiling.dto.*;
import com.geniuslab.profiling.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ProfileService service;

    public ProfileController(ProfileService service) {
        this.service = service;
    }

    /** 201, 400, 409 */
    @PostMapping
    public ResponseEntity<ProfileResponse> create(@Valid @RequestBody ProfileRequest request) {
        ProfileResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    /** Liste complete (utilisee par MS4 ml-clustering et l'enseignant). */
    @GetMapping
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public List<ProfileResponse> list() {
        return service.list();
    }

    /** 200, 404 - appele aussi en Feign par MS3 et MS4 */
    @GetMapping("/{id}")
    public ProfileResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    /** Pratique pour le front : retrouver le profil d'un compte MS1. */
    @GetMapping("/by-account/{accountId}")
    public ProfileResponse getByAccount(@PathVariable Long accountId) {
        return service.getByAccount(accountId);
    }

    /** 200, 400, 404 */
    @PutMapping("/{id}")
    public ProfileResponse update(@PathVariable Long id, @Valid @RequestBody ProfileRequest request) {
        return service.update(id, request);
    }

    /** 201, 400, 404 */
    @PostMapping("/{id}/answers")
    public ResponseEntity<AnswerResponse> addAnswer(@PathVariable Long id,
                                                    @Valid @RequestBody AnswerRequest request) {
        return ResponseEntity.status(201).body(service.addAnswer(id, request));
    }
}
