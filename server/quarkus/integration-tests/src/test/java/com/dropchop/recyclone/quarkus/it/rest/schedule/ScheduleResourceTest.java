package com.dropchop.recyclone.quarkus.it.rest.schedule;

import com.dropchop.recyclone.base.api.common.RecycloneType;
import com.dropchop.recyclone.base.dto.model.invoke.ScheduleQueryParams;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.jpa.repo.schedule.ScheduleEntryRepository;
import com.dropchop.recyclone.base.jpa.repo.schedule.ScheduleTemplateRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static com.dropchop.recyclone.base.api.model.marker.Constants.Implementation.RECYCLONE_DEFAULT;
import static com.dropchop.recyclone.base.api.model.query.Condition.field;
import static com.dropchop.recyclone.base.api.model.query.ConditionOperator.gt;
import static com.dropchop.recyclone.base.api.model.query.ConditionOperator.lt;
import static com.dropchop.recyclone.base.api.model.rest.MediaType.APPLICATION_JSON_DROPCHOP_RESULT;
import static com.dropchop.recyclone.quarkus.it.rest.Constants.ADMIN_USER;
import static com.dropchop.recyclone.quarkus.it.rest.Constants.TEST_PASSWORD;
import static com.dropchop.recyclone.quarkus.it.rest.Constants.USER_USER;
import static io.restassured.RestAssured.given;
import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@QuarkusTest
public class ScheduleResourceTest {

  static final String TEMPLATES = "/api/internal/schedule/template";
  private static final String ENTRIES = "/api/internal/schedule/entry";

  @Inject
  @RecycloneType(RECYCLONE_DEFAULT)
  ObjectMapper mapper;

  @Inject
  ScheduleTemplateRepository templateRepository;

  @Inject
  ScheduleEntryRepository entryRepository;

  void verifyStorage(UUID templateId, UUID id) {
    assertNotNull(templateRepository.findById(templateId));
    assertNotNull(entryRepository.findById(id));
  }

  RequestSpecification request(String accept) {
    return given()
        .config(RestAssuredConfig.config().objectMapperConfig(
            objectMapperConfig().jackson2ObjectMapperFactory((type, charset) -> mapper)
        ))
        .auth().preemptive().basic(ADMIN_USER, TEST_PASSWORD)
        .contentType(APPLICATION_JSON)
        .accept(accept)
        .queryParam("c_level", 4);
  }

  private ScheduleEntry entryReference(String id) {
    ScheduleEntry entry = new ScheduleEntry();
    entry.setId(id);
    return entry;
  }

  ScheduleTemplate templateReference(String id) {
    ScheduleTemplate template = new ScheduleTemplate();
    template.setId(id);
    return template;
  }

  ScheduleTemplate createTemplate(String title) {
    ScheduleTemplate template = new ScheduleTemplate();
    template.setTitle(title);
    template.setStart(ZonedDateTime.parse("2026-12-07T17:00:00Z"));
    template.setEnd(template.getStart().plusMinutes(30));
    template.setRecurrenceRule("FREQ=WEEKLY");
    return request(APPLICATION_JSON).body(List.of(template)).post(TEMPLATES).then()
        .statusCode(200).extract().as(ScheduleTemplate[].class)[0];
  }

  ScheduleTemplate readTemplate(String id) {
    return request(APPLICATION_JSON).get(TEMPLATES + "/" + id).then()
        .statusCode(200).extract().as(ScheduleTemplate[].class)[0];
  }

  private ScheduleEntry readEntry(String id) {
    return request(APPLICATION_JSON).get(ENTRIES + "/" + id).then()
        .statusCode(200).extract().as(ScheduleEntry[].class)[0];
  }

  private ScheduleData recording(String dataId) {
    ScheduleData data = new ScheduleData();
    data.setDataType("recording");
    data.setDataId(dataId);
    return data;
  }

