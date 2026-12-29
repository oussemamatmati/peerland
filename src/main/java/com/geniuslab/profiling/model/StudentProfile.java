package com.geniuslab.profiling.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "student_profile")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Reference vers MS1 (Account.id) : pas de cle etrangere inter-services. */
    @Column(unique = true)
    private Long accountId;

    @Column(unique = true)
    private String email;

    private String firstname;
    private String lastname;
    private String level;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Answer> answers = new ArrayList<>();

    public void addAnswer(Answer a) {
        a.setProfile(this);
        answers.add(a);
    }

    public Long getId() { return id; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFirstname() { return firstname; }
    public void setFirstname(String firstname) { this.firstname = firstname; }
    public String getLastname() { return lastname; }
    public void setLastname(String lastname) { this.lastname = lastname; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public List<Answer> getAnswers() { return answers; }
}
