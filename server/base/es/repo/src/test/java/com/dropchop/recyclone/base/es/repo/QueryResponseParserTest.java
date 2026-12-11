package com.dropchop.recyclone.base.es.repo;

import com.dropchop.recyclone.base.dto.model.invoke.QueryParams;
import com.dropchop.recyclone.base.dto.model.rest.AggregationResult;
import com.dropchop.recyclone.base.dto.model.rest.AggregationResult.BaseContainer;
import com.dropchop.recyclone.base.es.repo.QueryResponseParser.SearchResultMetadata;
import com.dropchop.recyclone.base.es.repo.jackson.ContainerDeserializer;
import com.dropchop.recyclone.base.es.repo.listener.AggregationResultConsumer;
import com.dropchop.recyclone.base.es.repo.listener.QueryResultConsumer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class QueryResponseParserTest {

  private ObjectMapper aggregationMapper() {
    ObjectMapper mapper = new ObjectMapper();
    SimpleModule module = new SimpleModule();
    module.addDeserializer(BaseContainer.class, new ContainerDeserializer());
    return mapper.registerModule(module);
  }

  private InputStream getTestResource(String resourceName) {
    InputStream is = getClass().getResourceAsStream("/" + resourceName);
    assertNotNull(is, "Test resource " + resourceName + " not found!");
    return is;
  }

  @Test
  void parse1() throws IOException {
    Map<String, AggregationResult> aggResult = new HashMap<>();
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    Map<String, ?> result = new HashMap<>();
    List<Map<String, ?>> results = new ArrayList<>();
    QueryResultConsumer<Map<String, ?>> listener = (r) -> {
      results.add(r);
      return QueryResultConsumer.Progress.CONTINUE;
    };

    ObjectMapper mapper = aggregationMapper();
    AggregationResultConsumer aggListener = aggResult::put;

    try (InputStream is = getTestResource("elasticsearch-resp-1.json")) {
      QueryResponseParser parser = new QueryResponseParser(mapper);
      @SuppressWarnings("unchecked")
      SearchResultMetadata metadata = parser.parse(
          is,
          new QueryParams(),
          (Class<Map<String, ?>>) result.getClass(),
          List.of(listener),
          List.of(aggListener)
      );
      assertNotNull(metadata);
      assertEquals(668659, metadata.getTotalHits());
      assertEquals(10, metadata.getHits());
      assertEquals(10, results.size());
      assertEquals(1, aggResult.size());
      AggregationResult subAgg = aggResult.get("media_0_uuid_LFN_Media");
      assertEquals(1500, subAgg.getContainers().size());
      String json = mapper.writeValueAsString(aggResult);
      assertFalse(json.isBlank());
    }
  }


  @Test
  void parse2() throws IOException {
    Map<String, AggregationResult> aggResult = new HashMap<>();
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    Map<String, ?> result = new HashMap<>();
    QueryResultConsumer<Map<String, ?>> listener = (r) -> QueryResultConsumer.Progress.CONTINUE;

    ObjectMapper mapper = aggregationMapper();
    AggregationResultConsumer aggListener = aggResult::put;

    try (InputStream is = getTestResource("elasticsearch-resp-2.json")) {
      QueryResponseParser parser = new QueryResponseParser(mapper);
      @SuppressWarnings("unchecked")
      SearchResultMetadata metadata = parser.parse(
          is,
          new QueryParams(),
          (Class<Map<String, ?>>) result.getClass(),
          List.of(listener),
          List.of(aggListener)
      );
      assertNotNull(metadata);
      AggregationResult subAgg = aggResult.get("distributed");
      assertEquals(9, subAgg.getContainers().size());
      AggregationResult.BaseContainer container = subAgg.getContainers().get(7);
      assertEquals(3, container.getResults().size());
      subAgg = container.getResults().get("neutralTags");
      assertNotNull(subAgg);
      assertEquals(2, subAgg.getContainers().size());
      assertNotNull(subAgg.getContainers().getFirst());
      assertNotNull(subAgg.getContainers().getLast());
      String json = mapper.writeValueAsString(aggResult);
      assertFalse(json.isBlank());
    }
  }

  @Test
  void parse3() throws IOException {
    Map<String, AggregationResult> aggResult = new HashMap<>();
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    Map<String, ?> result = new HashMap<>();
    QueryResultConsumer<Map<String, ?>> listener = (r) -> QueryResultConsumer.Progress.CONTINUE;

    ObjectMapper mapper = aggregationMapper();
    AggregationResultConsumer aggListener = aggResult::put;

    try (InputStream is = getTestResource("elasticsearch-resp-3.json")) {
      QueryResponseParser parser = new QueryResponseParser(mapper);
      //noinspection unchecked
      parser.parse(
          is,
          new QueryParams(),
          (Class<Map<String, ?>>) result.getClass(),
          List.of(listener),
          List.of(aggListener)
      );
      AggregationResult subAgg = aggResult.get("publisher");
      AggregationResult.BaseContainer container = subAgg.getContainers().get(3);
      subAgg = container.getResults().get("neutralTags");
      assertEquals(3, subAgg.getContainers().size());
      String json = mapper.writeValueAsString(aggResult);
      assertFalse(json.isBlank());
    }
  }

  @Test
  void parse4() throws IOException {
    Map<String, AggregationResult> aggResult = new HashMap<>();
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    Map<String, ?> result = new HashMap<>();
    QueryResultConsumer<Map<String, ?>> listener = (r) -> QueryResultConsumer.Progress.CONTINUE;

    ObjectMapper mapper = aggregationMapper();
    AggregationResultConsumer aggListener = aggResult::put;

    try (InputStream is = getTestResource("elasticsearch-resp-4.json")) {
      QueryResponseParser parser = new QueryResponseParser(mapper);
      //noinspection unchecked
      parser.parse(
          is,
          new QueryParams(),
          (Class<Map<String, ?>>) result.getClass(),
          List.of(listener),
          List.of(aggListener)
      );
      AggregationResult subAgg = aggResult.get("mediaAuthors");
      AggregationResult.CompoundContainer container = assertInstanceOf(
          AggregationResult.CompoundContainer.class, subAgg.getContainers().getFirst()
      );
      List<String> values = container.getKey();
      List<String> expected = Arrays.asList(
          "org.dropchop.jop.beans.Media#a180a2b9-f7f6-4d0e-8ad6-6a499ebb52b4#Sta.si",
          "org.dropchop.jop.beans.Author#03f20437-5321-406e-83a3-adb3a4ce08ae#STA",
          null
      );
      assertEquals(expected, values);
      assertEquals(
          "org.dropchop.jop.beans.Media#a180a2b9-f7f6-4d0e-8ad6-6a499ebb52b4#Sta.si|org.dropchop.jop.beans.Author#03f20437-5321-406e-83a3-adb3a4ce08ae#STA|null",
          container.getKeyAsString()
      );
      assertInstanceOf(String.class, values.get(0));
      assertInstanceOf(String.class, values.get(1));
      assertNull(values.get(2));
      JsonNode serialized = mapper.readTree(mapper.writeValueAsString(container));
      assertEquals(mapper.valueToTree(expected), serialized.get("key"));
      assertEquals(container.getKeyAsString(), serialized.get("key_as_string").asText());
      assertFalse(serialized.has("keys"));
    }
  }

  @Test
  void parse5() throws IOException {
    Map<String, AggregationResult> aggResult = new HashMap<>();
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    Map<String, ?> result = new HashMap<>();
    QueryResultConsumer<Map<String, ?>> listener = (r) -> QueryResultConsumer.Progress.CONTINUE;

    ObjectMapper mapper = aggregationMapper();
    AggregationResultConsumer aggListener = aggResult::put;

    try (InputStream is = getTestResource("elasticsearch-resp-5.json")) {
      QueryResponseParser parser = new QueryResponseParser(mapper);
      //noinspection unchecked
      parser.parse(
          is,
          new QueryParams(),
          (Class<Map<String, ?>>) result.getClass(),
          List.of(listener),
          List.of(aggListener)
      );
      AggregationResult subAgg = aggResult.get("distributedNeutralTags");
      AggregationResult.CompoundContainer container = assertInstanceOf(
          AggregationResult.CompoundContainer.class, subAgg.getContainers().getFirst()
      );
      List<String> values = container.getKey();
      List<String> expected = Arrays.asList(
          "1761523200000",
          "org.dropchop.jop.beans.tags.CustomerTopicGroup#347cc80d-913a-3934-860f-f3cf811f5f3c#6b0c6833-24d8-4c85-aafb-529593d6976e",
          null
      );
      assertEquals(expected, values);
      assertEquals(
          "2025-10-27T00:00:00.000Z|org.dropchop.jop.beans.tags.CustomerTopicGroup#347cc80d-913a-3934-860f-f3cf811f5f3c#6b0c6833-24d8-4c85-aafb-529593d6976e|null",
          container.getKeyAsString()
      );
      assertInstanceOf(String.class, values.get(0));
      assertInstanceOf(String.class, values.get(1));
      assertNull(values.get(2));
      JsonNode serialized = mapper.readTree(mapper.writeValueAsString(container));
      assertEquals(mapper.valueToTree(expected), serialized.get("key"));
      assertEquals(container.getKeyAsString(), serialized.get("key_as_string").asText());
      assertFalse(serialized.has("keys"));
    }
  }

  @Test
  void parse6() throws IOException {
    Map<String, AggregationResult> aggResult = new HashMap<>();
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    Map<String, ?> result = new HashMap<>();
    QueryResultConsumer<Map<String, ?>> listener = (r) -> QueryResultConsumer.Progress.CONTINUE;

    ObjectMapper mapper = aggregationMapper();
    AggregationResultConsumer aggListener = aggResult::put;

    try (InputStream is = getTestResource("elasticsearch-resp-4.json")) {
      QueryResponseParser parser = new QueryResponseParser(mapper);
      //noinspection unchecked
      parser.parse(
          is,
          new QueryParams(),
          (Class<Map<String, ?>>) result.getClass(),
          List.of(listener),
          List.of(aggListener)
      );
      assertEquals(Set.of(
          "country", "neutralTags", "locality", "positiveTags", "mediaTags", "publisher",
          "distributed", "media", "negativeTags", "authors", "tags", "mediaAuthors"
      ), aggResult.keySet());
      List<AggregationResult.BaseContainer> publishers = aggResult.get("publisher").getContainers();
      assertEquals(18, publishers.size());
      AggregationResult.Container publisher = assertInstanceOf(AggregationResult.Container.class, publishers.getFirst());
      assertEquals(
          "org.dropchop.jop.beans.Publisher#17c599fd-350d-4484-8509-ef552ecf44ab#Slovenska tiskovna agencija",
          publisher.getKey()
      );
      assertEquals(16L, publisher.getDocCount());
      List<AggregationResult.BaseContainer> dates = aggResult.get("distributed").getContainers();
      assertEquals(8, dates.size());
      AggregationResult.Container date = assertInstanceOf(AggregationResult.Container.class, dates.getFirst());
      assertEquals("1761696000000", date.getKey());
      assertEquals("2025-10-29T00:00:00.000Z", date.getKeyAsString());
      assertEquals(14L, date.getDocCount());
    }
  }

  @Test
  void parse7() throws IOException {
    Map<String, AggregationResult> aggResult = new HashMap<>();
    @SuppressWarnings("MismatchedQueryAndUpdateOfCollection")
    Map<String, ?> result = new HashMap<>();
    QueryResultConsumer<Map<String, ?>> listener = (r) -> QueryResultConsumer.Progress.CONTINUE;

    ObjectMapper mapper = aggregationMapper();
    AggregationResultConsumer aggListener = aggResult::put;

    try (InputStream is = getTestResource("elasticsearch-resp-4.json")) {
      QueryResponseParser parser = new QueryResponseParser(mapper);
      //noinspection unchecked
      parser.parse(
          is,
          new QueryParams(),
          (Class<Map<String, ?>>) result.getClass(),
          List.of(listener),
          List.of(aggListener)
      );
      AggregationResult mediaAuthors = aggResult.get("mediaAuthors");
      assertEquals(Map.of("kind", "multi_terms", "fields",
          List.of("media", "authors", "missing")), mediaAuthors.getMeta());
      assertEquals(0L, mediaAuthors.getDocCountErrorUpperBound());
      assertEquals(0L, mediaAuthors.getSumOtherDocCount());
      assertEquals(63, mediaAuthors.getContainers().size());
      AggregationResult.CompoundContainer container = assertInstanceOf(
          AggregationResult.CompoundContainer.class, mediaAuthors.getContainers().getFirst()
      );
      assertEquals(16L, container.getDocCount());
      assertEquals(Set.of("neutralTags", "advertValue", "positiveTags", "negativeTags", "mediaReach"),
          container.getResults().keySet());

      AggregationResult advertValue = container.getResults().get("advertValue");
      assertEquals(16L, advertValue.getCount());
      assertEquals(150.0, advertValue.getMin());
      assertEquals(150.0, advertValue.getMax());
      assertEquals(150.0, advertValue.getAvg());
      assertEquals(2400.0, advertValue.getSum());

      AggregationResult mediaReach = container.getResults().get("mediaReach");
      assertEquals(16L, mediaReach.getCount());
      assertEquals(24906.0, mediaReach.getMin());
      assertEquals(24906.0, mediaReach.getMax());
      assertEquals(24906.0, mediaReach.getAvg());
      assertEquals(398496.0, mediaReach.getSum());

      AggregationResult neutralTags = container.getResults().get("neutralTags");
      assertEquals(0L, neutralTags.getDocCountErrorUpperBound());
      assertEquals(0L, neutralTags.getSumOtherDocCount());
      assertEquals(0, neutralTags.getContainers().size());

      container = assertInstanceOf(AggregationResult.CompoundContainer.class, mediaAuthors.getContainers().get(9));
      neutralTags = container.getResults().get("neutralTags");
      assertEquals(3, neutralTags.getContainers().size());
      AggregationResult.Container tag = assertInstanceOf(
          AggregationResult.Container.class, neutralTags.getContainers().getFirst()
      );
      assertEquals("org.dropchop.jop.beans.tags.CustomerTopic#28ff36d5-054e-41a1-a083-c361db5c271d#", tag.getKey());
      assertEquals(1L, tag.getDocCount());
    }
  }
}
