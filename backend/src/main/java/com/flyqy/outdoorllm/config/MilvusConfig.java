package com.flyqy.outdoorllm.config;

import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Milvus 连接配置（仅在 milvus profile 下使用）。
 * 提供 {@link MilvusServiceClient} Bean，并作为 milvus.* 配置属性承载类。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "milvus")
public class MilvusConfig {
    private String host = "localhost";
    private int port = 19530;
    private String username = "";
    private String password = "";
    private String database = "default";
    private String collectionPrefix = "outdoor_llm";

    @Bean(destroyMethod = "close")
    public MilvusServiceClient milvusClient() {
        ConnectParam.Builder builder = ConnectParam.newBuilder()
                .withHost(host)
                .withPort(port);
        if (username != null && !username.isBlank()) {
            builder.withAuthorization(username, password);
        }
        if (database != null && !database.isBlank()) {
            builder.withDatabaseName(database);
        }
        return new MilvusServiceClient(builder.build());
    }
}
