package com.geniuslab.profiling.repository;

import com.geniuslab.profiling.model.StudentProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    boolean existsByEmail(String email);

    boolean existsByAccountId(Long accountId);

    @EntityGraph(attributePaths = "answers")
    Optional<StudentProfile> findByAccountId(Long accountId);

    @Override
    @EntityGraph(attributePaths = "answers")
    List<StudentProfile> findAll();

    @Override
    @EntityGraph(attributePaths = "answers")
    Optional<StudentProfile> findById(Long id);
}
