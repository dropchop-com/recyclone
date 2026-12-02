package com.dropchop.recyclone.quarkus.runtime.registry;

import com.dropchop.recyclone.base.api.model.filtering.JsonSerializationTypeConfig;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleData;
import com.dropchop.recyclone.base.dto.model.schedule.ScheduleInstance;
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
    List<String> types = List.of(ScheduleTemplate.class.getName(), ScheduleInstance.class.getName(),
        ScheduleType.class.getName(), ScheduleGroup.class.getName(), ItemType.class.getName());
    JsonSerializationTypeConfig config = new RegistryRecorder().createJsonSerializationTypeConfig(types).getValue();
    ObjectMapper mapper = new ObjectMapperFactory(config).createObjectMapper();

    ScheduleTemplate template = new ScheduleTemplate();
    template.setRecurrenceRule("FREQ=WEEKLY");
    ScheduleData data = new ScheduleData();
    data.setDataId("recording-1");
    data.setTags(List.of(new ScheduleType("recording"), new ScheduleGroup("broadcast")));
    ScheduleInstance instance = new ScheduleInstance();
    instance.setCreated(ZonedDateTime.parse("2026-12-02T18:00:00+01:00"));
    assertEquals(1, instance.getUuid().version());
    instance.setTemplate(template);
    instance.setData(List.of(data));

    ScheduleInstance restored = assertInstanceOf(
        ScheduleInstance.class, mapper.readValue(mapper.writeValueAsString(instance), ScheduleItem.class)
    );
    assertEquals(instance.getId(), restored.getId());
    assertEquals("FREQ=WEEKLY", restored.getTemplate().getRecurrenceRule());
    ScheduleData restoredData = restored.getData().getFirst();
    assertEquals("recording-1", restoredData.getDataId());
    assertInstanceOf(ScheduleType.class, restoredData.getTags().getFirst());
    assertInstanceOf(ScheduleGroup.class, restoredData.getTags().getLast());
    assertInstanceOf(ItemType.class, mapper.readValue("{\"type\":\"ItemType\"}", Tag.class));
  }
}
