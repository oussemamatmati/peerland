package com.geniuslab.profiling.service;

import com.geniuslab.profiling.dto.ImportResponse;
import com.geniuslab.profiling.exception.NotFoundException;
import com.geniuslab.profiling.exception.UnsupportedFileTypeException;
import com.geniuslab.profiling.model.ImportCsv;
import com.geniuslab.profiling.repository.ImportCsvRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class ImportService {

    private final ImportCsvRepository importRepo;
    private final ImportProcessor processor;

    public ImportService(ImportCsvRepository importRepo, ImportProcessor processor) {
        this.importRepo = importRepo;
        this.processor = processor;
    }

    /** Valide le fichier, enregistre l'import (PENDING) puis lance le traitement asynchrone. */
    public ImportResponse start(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Fichier CSV vide ou manquant");
        }
        String name = file.getOriginalFilename() == null ? "import.csv" : file.getOriginalFilename();
        if (!name.toLowerCase().endsWith(".csv")) {
            throw new UnsupportedFileTypeException("Seuls les fichiers .csv sont acceptes");
        }
        ImportCsv imp = new ImportCsv();
        imp.setFilename(name);
        imp = importRepo.save(imp);

        processor.process(imp.getId(), file.getBytes()); // @Async
        return ImportResponse.from(imp);
    }

    public ImportResponse get(Long id) {
        return importRepo.findById(id)
                .map(ImportResponse::from)
                .orElseThrow(() -> new NotFoundException("Import introuvable : " + id));
    }
}
