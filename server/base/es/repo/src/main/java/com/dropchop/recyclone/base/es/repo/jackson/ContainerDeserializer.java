package com.dropchop.recyclone.base.es.repo.jackson;

import com.dropchop.recyclone.base.dto.model.rest.AggregationResult.BaseContainer;
import com.dropchop.recyclone.base.dto.model.rest.AggregationResult.CompoundContainer;
import com.dropchop.recyclone.base.dto.model.rest.AggregationResult.Container;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;

public class ContainerDeserializer extends JsonDeserializer<BaseContainer> {

  @Override
  public BaseContainer deserialize(JsonParser p, DeserializationContext ctx) throws IOException {
    ObjectCodec oc = p.getCodec();
    JsonNode node = oc.readTree(p);
    if (!node.isObject()) {
      return (BaseContainer) ctx.handleUnexpectedToken(BaseContainer.class, p);
    }

    Class<? extends BaseContainer> containerClass = node.path("key").isArray() || node.path("components").isArray()
            ? CompoundContainer.class
            : Container.class;
    try (JsonParser nodeParser = node.traverse(oc)) {
      nodeParser.nextToken();
      return ctx.readValue(nodeParser, containerClass);
    }
  }
}
