package com.geniuslab.profiling.service;

import com.geniuslab.profiling.dto.*;
import com.geniuslab.profiling.event.AccountRegisteredEvent;
import com.geniuslab.profiling.exception.ConflictException;
import com.geniuslab.profiling.exception.NotFoundException;
import com.geniuslab.profiling.model.Answer;
import com.geniuslab.profiling.model.StudentProfile;
import com.geniuslab.profiling.repository.StudentProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class ProfileService {

    private final StudentProfileRepository repo;

    public ProfileService(StudentProfileRepository repo) {
        this.repo = repo;
    }

    public ProfileResponse create(ProfileRequest r) {
        String email = blankToNull(r.email());
        if (email != null && repo.existsByEmail(email)) {
            throw new ConflictException("Email deja utilise : " + email);
        }
        if (r.accountId() != null && repo.existsByAccountId(r.accountId())) {
            throw new ConflictException("Un profil existe deja pour le compte " + r.accountId());
        }
        StudentProfile p = new StudentProfile();
        p.setAccountId(r.accountId());
        apply(p, r);
        return toResponse(repo.save(p));
    }

    @Transactional(readOnly = true)
    public ProfileResponse get(Long id) {
        return toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public ProfileResponse getByAccount(Long accountId) {
        return repo.findByAccountId(accountId)
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Aucun profil pour le compte " + accountId));
    }

    @Transactional(readOnly = true)
    public List<ProfileResponse> list() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    public ProfileResponse update(Long id, ProfileRequest r) {
        StudentProfile p = find(id);
        String email = blankToNull(r.email());
        if (email != null && !Objects.equals(email, p.getEmail()) && repo.existsByEmail(email)) {
            throw new ConflictException("Email deja utilise : " + email);
        }
        apply(p, r);
        return toResponse(repo.save(p));
    }

    public AnswerResponse addAnswer(Long profileId, AnswerRequest a) {
        StudentProfile p = find(profileId);
        p.addAnswer(new Answer(a.question(), a.value()));
        repo.saveAndFlush(p);
        Answer saved = p.getAnswers().get(p.getAnswers().size() - 1);
        return new AnswerResponse(saved.getId(), saved.getQuestion(), saved.getValue());
    }

    /** Appele par le listener RabbitMQ : cree un profil vide pour chaque nouvel etudiant. */
    public void createFromAccount(AccountRegisteredEvent e) {
        if (!"STUDENT".equalsIgnoreCase(e.role())) {
            return;
        }
        if (repo.existsByAccountId(e.accountId())) {
            return; // idempotence : message rejoue
        }
        String email = blankToNull(e.email());
        StudentProfile p = new StudentProfile();
        p.setAccountId(e.accountId());
        if (email != null && !repo.existsByEmail(email)) {
            p.setEmail(email);
        }
        repo.save(p);
    }

    // ------------------------------------------------------------------
    private StudentProfile find(Long id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Profil introuvable : " + id));
    }

    private void apply(StudentProfile p, ProfileRequest r) {
        p.setFirstname(r.firstname());
        p.setLastname(r.lastname());
        p.setLevel(r.level());
        p.setEmail(blankToNull(r.email()));
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private ProfileResponse toResponse(StudentProfile p) {
        List<AnswerResponse> answers = p.getAnswers().stream()
                .map(a -> new AnswerResponse(a.getId(), a.getQuestion(), a.getValue()))
                .toList();
        return new ProfileResponse(p.getId(), p.getAccountId(), p.getEmail(),
                p.getFirstname(), p.getLastname(), p.getLevel(), answers);
    }
}
