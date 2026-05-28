package cn.cloudtuku.config;

import io.minio.MinioClient;
import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class HttpClientConfig {

    @Value("${storage.minio.endpoint}")
    private String minioEndpoint;

    @Value("${storage.minio.access-key}")
    private String minioAccessKey;

    @Value("${storage.minio.secret-key}")
    private String minioSecretKey;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(minioEndpoint)
                .credentials(minioAccessKey, minioSecretKey)
                .build();
    }

    @Bean
    public OkHttpClient okHttpClient() {
        return new OkHttpClient.Builder()
                .connectionPool(new ConnectionPool(50, 5, TimeUnit.MINUTES))
                .connectTimeout(Duration.ofSeconds(10))
                .readTimeout(Duration.ofSeconds(30))
                .writeTimeout(Duration.ofSeconds(10))
                .callTimeout(Duration.ofSeconds(45))
                .retryOnConnectionFailure(true)
                .addInterceptor(chain -> {
                    var request = chain.request();
                    long start = System.currentTimeMillis();
                    var response = chain.proceed(request);
                    long duration = System.currentTimeMillis() - start;
                    System.out.printf("[HTTP] %s %s -> %d (%dms)%n",
                            request.method(), request.url(), response.code(), duration);
                    return response;
                })
                .build();
    }
}
