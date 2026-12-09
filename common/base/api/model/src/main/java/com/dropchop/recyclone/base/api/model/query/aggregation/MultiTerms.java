package com.dropchop.recyclone.base.api.model.query.aggregation;

import com.dropchop.recyclone.base.api.model.query.Aggregation;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.List;

@SuppressWarnings("unused")
@Getter
@Setter
@JsonIgnoreProperties("field")
public class MultiTerms extends BucketAggregation {
  private List<String> fields;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private Integer size = null;

  @JsonInclude(JsonInclude.Include.NON_NULL)
  private Integer shardSize = null;

  public MultiTerms(
      String name,
      List<String> fields,
      Integer size,
      Integer shardSize,
      AggregationList aggs) {
    super(name, null, aggs);
    this.fields = fields;
    this.size = size;
    this.shardSize = shardSize;
  }

  public MultiTerms(
      String name,
      List<String> fields,
      Integer size,
      Integer shardSize,
      Aggregation... aggs) {
    this(name, fields, size, shardSize, new AggregationList(Arrays.asList(aggs)));
  }

  public MultiTerms(String name, List<String> fields, Aggregation... aggs) {
    this(name, fields, null, null, aggs);
  }

  public MultiTerms(String name, List<String> fields, AggregationList aggs) {
    this(name, fields, null, null, aggs);
  }

  public MultiTerms(String name, List<String> fields, Integer size, Aggregation... aggs) {
    this(name, fields, size, null, aggs);
  }

  public MultiTerms(String name, List<String> fields, Integer size, AggregationList aggs) {
    this(name, fields, size, null, aggs);
  }

  public MultiTerms(String name, List<String> fields) {
    super(name, null);
    this.fields = fields;
  }

  public MultiTerms() {
  }
}
