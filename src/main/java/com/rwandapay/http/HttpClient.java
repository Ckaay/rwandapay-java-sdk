package com.rwandapay.http;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.rwandapay.config.RwandaPayConfig;
import com.rwandapay.exception.RwandaPayException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okio.Buffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
public class HttpClient {
    private final OkHttpClient client;
    private final Gson gson;
    private final RwandaPayConfig config;
    
    public HttpClient(RwandaPayConfig config) {
        this.config = config;
        this.gson = new GsonBuilder().create();
        
        this.client = new OkHttpClient.Builder()
            .connectTimeout(config.getTimeout(), TimeUnit.MILLISECONDS)
            .readTimeout(config.getTimeout(), TimeUnit.MILLISECONDS)
            .writeTimeout(config.getTimeout(), TimeUnit.MILLISECONDS)
            .addInterceptor(new AuthenticationInterceptor(config.getApiKey()))
            .addInterceptor(new LoggingInterceptor())
            .build();
    }
    
    private String generateIdempotencyKey() {
        return System.currentTimeMillis() + "_" + UUID.randomUUID().toString();
    }
    
    public <T> T get(String endpoint, Class<T> responseClass) throws RwandaPayException {
        return request("GET", endpoint, null, null, responseClass);
    }
    
    public <T> T get(String endpoint, Map<String, String> params, Class<T> responseClass) throws RwandaPayException {
        return request("GET", endpoint, params, null, responseClass);
    }
    
    public <T> T post(String endpoint, Object requestBody, Class<T> responseClass) throws RwandaPayException {
        Map<String, String> headers = Map.of("Idempotency-Key", generateIdempotencyKey());
        return request("POST", endpoint, null, requestBody, responseClass, headers);
    }
    
    public <T> T post(String endpoint, Object requestBody, Class<T> responseClass, Map<String, String> additionalHeaders) throws RwandaPayException {
        Map<String, String> headers = Map.of("Idempotency-Key", generateIdempotencyKey());
        headers.putAll(additionalHeaders);
        return request("POST", endpoint, null, requestBody, responseClass, headers);
    }
    
    public <T> T put(String endpoint, Object requestBody, Class<T> responseClass) throws RwandaPayException {
        return request("PUT", endpoint, null, requestBody, responseClass);
    }
    
    public <T> T delete(String endpoint, Class<T> responseClass) throws RwandaPayException {
        return request("DELETE", endpoint, null, null, responseClass);
    }
    
    private <T> T request(String method, String endpoint, Map<String, String> params, 
                          Object requestBody, Class<T> responseClass) throws RwandaPayException {
        return request(method, endpoint, params, requestBody, responseClass, null);
    }
    
    private <T> T request(String method, String endpoint, Map<String, String> params,
                          Object requestBody, Class<T> responseClass, 
                          Map<String, String> additionalHeaders) throws RwandaPayException {
        
        String url = config.getBaseUrl() + endpoint;
        if (params != null && !params.isEmpty()) {
            HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
            }
            url = urlBuilder.build().toString();
        }
        
        Request.Builder requestBuilder = new Request.Builder().url(url);
        
        if (additionalHeaders != null) {
            for (Map.Entry<String, String> entry : additionalHeaders.entrySet()) {
                requestBuilder.addHeader(entry.getKey(), entry.getValue());
            }
        }
        
        switch (method.toUpperCase()) {
            case "GET":
                requestBuilder.get();
                break;
            case "POST":
                String jsonBody = gson.toJson(requestBody);
                RequestBody body = RequestBody.create(jsonBody, MediaType.parse("application/json"));
                requestBuilder.post(body);
                break;
            case "PUT":
                String putJson = gson.toJson(requestBody);
                RequestBody putBody = RequestBody.create(putJson, MediaType.parse("application/json"));
                requestBuilder.put(putBody);
                break;
            case "DELETE":
                requestBuilder.delete();
                break;
        }
        
        Request request = requestBuilder.build();
        
        for (int attempt = 0; attempt < config.getMaxRetries(); attempt++) {
            try (Response response = client.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";
                
                if (response.isSuccessful()) {
                    return gson.fromJson(responseBody, responseClass);
                } else {
                    handleErrorResponse(response.code(), responseBody);
                }
            } catch (IOException e) {
                if (attempt == config.getMaxRetries() - 1) {
                    throw new RwandaPayException("Request failed: " + e.getMessage(), 0);
                }
                try {
                    Thread.sleep(1000L * (1 << attempt));
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RwandaPayException("Retry interrupted", 0);
                }
            }
        }
        
        throw new RwandaPayException("Max retries exceeded", 0);
    }
    
    private void handleErrorResponse(int statusCode, String responseBody) throws RwandaPayException {
        switch (statusCode) {
            case 401:
                throw new RwandaPayException.AuthenticationException("Invalid API key");
            case 422:
                throw new RwandaPayException.ValidationException("Validation failed: " + responseBody);
            case 404:
                throw new RwandaPayException.NotFoundException("Resource not found");
            case 429:
                throw new RwandaPayException.RateLimitException("Rate limit exceeded");
            default:
                throw new RwandaPayException("Request failed with status " + statusCode + ": " + responseBody, statusCode);
        }
    }
    
    private static class AuthenticationInterceptor implements Interceptor {
        private final String apiKey;
        
        public AuthenticationInterceptor(String apiKey) {
            this.apiKey = apiKey;
        }
        
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request()
                .newBuilder()
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .addHeader("User-Agent", "RwandaPay-Java-SDK/1.0.0")
                .build();
            return chain.proceed(request);
        }
    }
    
    private static class LoggingInterceptor implements Interceptor {
        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            log.debug("Request: {} {}", request.method(), request.url());
            
            if (request.body() != null) {
                Buffer buffer = new Buffer();
                request.body().writeTo(buffer);
                log.debug("Request Body: {}", buffer.readUtf8());
            }
            
            Response response = chain.proceed(request);
            log.debug("Response: {} {}", response.code(), response.message());
            
            return response;
        }
    }
}