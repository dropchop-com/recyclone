package com.dropchop.recyclone.quarkus.runtime.registry;

import com.dropchop.recyclone.base.api.model.filtering.JsonSerializationTypeConfig;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleEntry;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleItem;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleTemplate;
import com.dropchop.recyclone.base.dto.model.schedule.tag.ScheduleGroup;
import com.dropchop.recyclone.base.dto.model.schedule.tag.ScheduleType;
import com.dropchop.recyclone.base.dto.model.tagging.NamedTag;
import com.dropchop.recyclone.base.dto.model.tagging.Tag;
import com.dropchop.recyclone.base.jackson.ObjectMapperFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class ScheduleItemSerializationTest {

  public static class ItemType extends NamedTag {
  }

  @Test
  void registersAndRoundTripsSchedulingTypesAlongsideLegacyTags() throws Exception {
    List<String> types = List.of(
        ScheduleItem.class.getName(), ScheduleTemplate.class.getName(), ScheduleEntry.class.getName(),
        ScheduleType.class.getName(), ScheduleGroup.class.getName(), ItemType.class.getName()
    );
    JsonSerializationTypeConfig config = new RegistryRecorder().createJsonSerializationTypeConfig(types).getValue();
    ObjectMapper mapper = new ObjectMapperFactory(config).createObjectMapper();

    ScheduleTemplate template = new ScheduleTemplate();
    template.setRecurrenceRule("FREQ=WEEKLY");
    ScheduleData data = new ScheduleData();
    data.setDataId("recording-1");
    data.setTags(List.of(new ScheduleType("recording"), new ScheduleGroup("broadcast")));
    ScheduleEntry entry = new ScheduleEntry();
    entry.setCreated(ZonedDateTime.parse("2026-12-02T18:00:00+01:00"));
    assertEquals(1, entry.getUuid().version());
    entry.setTemplate(template);
    entry.setData(List.of(data));
    entry.setItems(List.of(mapper.readValue("{\"type\":\"ScheduleItem\"}", ScheduleItem.class)));

    ScheduleEntry restored = assertInstanceOf(
        ScheduleEntry.class, mapper.readValue(mapper.writeValueAsString(entry), ScheduleItem.class)
    );
    assertEquals(entry.getId(), restored.getId());
    assertEquals("ScheduleEntry", restored.getType());
    assertEquals("ScheduleItem", restored.getItems().getFirst().getType());
    assertEquals("FREQ=WEEKLY", restored.getTemplate().getRecurrenceRule());
    ScheduleData restoredData = restored.getData().getFirst();
    assertEquals("recording-1", restoredData.getDataId());
    assertInstanceOf(ScheduleType.class, restoredData.getTags().getFirst());
    assertInstanceOf(ScheduleGroup.class, restoredData.getTags().getLast());
    assertInstanceOf(ItemType.class, mapper.readValue("{\"type\":\"ItemType\"}", Tag.class));
  }
}
