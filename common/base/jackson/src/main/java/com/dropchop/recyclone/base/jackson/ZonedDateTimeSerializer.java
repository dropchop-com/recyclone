package com.dropchop.recyclone.base.jackson;

import com.dropchop.recyclone.base.api.model.utils.Iso8601;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.time.ZonedDateTime;

public class ZonedDateTimeSerializer extends JsonSerializer<ZonedDateTime> {

  @Override
  public void serialize(
    ZonedDateTime zonedDateTime,
    JsonGenerator jsonGenerator,
    SerializerProvider serializerProvider) throws IOException {

    jsonGenerator.writeString(Iso8601.DATE_TIME_MS_TZ_FORMATTER.get().format(zonedDateTime));
  }
}
