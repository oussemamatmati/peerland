package com.geniuslab.profiling.repository;

import com.geniuslab.profiling.model.ImportCsv;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportCsvRepository extends JpaRepository<ImportCsv, Long> {
}
