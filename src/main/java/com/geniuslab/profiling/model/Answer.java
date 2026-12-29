package com.geniuslab.profiling.model;

import jakarta.persistence.*;

@Entity
@Table(name = "answer")
public class Answer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String question;

    @Column(name = "answer_value", nullable = false, length = 1000)
    private String value;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id")
    private StudentProfile profile;

    protected Answer() {}

    public Answer(String question, String value) {
        this.question = question;
        this.value = value;
    }

    public Long getId() { return id; }
    public String getQuestion() { return question; }
    public String getValue() { return value; }
    public StudentProfile getProfile() { return profile; }
    public void setProfile(StudentProfile profile) { this.profile = profile; }
}
