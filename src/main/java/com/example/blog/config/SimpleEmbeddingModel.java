//package com.example.blog.config;
//
//import org.springframework.ai.embedding.AbstractEmbeddingModel;
//import org.springframework.ai.embedding.Embedding;
//import org.springframework.ai.embedding.EmbeddingRequest;
//import org.springframework.ai.embedding.EmbeddingResponse;
//import org.springframework.ai.document.Document;
//import org.springframework.stereotype.Component;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//
//@Component
//public class SimpleEmbeddingModel extends AbstractEmbeddingModel {
//
//    private static final int VECTOR_SIZE = 256;
//
//    @Override
//    public EmbeddingResponse call(EmbeddingRequest request) {
//        List<String> texts = request.getInstructions();
//        List<Embedding> embeddings = new ArrayList<>();
//        int index = 0;
//        for (String text : texts) {
//            float[] vector = textToVector(text);
//            embeddings.add(new Embedding(vector, index++));
//        }
//        return new EmbeddingResponse(embeddings);
//    }
//
//    @Override
//    public float[] embed(Document document) {
//        return textToVector(document.getContent());
//    }
//
//    @Override
//    public int dimensions() {
//        return VECTOR_SIZE;
//    }
//
//    private float[] textToVector(String text) {
//        if (text == null || text.isBlank()) {
//            return new float[VECTOR_SIZE];
//        }
//        float[] vector = new float[VECTOR_SIZE];
//        String[] words = text.toLowerCase().split("\\W+");
//        Map<String, Integer> freq = new ConcurrentHashMap<>();
//        for (int i = 0; i < words.length; i++) {
//            if (!words[i].isEmpty()) {
//                freq.merge(words[i], 1, Integer::sum);
//            }
//        }
//        for (Map.Entry<String, Integer> entry : freq.entrySet()) {
//            int hash = Math.abs(entry.getKey().hashCode()) % VECTOR_SIZE;
//            double tf = 1.0 + Math.log(entry.getValue());
//            vector[hash] += (float) tf;
//        }
//        double norm = 0.0;
//        for (float v : vector) { norm += v * v; }
//        norm = Math.sqrt(norm);
//        if (norm > 0) { for (int i = 0; i < VECTOR_SIZE; i++) { vector[i] /= (float) norm; } }
//        return vector;
//    }
//}