package com.dropchop.recyclone.quarkus.runtime.rest.jaxrs;

import com.dropchop.recyclone.base.api.model.invoke.ServiceException;
import com.dropchop.recyclone.base.dto.model.invoke.WriteParams;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OptimisticConcurrencyTest {

  @Test
  void bothRepresentationsUseTheSameModificationInstant() {
    ZonedDateTime modified = ZonedDateTime.parse("2026-12-02T18:00:00.123456789+01:00[Europe/Ljubljana]");
    WriteParams params = new WriteParams();
    OptimisticConcurrency.bindIfMatch(params, "\"2026-12-02T17:00:00.123456789Z\"");
    assertEquals(modified.toInstant(), OptimisticConcurrency.requireExpectedModified(params).toInstant());
    OptimisticConcurrency.bindIfMatch(params, "\"2026-12-02T17:00:00.123456789Z-dropchop\"");
    assertEquals(modified.toInstant(), OptimisticConcurrency.requireExpectedModified(params).toInstant());
  }

  @Test
  void rejectsMissingOrInvalidModificationTimestamps() {
    WriteParams params = new WriteParams();
    assertThrows(ServiceException.class, () -> OptimisticConcurrency.requireExpectedModified(params));
    OptimisticConcurrency.bindIfMatch(params, "\"invalid\"");
    assertThrows(ServiceException.class, () -> OptimisticConcurrency.requireExpectedModified(params));
  }
}
