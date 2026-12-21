package esprit.peerlearn.tutoring_service.service;

import esprit.peerlearn.tutoring_service.dto.HelpRequestDto;
import esprit.peerlearn.tutoring_service.dto.AcceptDto;
import esprit.peerlearn.tutoring_service.client.ProfileClient;
import esprit.peerlearn.tutoring_service.client.TutorDto;
import esprit.peerlearn.tutoring_service.entity.HelpRequest;
import esprit.peerlearn.tutoring_service.entity.SessionStatus;
import esprit.peerlearn.tutoring_service.entity.TutoringSession;
import esprit.peerlearn.tutoring_service.repository.HelpRequestRepository;
import esprit.peerlearn.tutoring_service.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TutoringService {

    private final HelpRequestRepository requests;
    private final SessionRepository sessions;
    private final ProfileClient profileClient;

    public HelpRequest createRequest(HelpRequestDto dto) {
        HelpRequest request = new HelpRequest();
        request.setStudentId(dto.studentId());
        request.setCourseId(dto.courseId());
        request.setTopic(dto.topic());
        request.setStatus("OPEN");
        return requests.save(request);
    }

    public List<TutoringSession> sessionsOf(Long userId) {
        return sessions.findByUser(userId);
    }

    public List<TutorDto> proposeTutors(Long requestId, String authorization) {
        HelpRequest request = requests.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Demande introuvable"
                ));
        return profileClient.getTutors(request.getCourseId(), authorization);
    }

    @Transactional
    public TutoringSession accept(Long requestId, AcceptDto dto) {
        HelpRequest request = requests.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Demande introuvable"
                ));

        if (dto.tutorId().equals(request.getStudentId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tu ne peux pas être ton propre tuteur"
            );
        }

        if (sessions.existsByTutorIdAndScheduledAtAndStatus(
                dto.tutorId(),
                dto.scheduledAt(),
                SessionStatus.PLANNED
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Le tuteur a déjà une séance à cet horaire"
            );
        }

        TutoringSession session = new TutoringSession();
        session.setTutorId(dto.tutorId());
        session.setScheduledAt(dto.scheduledAt());
        session.setDurationMin(dto.durationMin());
        session.setStatus(SessionStatus.PLANNED);
        session.setHelpRequest(request);

        request.setStatus("MATCHED");
        requests.save(request);
        return sessions.save(session);
    }

    @Transactional
    public TutoringSession changeStatus(Long sessionId, SessionStatus newStatus) {
        TutoringSession session = sessions.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Séance introuvable"
                ));

        if (session.getStatus() != SessionStatus.PLANNED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette séance est déjà terminée ou annulée"
            );
        }
        if (newStatus == SessionStatus.PLANNED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Choisis DONE ou CANCELLED"
            );
        }

        session.setStatus(newStatus);
        return sessions.save(session);
    }

    @Transactional
    public TutoringSession rate(Long sessionId, int rating) {
        TutoringSession session = sessions.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Séance introuvable"
                ));

        if (session.getStatus() != SessionStatus.DONE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "On ne peut noter qu'une séance terminée (DONE)"
            );
        }
        if (session.getRating() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cette séance a déjà une note"
            );
        }

        session.setRating(rating);
        return sessions.save(session);
    }
}
