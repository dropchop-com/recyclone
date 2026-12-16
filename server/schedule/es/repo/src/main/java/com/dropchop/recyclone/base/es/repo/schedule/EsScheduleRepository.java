package com.dropchop.recyclone.base.es.repo.schedule;

import co.elastic.clients.transport.rest5_client.low_level.Request;
import co.elastic.clients.transport.rest5_client.low_level.Rest5Client;
import com.dropchop.recyclone.base.api.common.RecycloneType;
import com.dropchop.recyclone.base.es.model.query.IQueryObject;
import com.dropchop.recyclone.base.es.model.schedule.EsScheduleItem;
import com.dropchop.recyclone.base.es.repo.BulkRequestBuilder;
import com.dropchop.recyclone.base.es.repo.ElasticRepository;
import com.dropchop.recyclone.base.es.repo.config.ClassStaticIndexConfig;
import com.dropchop.recyclone.base.es.repo.config.ElasticIndexConfig;
import com.dropchop.recyclone.base.es.repo.query.DefaultElasticQueryBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Inject;
import lombok.Getter;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static com.dropchop.recyclone.base.api.model.marker.Constants.Implementation.RECYCLONE_DEFAULT;

/**
 * @author Armando Ota <armando.ota@dropchop.com> on 15. 12. 2026
 * @author Nikola Ivačič <nikola.ivacic@dropchop.com> on 15. 12. 2026
 */
@Getter
public abstract class EsScheduleRepository<E extends EsScheduleItem> extends ElasticRepository<E, UUID> {

  @Inject
  @RecycloneType(RECYCLONE_DEFAULT)
  @SuppressWarnings("CdiInjectionPointsInspection")
  ObjectMapper objectMapper;

  @Inject
  @SuppressWarnings("CdiInjectionPointsInspection")
  Rest5Client elasticsearchClient;

  @Inject
  DefaultElasticQueryBuilder elasticQueryBuilder;

  public List<E> create(Collection<E> entries) {
    return bulkSave(entries, BulkRequestBuilder.MethodType.CREATE);
  }

  @Override
  public <S extends E, X extends UUID> List<S> findById(Collection<X> ids) {
    return ids.isEmpty() ? List.of() : super.findById(ids);
  }

  @Override
  protected Request buildRequestForSearch(IQueryObject query, String endpoint) {
    Request request = super.buildRequestForSearch(query, endpoint);
    if (ENDPOINT_SEARCH.equals(endpoint)) {
      request.addParameter("ignore_unavailable", "true");
    }
    return request;
  }

  @Override
  public ElasticIndexConfig getElasticIndexConfig() {
    return ClassStaticIndexConfig.builder().rootClass(getRootClass()).build();
  }
}