  @Test
  void managesTemplateAndLinkedEntry() {
    ScheduleTemplate template = createTemplate("Weekly broadcast");
    String templateId = template.getId();
    assertNotNull(templateId);
    try {
      assertEquals("FREQ=WEEKLY", template.getRecurrenceRule());
      ScheduleTemplate update = templateReference(templateId);
      update.setRecurrenceRule("FREQ=DAILY");
      request(APPLICATION_JSON_DROPCHOP_RESULT).body(List.of(update)).put(TEMPLATES).then()
          .statusCode(200).body("data[0].title", equalTo("Weekly broadcast"));
      assertEquals("FREQ=DAILY", readTemplate(templateId).getRecurrenceRule());

      ScheduleEntry entry = new ScheduleEntry();
      entry.setTemplate(templateReference(templateId));
      entry.setTitle("Monday");
      entry.setSequenceId(templateId);
      entry.setStart(template.getStart());
      entry.setEnd(template.getEnd());
      entry.setData(List.of(recording("channel-1")));
      String id = request(APPLICATION_JSON_DROPCHOP_RESULT).body(List.of(entry)).post(ENTRIES).then()
          .statusCode(200)
          .body("data[0].template.id", equalTo(templateId))
          .extract().path("data[0].id");
      assertNotNull(id);
      try {
        verifyStorage(UUID.fromString(templateId), UUID.fromString(id));
        ScheduleEntry[] entries = request(APPLICATION_JSON).get(ENTRIES).then()
            .statusCode(200).extract().as(ScheduleEntry[].class);
        assertTrue(Arrays.stream(entries).anyMatch(item -> id.equals(item.getId())));
        assertEquals(0, request(APPLICATION_JSON).get(TEMPLATES + "/" + id).then()
            .statusCode(200).extract().as(ScheduleTemplate[].class).length);
        ScheduleEntry change = entryReference(id);
        change.setTitle("Changed");
        ScheduleEntry updated = request(APPLICATION_JSON).body(List.of(change)).put(ENTRIES).then()
            .statusCode(200).extract().as(ScheduleEntry[].class)[0];
        assertEquals(id, updated.getId());
        request(APPLICATION_JSON_DROPCHOP_RESULT).get(ENTRIES + "/" + id).then()
            .statusCode(200)
            .body("data[0].title", equalTo("Changed"))
            .body("data[0].data[0].dataId", equalTo("channel-1"))
            .body("data[0].template.id", equalTo(templateId));

        ScheduleQueryParams query = ScheduleQueryParams.builder().and(
            field("sequenceId", templateId),
            field("start", lt("2026-12-07T17:15:00Z")),
            field("end", gt("2026-12-07T17:10:00Z"))
        ).build();
        ScheduleEntry[] matches = request(APPLICATION_JSON).body(query).post(ENTRIES + "/search").then()
            .statusCode(200).extract().as(ScheduleEntry[].class);
        assertEquals(1, matches.length);
        assertEquals(id, matches[0].getId());
        ScheduleQueryParams excluded = ScheduleQueryParams.builder()
            .and(field("start", gt("2026-12-07T17:30:00Z")), field("sequenceId", templateId))
            .build();
        assertEquals(0, request(APPLICATION_JSON).body(excluded).post(ENTRIES + "/search").then()
            .statusCode(200).extract().as(ScheduleEntry[].class).length);
      } finally {
        ScheduleEntry deleted = request(APPLICATION_JSON).body(List.of(entryReference(id))).delete(ENTRIES).then()
            .statusCode(200).extract().as(ScheduleEntry[].class)[0];
        assertEquals(id, deleted.getId());
      }
      assertEquals(0, request(APPLICATION_JSON).get(ENTRIES + "/" + id).then()
          .statusCode(200).extract().as(ScheduleEntry[].class).length);
      ScheduleQueryParams excluded = ScheduleQueryParams.builder().and(field("uuid", id)).build();
      assertEquals(0, request(APPLICATION_JSON).body(excluded).post(TEMPLATES + "/search").then()
          .statusCode(200).extract().as(ScheduleTemplate[].class).length);
      ScheduleQueryParams query = ScheduleQueryParams.builder().and(field("uuid", templateId)).build();
      request(APPLICATION_JSON_DROPCHOP_RESULT).body(query).post(TEMPLATES + "/search").then()
          .statusCode(200).body("data[0].id", equalTo(templateId));
    } finally {
      request(APPLICATION_JSON_DROPCHOP_RESULT).body(List.of(templateReference(templateId))).delete(TEMPLATES).then()
          .statusCode(200).body("data[0].id", equalTo(templateId));
    }
    assertEquals(0, request(APPLICATION_JSON).get(TEMPLATES + "/" + templateId).then()
        .statusCode(200).extract().as(ScheduleTemplate[].class).length);
  }

