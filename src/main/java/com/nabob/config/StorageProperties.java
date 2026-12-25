package com.nabob.config;

import java.net.URI;
import java.util.regex.Pattern;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "storage")
public class StorageProperties {
    private static final Pattern BUCKET_PATTERN =
            Pattern.compile("^[a-z0-9][a-z0-9-]{0,62}$");

    private String type = "minio";
    private Rest rest = new Rest();

    @PostConstruct
    void validate() {
        if (!"minio".equals(type) && !"rest".equals(type)) {
            throw new IllegalArgumentException(
                    "storage.type must be one of: minio, rest");
        }
        if ("rest".equals(type)) {
            validateRest();
        }
    }

    private void validateRest() {
        requireText(rest.getEndpoint(), "storage.rest.endpoint");
        requireText(rest.getAccessKey(), "storage.rest.access-key");
        requireText(rest.getSecretKey(), "storage.rest.secret-key");
        requireText(rest.getBucketName(), "storage.rest.bucket-name");

        if (rest.getAccessKey().contains(":")) {
            throw new IllegalArgumentException(
                    "storage.rest.access-key must not contain ':'");
        }
        if (!BUCKET_PATTERN.matcher(rest.getBucketName()).matches()) {
            throw new IllegalArgumentException(
                    "storage.rest.bucket-name must use lowercase letters, digits, or hyphens");
        }
        validateEndpoint(rest.getEndpoint());
    }

    private static void validateEndpoint(String value) {
        URI endpoint;
        try {
            endpoint = URI.create(value.trim());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "storage.rest.endpoint must be a valid HTTP(S) URI");
        }
        if (
                endpoint.getHost() == null ||
                        (!"http".equalsIgnoreCase(endpoint.getScheme()) &&
                                !"https".equalsIgnoreCase(endpoint.getScheme())) ||
                        endpoint.getUserInfo() != null ||
                        endpoint.getRawQuery() != null ||
                        endpoint.getRawFragment() != null
        ) {
            throw new IllegalArgumentException(
                    "storage.rest.endpoint must be a valid HTTP(S) URI without query or fragment");
        }
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }

    @Data
    public static class Rest {
        private String endpoint;
        private String accessKey;
        private String secretKey;
        private String bucketName;
    }
}
