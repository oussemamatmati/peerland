package esprit.peerlearn.tutoring_service.controller;

import esprit.peerlearn.tutoring_service.client.TutorDto;
import esprit.peerlearn.tutoring_service.dto.HelpRequestDto;
import esprit.peerlearn.tutoring_service.dto.AcceptDto;
import esprit.peerlearn.tutoring_service.dto.RatingDto;
import esprit.peerlearn.tutoring_service.dto.StatusDto;
import esprit.peerlearn.tutoring_service.entity.HelpRequest;
import esprit.peerlearn.tutoring_service.entity.TutoringSession;
import esprit.peerlearn.tutoring_service.service.TutoringService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import esprit.peerlearn.tutoring_service.config.AuthUser;
@RestController
@RequestMapping("/api/tutoring")
@RequiredArgsConstructor
public class TutoringController {

    private final TutoringService service;

    @PostMapping("/requests")
    public ResponseEntity<HelpRequest> createRequest(@Valid @RequestBody HelpRequestDto dto,
                                                     @AuthenticationPrincipal AuthUser user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRequest(dto, user));
    }

    @GetMapping("/requests/{id}/tutors")
    public List<TutorDto> proposeTutors(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return service.proposeTutors(id, authorization);
    }

    @PostMapping("/requests/{id}/accept")
    public ResponseEntity<TutoringSession> accept(
            @PathVariable Long id,
            @Valid @RequestBody AcceptDto dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.accept(id, dto));
    }

    @GetMapping("/sessions")
    public List<TutoringSession> sessions(@RequestParam Long userId) {
        return service.sessionsOf(userId);
    }

    @PatchMapping("/sessions/{id}/status")
    public TutoringSession changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusDto dto
    ) {
        return service.changeStatus(id, dto.status());
    }

    @PostMapping("/sessions/{id}/rating")
    public TutoringSession rate(
            @AuthenticationPrincipal AuthUser user,
            @PathVariable Long id,
            @Valid @RequestBody RatingDto dto
    ) {
        return service.rate(id, dto.rating(), user);
    }
}
