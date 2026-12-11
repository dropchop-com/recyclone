package com.dropchop.recyclone.base.jackson;

import com.dropchop.recyclone.base.api.model.query.Aggregation.Wrapper;
import com.dropchop.recyclone.base.api.model.query.aggregation.AggregationList;
import com.dropchop.recyclone.base.api.model.query.aggregation.MultiTerms;
import com.dropchop.recyclone.base.api.model.query.aggregation.Sort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.skyscreamer.jsonassert.JSONAssert;

import java.util.List;

import static com.dropchop.recyclone.base.api.model.query.Aggregation.Wrapper.*;
import static com.dropchop.recyclone.base.api.model.query.Aggregation.topHits;
import static com.dropchop.recyclone.base.api.model.query.ConditionOperator.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class AggregationDeserializerTest {

  @Test
  public void testAggregationCompositionTest() throws Exception {
    AggregationList a = Wrapper.aggs(
        max(
            "watch_max",
            "watch"
        ),
        cardinality(
            "nested_nested_worker_cardinality",
            "worker"
        ),
        dateHistogram(
            "nested_nested_worker_dateHistogram",
            "worker",
            "month",
            "+01:00"
        ),
        terms(
            "nested_worker_terms",
            "worker",
            10
        )
    );

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String jsonOutput1 = mapper.writeValueAsString(a);
    String expected = """
         [
          {
            "$max": {
              "name": "watch_max",
              "field": "watch"
            }
          },
          {
            "$cardinality": {
              "name": "nested_nested_worker_cardinality",
              "field": "worker"
            }
          },
          {
            "$dateHistogram": {
              "aggs": [],
              "name": "nested_nested_worker_dateHistogram",
              "field": "worker",
              "calendarInterval": "month",
              "timeZone": "+01:00"
            }
          },
          {
            "$terms": {
              "aggs": [],
              "name": "nested_worker_terms",
              "field": "worker",
              "size": 10
            }
          }
        ]""";
    JSONAssert.assertEquals(expected, jsonOutput1, true);
  }

  @Test
  @SuppressWarnings("unused")
  public void testAggregationDeserialization() throws Exception {
    AggregationList a = aggs(
        max(
            "price_max",
            "price"
        )
    );

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String jsonOutput1 = mapper.writeValueAsString(a);
    AggregationList a1 = mapper.readValue(jsonOutput1, AggregationList.class);
    a1 = Wrapper.wrap(a1);

    String jsonOutput2 = mapper.writeValueAsString(a1);
    JSONAssert.assertEquals(jsonOutput1, jsonOutput2, true);
  }

  @Test
  @SuppressWarnings("unused")
  public void testNestedAggregationDeserialization() throws Exception {
    AggregationList a = aggs(
        max(
            "price_max",
            "price"
        ),
        min(
            "price_min",
            "price"
        ),
        terms(
            "nested_worker_terms",
            "worker",
            10
        )
    );

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String jsonOutput1 = mapper.writeValueAsString(a);
    AggregationList a1 = mapper.readValue(jsonOutput1, AggregationList.class);
    a1 = Wrapper.wrap(a1);

    String jsonOutput2 = mapper.writeValueAsString(a1);
    JSONAssert.assertEquals(jsonOutput1, jsonOutput2, true);
  }

  @Test
  @SuppressWarnings("unused")
  public void completeAggregationDeserialization() throws Exception {
    AggregationList a = aggs(
        max(
            "price_max",
            "price"
        ),
        min(
            "price_min",
            "price"
        ),
        dateHistogram(
            "price_histogram",
            "price",
            "seconds",
            sum(
                "price_sum",
                "price"
            )
        )
    );

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String jsonOutput1 = mapper.writeValueAsString(a);
    AggregationList a1 = mapper.readValue(jsonOutput1, AggregationList.class);
    a1 = Wrapper.wrap(a1);

    String jsonOutput2 = mapper.writeValueAsString(a1);
    JSONAssert.assertEquals(jsonOutput1, jsonOutput2, true);
  }

  @Test
  public void filterTermsAggregationTest() throws Exception {
    AggregationList a = aggs(
        dateHistogram(
            "price_histogram",
            "price",
            "seconds",
            terms(
                "price_sum",
                "price",
                filter(
                    includes(List.of("include_ports")),
                    excludes(List.of("*poms*"))
                )
            )
        )
    );

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String jsonOutput1 = mapper.writeValueAsString(a);
    AggregationList a1 = mapper.readValue(jsonOutput1, AggregationList.class);
    a1 = Wrapper.wrap(a1);

    String jsonOutput2 = mapper.writeValueAsString(a1);
    JSONAssert.assertEquals(jsonOutput1, jsonOutput2, true);
  }

  @Test
  public void filterExcludeTermsAggregationTest() throws Exception {
    AggregationList a = aggs(
        dateHistogram(
            "price_histogram",
            "price",
            "seconds",
            terms(
                "price_sum",
                "price",
                filter(
                    excludes(List.of("*poms*"))
                )
            )
        )
    );

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String jsonOutput1 = mapper.writeValueAsString(a);
    AggregationList a1 = mapper.readValue(jsonOutput1, AggregationList.class);
    a1 = Wrapper.wrap(a1);

    String jsonOutput2 = mapper.writeValueAsString(a1);
    JSONAssert.assertEquals(jsonOutput1, jsonOutput2, true);
  }

  @Test
  public void filterIncludeTermsAggregationTest() throws Exception {
    AggregationList a = aggs(
        dateHistogram(
            "price_histogram",
            "price",
            "seconds",
            terms(
                "price_sum",
                "price",
                filter(
                    includes(List.of("include_ports"))
                )
            )
        )
    );

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String jsonOutput1 = mapper.writeValueAsString(a);
    AggregationList a1 = mapper.readValue(jsonOutput1, AggregationList.class);
    a1 = Wrapper.wrap(a1);

    String jsonOutput2 = mapper.writeValueAsString(a1);
    JSONAssert.assertEquals(jsonOutput1, jsonOutput2, true);
  }

  @Test
  public void noFilterTermsAggregationTest() throws Exception {
    AggregationList a = aggs(
        dateHistogram(
            "price_histogram",
            "price",
            "seconds",
            terms(
                "price_sum",
                "price",
                4500,
                terms(
                    "terms with",
                    "price",
                    filter(
                        includes(List.of("include_ports"))
                    )
                )
            )
        )
    );

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String jsonOutput1 = mapper.writeValueAsString(a);
    AggregationList a1 = mapper.readValue(jsonOutput1, AggregationList.class);
    a1 = Wrapper.wrap(a1);

    String jsonOutput2 = mapper.writeValueAsString(a1);
    JSONAssert.assertEquals(jsonOutput1, jsonOutput2, true);
  }

  @Test
  public void topHitsAggregationTest() throws Exception {
    AggregationList a = aggs(
        terms(
            "price_sum",
            "price",
            4500,
            terms(
                "terms with",
                "price",
                filter(
                    includes(List.of("include_ports"))
                )
            ),
            topHits(
                "TermsAggregation",
                50,
                List.of(new Sort("clickCounter", "desc", "long")))
        )
    );

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String jsonOutput1 = mapper.writeValueAsString(a);
    AggregationList a1 = mapper.readValue(jsonOutput1, AggregationList.class);
    a1 = Wrapper.wrap(a1);

    String jsonOutput2 = mapper.writeValueAsString(a1);
    JSONAssert.assertEquals(jsonOutput1, jsonOutput2, true);
  }

  @Test
  public void multiTermsAggregationTest() throws Exception {
    List<String> fields = List.of("media.descriptor", "authors.descriptor");
    MultiTerms aggregation = multiTerms(
        "media_authors", fields, 30, 3000, sum("total_value", "advertValue")
    );
    aggregation.setField("ignored_single_field");
    AggregationList a = aggs(aggregation);

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String expected = """
        [
          {
            "$multiTerms": {
              "name": "media_authors",
              "fields": ["media.descriptor", "authors.descriptor"],
              "size": 30,
              "shardSize": 3000,
              "aggs": [
                {"$sum": {"name": "total_value", "field": "advertValue"}}
              ]
            }
          }
        ]
        """;
    String jsonOutput1 = mapper.writeValueAsString(a);
    JSONAssert.assertEquals(expected, jsonOutput1, true);

    AggregationList a1 = mapper.readValue(jsonOutput1, AggregationList.class);
    MultiTerms restored = (MultiTerms) a1.getFirst();
    assertEquals("media_authors", restored.getName());
    assertEquals(fields, restored.getFields());
    assertEquals(30, restored.getSize());
    assertEquals(3000, restored.getShardSize());
    assertNull(restored.getField());
    assertEquals("total_value", restored.getAggs().getFirst().getName());

    String jsonOutput2 = mapper.writeValueAsString(Wrapper.wrap(a1));
    JSONAssert.assertEquals(expected, jsonOutput2, true);
  }

  @Test
  public void multiTermsWithoutOptionalParametersTest() throws Exception {
    List<String> fields = List.of("media.descriptor", "authors.descriptor");
    AggregationList a = aggs(
        multiTerms("without_sizes", fields),
        multiTerms("size_only", fields, 30),
        multiTerms("shard_size_only", fields, null, 3000)
    );

    ObjectMapperFactory mapperFactory = new ObjectMapperFactory();
    ObjectMapper mapper = mapperFactory.createObjectMapper();

    String expected = """
        [
          {
            "$multiTerms": {
              "name": "without_sizes",
              "fields": ["media.descriptor", "authors.descriptor"],
              "aggs": []
            }
          },
          {
            "$multiTerms": {
              "name": "size_only",
              "fields": ["media.descriptor", "authors.descriptor"],
              "size": 30,
              "aggs": []
            }
          },
          {
            "$multiTerms": {
              "name": "shard_size_only",
              "fields": ["media.descriptor", "authors.descriptor"],
              "shardSize": 3000,
              "aggs": []
            }
          }
        ]
        """;
    String jsonOutput1 = mapper.writeValueAsString(a);
    JSONAssert.assertEquals(expected, jsonOutput1, true);

    AggregationList a1 = mapper.readValue(jsonOutput1, AggregationList.class);
    MultiTerms withoutSizes = (MultiTerms) a1.getFirst();
    assertEquals(fields, withoutSizes.getFields());
    assertNull(withoutSizes.getSize());
    assertNull(withoutSizes.getShardSize());
    assertNull(((MultiTerms) a1.get(1)).getShardSize());
    assertNull(((MultiTerms) a1.get(2)).getSize());

    String jsonOutput2 = mapper.writeValueAsString(Wrapper.wrap(a1));
    JSONAssert.assertEquals(expected, jsonOutput2, true);
  }
}
