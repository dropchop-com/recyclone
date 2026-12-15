package com.dropchop.recyclone.base.jpa.model.schedule;

import com.dropchop.recyclone.base.api.model.utils.Uuid;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
class JpaScheduleItemTest {

  @Test
  void derivesIdentityFromCreationTime() {
    ZonedDateTime created = ZonedDateTime.parse("2026-12-07T18:00:00+01:00");
    for (JpaScheduleItem entry : List.of(new JpaScheduleEntry(), new JpaScheduleTemplate())) {
      entry.setCreated(created);
      assertEquals(created.toInstant(), Uuid.toInstant(entry.getUuid()));
    }
  }
}
