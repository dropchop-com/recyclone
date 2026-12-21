package com.dropchop.recyclone.quarkus.it.rest.schedule;

import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.es.repo.schedule.EsScheduleEntryRepository;
import com.dropchop.recyclone.base.es.repo.schedule.EsScheduleTemplateRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.dropchop.recyclone.base.api.model.marker.Constants.Implementation.RECYCLONE_ES_DEFAULT;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@QuarkusTest
@TestProfile(ElasticScheduleResourceTest.ElasticProfile.class)
public class ElasticScheduleResourceTest extends ScheduleResourceTest {

  @Inject
  EsScheduleTemplateRepository templates;

  @Inject
  EsScheduleEntryRepository entries;

  @Override
  void verifyStorage(UUID templateId, UUID id) {
    assertNotNull(templates.findById(templateId));
    assertNotNull(entries.findById(id));
  }

  @Test
  void createCannotOverwriteAnExistingTemplate() {
    ScheduleTemplate duplicate = createTemplate("Original");
    String id = duplicate.getId();
    try {
      duplicate.setTitle("Replacement");
      request(APPLICATION_JSON).body(List.of(duplicate)).post(TEMPLATES).then().statusCode(400);
      assertEquals("Original", readTemplate(id).getTitle());
    } finally {
      request(APPLICATION_JSON).body(List.of(templateReference(id))).delete(TEMPLATES).then().statusCode(200);
    }
  }

  @Override
  ZoneId defaultScheduleZone() {
    return ZoneId.of("America/New_York");
  }

  @Override
  int minimumMinutes() {
    return 10;
  }

  @Override
  int maximumDays() {
    return 14;
  }

  public static class ElasticProfile implements QuarkusTestProfile {

    @Override
    public Map<String, String> getConfigOverrides() {
      return Map.of(
          "recyclone.schedule.min-recurrence-interval", "PT10M",
          "recyclone.schedule.max-entry-generate-horizon", "P14D",
          "recyclone.schedule.time-zone", "America/New_York",
          "quarkus.recyclone.injection-points-config.target-qualifier", RECYCLONE_ES_DEFAULT
      );
    }
  }
}
