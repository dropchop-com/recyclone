package com.dropchop.recyclone.base.es.model.query.agg;

import com.dropchop.recyclone.base.es.model.query.IQueryList;
import com.dropchop.recyclone.base.es.model.query.IQueryNode;
import com.dropchop.recyclone.base.es.model.query.IQueryObject;
import com.dropchop.recyclone.base.es.model.query.QueryList;
import com.dropchop.recyclone.base.es.model.query.QueryObject;
import lombok.Getter;

import java.util.List;

@Getter
@SuppressWarnings("unused")
public class MultiTerms extends AggregationBucket {
  private List<String> fields;
  private Integer size;
  private Integer shardSize;

  public MultiTerms(IQueryNode parent, List<String> fields, Integer size, Integer shardSize) {
    super(parent, "multi_terms");
    setFields(fields);
    setSize(size);
    setShardSize(shardSize);
  }

  public void setFields(List<String> fields) {
    this.fields = fields;
    if (fields == null) {
      body.remove("terms");
    } else {
      IQueryList terms = new QueryList(body);
      for (String field : fields) {
        IQueryObject term = new QueryObject(terms);
        term.put("field", field);
        terms.add(term);
      }
      body.put("terms", terms);
    }
  }

  public void setSize(Integer size) {
    this.size = size;
    if (size == null) {
      body.remove("size");
    } else {
      body.put("size", size);
    }
  }

  public void setShardSize(Integer shardSize) {
    this.shardSize = shardSize;
    if (shardSize == null) {
      body.remove("shard_size");
    } else {
      body.put("shard_size", shardSize);
    }
  }
}
