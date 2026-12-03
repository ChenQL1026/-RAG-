package com.ragflow4j.server.config;

import com.ragflow4j.core.vectorstore.SearchResult;
import com.ragflow4j.core.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * RAGFlow4J 向量存储配置。
 * <p>
 * 开发阶段先用内存版 VectorStore，让服务能正常启动、跑通接口；
 * 后续接入真实 Milvus 时，把这里替换成 MilvusVectorStore 即可。
 */
@Configuration
public class VectorStoreConfig {

    @Bean
    public VectorStore vectorStore() {
        return new InMemoryVectorStore();
    }

    /**
     * 内存版向量存储（仅供本地开发调试，不真正持久化向量）。
     */
    static class InMemoryVectorStore implements VectorStore {

        @Override
        public CompletableFuture<Boolean> addVectors(List<float[]> vectors, List<String> metadata) {
            return CompletableFuture.completedFuture(true);
        }

        @Override
        public CompletableFuture<Boolean> addVectorsBatch(List<float[]> vectors, List<String> metadata, int batchSize) {
            return CompletableFuture.completedFuture(true);
        }

        @Override
        public CompletableFuture<List<SearchResult>> search(float[] queryVector, int topK) {
            return CompletableFuture.completedFuture(Collections.<SearchResult>emptyList());
        }

        @Override
        public CompletableFuture<Boolean> deleteVectors(List<String> ids) {
            return CompletableFuture.completedFuture(true);
        }

        @Override
        public CompletableFuture<Boolean> updateVector(String id, float[] vector, String metadata) {
            return CompletableFuture.completedFuture(true);
        }
    }
}
