package com.geniuslab.profiling.event;

import java.util.List;

/** Produit par MS2 (profiling), consomme par MS4 (ml-clustering). Routing key : profile.imported */
public record ProfileImportedEvent(Long importId, List<Long> profileIds, String occurredAt) {
}
