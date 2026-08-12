package com.flyqy.outdoorllm.service.vector;

import io.milvus.client.MilvusServiceClient;
import io.milvus.grpc.DataType;
import io.milvus.grpc.SearchResults;
import io.milvus.param.ConnectParam;
import io.milvus.param.R;
import io.milvus.param.collection.FieldType;
import io.milvus.param.collection.CreateCollectionParam;
import io.milvus.param.collection.HasCollectionParam;
import io.milvus.param.collection.LoadCollectionParam;
import io.milvus.param.dml.DeleteParam;
import io.milvus.param.dml.InsertParam;
import io.milvus.param.dml.SearchParam;
import io.milvus.param.index.CreateIndexParam;
import io.milvus.param.IndexType;
import io.milvus.param.MetricType;
import io.milvus.response.SearchResultsWrapper;
import com.flyqy.outdoorllm.config.MilvusConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 生产级向量存储：基于官方 milvus-sdk-java 直连 Milvus 服务。
 * 仅在 milvus profile 下激活（与 {@link MySqlVectorStore} 互斥）。
 * 集合字段：chunk_id(Int64 主键,=DocChunk.id) / vector(FloatVector) / category(VarChar)。
 */
@Slf4j
@Service
@Profile("milvus")
@RequiredArgsConstructor
public class MilvusVectorStore implements VectorStore {

    private final MilvusServiceClient milvusClient;
    private final MilvusConfig config;

    @Value("${app.embedding-dimension:768}")
    private int dimension;

    private volatile boolean initialized = false;

    @PostConstruct
    public void init() {
        try {
            String name = config.getCollectionPrefix();
            R<Boolean> has = milvusClient.hasCollection(
                    HasCollectionParam.newBuilder().withCollectionName(name).build());
            if (has.getStatus() != R.Status.Success.getCode() || Boolean.FALSE.equals(has.getData())) {
                createCollection(name);
            }
            milvusClient.loadCollection(LoadCollectionParam.newBuilder().withCollectionName(name).build());
            initialized = true;
            log.info("Milvus 向量库初始化成功，集合={}, 维度={}", name, dimension);
        } catch (Exception e) {
            initialized = false;
            log.error("Milvus 向量库初始化失败，将降级为关键词检索: {}", e.getMessage());
        }
    }

    private void createCollection(String name) {
        FieldType idField = FieldType.newBuilder()
                .withName("chunk_id").withDataType(DataType.Int64)
                .withPrimaryKey(true).withAutoID(false).build();
        FieldType vecField = FieldType.newBuilder()
                .withName("vector").withDataType(DataType.FloatVector).withDimension(dimension).build();
        FieldType catField = FieldType.newBuilder()
                .withName("category").withDataType(DataType.VarChar).withMaxLength(256).build();

        milvusClient.createCollection(CreateCollectionParam.newBuilder()
                .withCollectionName(name)
                .withDescription("OutdoorTextile-LLM 知识库向量集合")
                .addFieldType(idField).addFieldType(vecField).addFieldType(catField)
                .build());

        milvusClient.createIndex(CreateIndexParam.newBuilder()
                .withCollectionName(name)
                .withFieldName("vector")
                .withIndexType(IndexType.IVF_FLAT)
                .withMetricType(MetricType.COSINE)
                .withExtraParam("{\"nlist\":1024}")
                .withSyncMode(Boolean.TRUE)
                .build());
    }

    @Override
    public String upsert(Long chunkId, float[] vector, String category) {
        if (!initialized) return null;
        try {
            String name = config.getCollectionPrefix();
            List<Long> ids = Collections.singletonList(chunkId);
            List<List<Float>> vectors = Collections.singletonList(VectorUtils.toFloatList(vector));
            List<String> cats = Collections.singletonList(category == null ? "" : category);

            InsertParam insertParam = InsertParam.newBuilder()
                    .withCollectionName(name)
                    .withFields(Arrays.asList(
                            new InsertParam.Field("chunk_id", ids),
                            new InsertParam.Field("vector", vectors),
                            new InsertParam.Field("category", cats)))
                    .build();
            R<?> resp = milvusClient.insert(insertParam);
            if (resp.getStatus() != R.Status.Success.getCode()) {
                log.warn("Milvus 写入失败: {}", resp.getMessage());
            }
        } catch (Exception e) {
            log.warn("Milvus 写入异常: {}", e.getMessage());
        }
        return chunkId.toString();
    }

    @Override
    public void delete(Long chunkId) {
        if (!initialized) return;
        try {
            String name = config.getCollectionPrefix();
            DeleteParam deleteParam = DeleteParam.newBuilder()
                    .withCollectionName(name)
                    .withExpr("chunk_id == " + chunkId)
                    .build();
            milvusClient.delete(deleteParam);
        } catch (Exception e) {
            log.warn("Milvus 删除异常: {}", e.getMessage());
        }
    }

    @Override
    public List<SearchHit> search(float[] queryVector, int topK, String category) {
        if (!initialized) return Collections.emptyList();
        try {
            String name = config.getCollectionPrefix();
            SearchParam.Builder builder = SearchParam.newBuilder()
                    .withCollectionName(name)
                    .withVectorFieldName("vector")
                    .withVectors(Collections.singletonList(VectorUtils.toFloatList(queryVector)))
                    .withTopK(topK)
                    .withMetricType(MetricType.COSINE)
                    .withParams("{\"nprobe\":10}")
                    .withOutFields(Collections.singletonList("chunk_id"));
            if (category != null && !category.isBlank()) {
                builder.withExpr("category == \"" + category + "\"");
            }
            R<SearchResults> resp = milvusClient.search(builder.build());
            if (resp.getStatus() != R.Status.Success.getCode()) {
                log.warn("Milvus 检索失败: {}", resp.getMessage());
                return Collections.emptyList();
            }
            SearchResultsWrapper wrapper = new SearchResultsWrapper(resp.getData().getResults());
            List<SearchResultsWrapper.IDScore> idScores = wrapper.getIDScore(0);
            return idScores.stream()
                    .map(s -> new SearchHit(s.getLongID(), s.getScore()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("Milvus 检索异常: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public boolean available() {
        return initialized;
    }
}