  @Test
  void updatesAndRemovesOwnedData() {
    ScheduleItem segment = new ScheduleItem();
    segment.setTitle("Segment");
    ScheduleEntry entry = new ScheduleEntry();
    entry.setTitle("One-off");
    entry.setStart(ZonedDateTime.parse("2026-12-08T17:00:00Z"));
    entry.setEnd(entry.getStart().plusMinutes(30));
    entry.setData(List.of(recording("original")));
    entry.setItems(List.of(segment));
    String id = request(APPLICATION_JSON).body(List.of(entry)).post(ENTRIES).then()
        .statusCode(200).extract().as(ScheduleEntry[].class)[0].getId();
    try {
      ScheduleEntry stored = readEntry(id);
      ScheduleItem item = stored.getItems().getFirst();
      assertEquals("Segment", item.getTitle());
      assertNotNull(stored.getModified());
      String dataId = stored.getData().getFirst().getId();
      assertEquals(4, UUID.fromString(dataId).version());
      assertEquals(1, UUID.fromString(item.getId()).version());
      request(APPLICATION_JSON).body("""
          [{"id":"%s","end":"2026-12-08T16:00:00Z"}]
          """.formatted(id)).put(ENTRIES).then().statusCode(400);
      assertEquals(stored.getEnd(), readEntry(id).getEnd());

      // DTO serialization omits empty collections. Explicit arrays clear owned children.
      request(APPLICATION_JSON).body("""
          [{"id":"%s","data":[{"id":"%s","dataId":"replacement"}],"items":[]}]
          """.formatted(id, dataId)).put(ENTRIES).then().statusCode(200);
      ScheduleEntry updated = readEntry(id);
      assertTrue(updated.getModified().isAfter(stored.getModified()));
      assertEquals(dataId, updated.getData().getFirst().getId());
      assertEquals("replacement", updated.getData().getFirst().getDataId());
      request(APPLICATION_JSON).get(ENTRIES + "/" + id).then()
          .statusCode(200).body("[0].items", nullValue());
      request(APPLICATION_JSON).body("""
          [{"id":"%s","data":[]}]
          """.formatted(id)).put(ENTRIES).then().statusCode(200);
      request(APPLICATION_JSON).get(ENTRIES + "/" + id).then()
          .statusCode(200).body("[0].data", nullValue());
    } finally {
      request(APPLICATION_JSON).body(List.of(entryReference(id))).delete(ENTRIES).then().statusCode(200);
    }
  }

  @Test
  void rejectsInvalidWrites() {
    request(APPLICATION_JSON).body("""
        [{"items":[{"type":"ScheduleItem","start":"2026-12-07T17:00:00Z","end":"2026-12-07T17:00:00Z"}]}]
        """).post(TEMPLATES).then().statusCode(400);
    ScheduleEntry missing = entryReference(UUID.randomUUID().toString());
    request(APPLICATION_JSON).body(List.of(missing)).put(ENTRIES).then().statusCode(400);
    request(APPLICATION_JSON).body("[{}]").delete(ENTRIES).then().statusCode(400);
    request(APPLICATION_JSON).body("[{}]").put(TEMPLATES).then().statusCode(400);
    request(APPLICATION_JSON).body("""
        [{"start":"2026-12-07T18:00:00Z","end":"2026-12-07T17:00:00Z"}]
        """).post(ENTRIES).then().statusCode(400);
  }

  @Test
  void requiresSchedulePermissions() {
    given().auth().preemptive().basic(USER_USER, TEST_PASSWORD)
        .accept(APPLICATION_JSON).get(ENTRIES).then().statusCode(401);
    given().auth().preemptive().basic(USER_USER, TEST_PASSWORD)
        .contentType(APPLICATION_JSON).accept(APPLICATION_JSON_DROPCHOP_RESULT)
        .body(List.of()).post(TEMPLATES).then().statusCode(401);
  }
}
