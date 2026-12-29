package com.geniuslab.profiling.service;

import com.geniuslab.profiling.event.ProfileImportedEvent;
import com.geniuslab.profiling.messaging.ProfileEventPublisher;
import com.geniuslab.profiling.model.Answer;
import com.geniuslab.profiling.model.ImportCsv;
import com.geniuslab.profiling.model.ImportStatus;
import com.geniuslab.profiling.model.StudentProfile;
import com.geniuslab.profiling.repository.ImportCsvRepository;
import com.geniuslab.profiling.repository.StudentProfileRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Traitement asynchrone d'un CSV.
 * Colonnes obligatoires : firstname, lastname. Optionnelles : email, level.
 * Toute autre colonne (ex: skills, gpa, language) devient une Answer (question = nom de colonne).
 * Separateur ',' ou ';' detecte automatiquement.
 */
@Component
public class ImportProcessor {

    private static final Logger log = LoggerFactory.getLogger(ImportProcessor.class);
    private static final Set<String> STANDARD = Set.of("firstname", "lastname", "email", "level");

    private final StudentProfileRepository profileRepo;
    private final ImportCsvRepository importRepo;
    private final ProfileEventPublisher publisher;

    public ImportProcessor(StudentProfileRepository profileRepo,
                           ImportCsvRepository importRepo,
                           ProfileEventPublisher publisher) {
        this.profileRepo = profileRepo;
        this.importRepo = importRepo;
        this.publisher = publisher;
    }

    @Async
    public void process(Long importId, byte[] content) {
        ImportCsv imp = importRepo.findById(importId).orElseThrow();
        imp.setStatus(ImportStatus.PROCESSING);
        importRepo.save(imp);

        try {
            byte[] data = stripBom(content);
            CSVFormat format = CSVFormat.DEFAULT.builder()
                    .setDelimiter(detectDelimiter(data))
                    .setHeader().setSkipHeaderRecord(true)
                    .setIgnoreEmptyLines(true).setTrim(true)
                    .build();

            List<Long> createdIds = new ArrayList<>();
            int total = 0;

            try (Reader reader = new InputStreamReader(new ByteArrayInputStream(data), StandardCharsets.UTF_8);
                 CSVParser parser = format.parse(reader)) {

                for (CSVRecord rec : parser) {
                    total++;
                    Map<String, String> row = rec.toMap();
                    String first = get(row, "firstname");
                    String last = get(row, "lastname");
                    if (first == null || last == null) {
                        continue; // ligne invalide, ignoree
                    }
                    String email = get(row, "email");
                    if (email != null && profileRepo.existsByEmail(email)) {
                        continue; // deja importe
                    }
                    StudentProfile p = new StudentProfile();
                    p.setFirstname(first);
                    p.setLastname(last);
                    p.setEmail(email);
                    p.setLevel(get(row, "level"));
                    row.forEach((col, val) -> {
                        String c = col.trim().toLowerCase();
                        if (!STANDARD.contains(c) && val != null && !val.isBlank()) {
                            p.addAnswer(new Answer(col.trim(), val.trim()));
                        }
                    });
                    createdIds.add(profileRepo.save(p).getId());
                }
            }

            imp.setTotalRows(total);
            imp.setImportedRows(createdIds.size());
            imp.setStatus(ImportStatus.DONE);
            importRepo.save(imp);

            publisher.publishProfileImported(
                    new ProfileImportedEvent(importId, createdIds, Instant.now().toString()));

        } catch (Exception e) {
            log.error("Echec de l'import {}", importId, e);
            imp.setStatus(ImportStatus.FAILED);
            imp.setErrorMessage(e.getMessage());
            importRepo.save(imp);
        }
    }

    private static String get(Map<String, String> row, String key) {
        for (Map.Entry<String, String> e : row.entrySet()) {
            if (e.getKey() != null && e.getKey().trim().equalsIgnoreCase(key)) {
                String v = e.getValue();
                return (v == null || v.isBlank()) ? null : v.trim();
            }
        }
        return null;
    }

    private static byte[] stripBom(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xEF && (b[1] & 0xFF) == 0xBB && (b[2] & 0xFF) == 0xBF) {
            byte[] out = new byte[b.length - 3];
            System.arraycopy(b, 3, out, 0, out.length);
            return out;
        }
        return b;
    }

    private static char detectDelimiter(byte[] b) {
        String head = new String(b, StandardCharsets.UTF_8);
        int nl = head.indexOf('\n');
        String firstLine = nl >= 0 ? head.substring(0, nl) : head;
        return (firstLine.contains(";") && !firstLine.contains(",")) ? ';' : ',';
    }
}
