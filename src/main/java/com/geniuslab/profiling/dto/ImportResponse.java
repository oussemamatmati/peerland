package com.geniuslab.profiling.dto;

import com.geniuslab.profiling.model.ImportCsv;
import com.geniuslab.profiling.model.ImportStatus;

import java.time.LocalDateTime;

public record ImportResponse(
        Long id,
        String filename,
        LocalDateTime importedAt,
        ImportStatus status,
        int totalRows,
        int importedRows,
        String errorMessage) {

    public static ImportResponse from(ImportCsv i) {
        return new ImportResponse(i.getId(), i.getFilename(), i.getImportedAt(), i.getStatus(),
                i.getTotalRows(), i.getImportedRows(), i.getErrorMessage());
    }
}
