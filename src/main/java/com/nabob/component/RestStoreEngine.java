package com.nabob.component;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import com.amazonaws.services.s3.model.Bucket;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

// Adapted from sdk/java/src/main/java/com/nabob/component/RestStoreEngine.java.
public class RestStoreEngine implements StoreEngine {
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(30);
    private static final int LIST_LIMIT = 1000;
    private static final int BUFFER_SIZE = 8192;
    private static final Pattern BUCKET_PATTERN =
            Pattern.compile("^[a-z0-9][a-z0-9-]{0,62}$");

    private final String endpoint;
    private final String accessKey;
    private final String secretKey;
    private final String bucketName;
    private final String authorization;
    private final HttpTransport transport;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RestStoreEngine(
            String endpoint,
            String accessKey,
            String secretKey,
            String bucketName) {
        this(
                endpoint,
                accessKey,
                secretKey,
                bucketName,
                defaultTransport());
    }

    RestStoreEngine(
            String endpoint,
            String accessKey,
            String secretKey,
            String bucketName,
            HttpTransport transport) {
        this.endpoint = normalizeEndpoint(endpoint);
        this.accessKey = requireText(accessKey, "accessKey");
        this.secretKey = requireText(secretKey, "secretKey");

        if (this.accessKey.contains(":")) {
            throw new IllegalArgumentException(
                    "accessKey must not contain ':'");
        }
        if (!BUCKET_PATTERN.matcher(
                requireText(bucketName, "bucketName")).matches()) {
            throw new IllegalArgumentException(
                    "bucketName must use lowercase letters, digits, or hyphens");
        }
        this.bucketName = bucketName;
        this.transport = Objects.requireNonNull(transport, "transport");
        this.authorization = "Basic " + Base64.getEncoder().encodeToString(
                (this.accessKey + ":" + this.secretKey)
                        .getBytes(StandardCharsets.UTF_8));
    }

    private static HttpTransport defaultTransport() {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        return request -> client.send(
                request,
                HttpResponse.BodyHandlers.ofInputStream());
    }

    private static String normalizeEndpoint(String value) {
        String endpoint = requireText(value, "endpoint").trim();
        while (endpoint.endsWith("/")) {
            endpoint = endpoint.substring(0, endpoint.length() - 1);
        }

        URI uri;
        try {
            uri = URI.create(endpoint);
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException(
                    "endpoint must be a valid HTTP(S) URI",
                    error);
        }
        if (
                uri.getHost() == null ||
                        (!"http".equalsIgnoreCase(uri.getScheme()) &&
                                !"https".equalsIgnoreCase(uri.getScheme())) ||
                        uri.getUserInfo() != null ||
                        uri.getRawQuery() != null ||
                        uri.getRawFragment() != null
        ) {
            throw new IllegalArgumentException(
                    "endpoint must be a valid HTTP(S) URI without query or fragment");
        }
        return endpoint;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    @Override
    public boolean bucketExists(String bucketName) {
        return this.bucketName.equals(bucketName);
    }

    @Override
    public boolean removeBucket(String bucketName) {
        return false;
    }

    @Override
    public void createBucket(String bucketName) {
        if (!this.bucketName.equals(bucketName)) {
            throw new UnsupportedOperationException(
                    "Only the configured bucket is supported: " + this.bucketName);
        }
    }

    @Override
    public List<Bucket> getAllBucket() {
        List<Bucket> buckets = new ArrayList<>();
        buckets.add(new Bucket(bucketName));
        return buckets;
    }

    @Override
    public List<S3ObjectSummary> listObjects(String bucketName) {
        validateBucket(bucketName);
        List<S3ObjectSummary> objects = new ArrayList<>();
        Set<String> seenCursors = new HashSet<>();
        String cursor = null;

        while (true) {
            String query = "limit=" + LIST_LIMIT;
            if (cursor != null) {
                query += "&cursor=" + percentEncode(cursor);
            }

            HttpRequest request = requestBuilder(
                    "/api/v1/objects?" + query)
                    .GET()
                    .build();
            HttpResponse<InputStream> response =
                    send("list objects", request);

            if (!isSuccessful(response.statusCode())) {
                throw responseFailure("list objects", response);
            }

            JsonNode root;
            try (InputStream body = response.body()) {
                root = objectMapper.readTree(body);
            } catch (IOException | RuntimeException error) {
                throw new RuntimeException(
                        "list objects returned invalid JSON");
            }

            if (
                    root == null ||
                            !root.isObject() ||
                            !root.path("objects").isArray() ||
                            !root.has("nextCursor") ||
                            (!root.get("nextCursor").isNull() &&
                                    !root.get("nextCursor").isTextual())
            ) {
                throw new RuntimeException(
                        "list objects returned an invalid response shape");
            }

            for (JsonNode node : root.get("objects")) {
                objects.add(mapObjectSummary(node));
            }

            JsonNode nextNode = root.get("nextCursor");
            if (nextNode.isNull()) {
                return objects;
            }
            String nextCursor = nextNode.textValue();
            if (!seenCursors.add(nextCursor)) {
                throw new RuntimeException(
                        "list objects returned a repeated cursor");
            }
            cursor = nextCursor;
        }
    }

    private S3ObjectSummary mapObjectSummary(JsonNode node) {
        if (
                node == null ||
                        !node.isObject() ||
                        !node.path("key").isTextual() ||
                        !node.path("size").isIntegralNumber() ||
                        !node.path("lastModified").isTextual()
        ) {
            throw new RuntimeException(
                    "list objects returned invalid object metadata");
        }

        try {
            S3ObjectSummary summary = new S3ObjectSummary();
            summary.setBucketName(bucketName);
            summary.setKey(node.get("key").textValue());
            summary.setSize(node.get("size").longValue());
            summary.setLastModified(Date.from(
                    OffsetDateTime.parse(
                                    node.get("lastModified").textValue())
                            .toInstant()));
            summary.setETag(null);
            return summary;
        } catch (DateTimeParseException | ArithmeticException error) {
            throw new RuntimeException(
                    "list objects returned invalid object metadata");
        }
    }

    @Override
    public boolean doesObjectExist(String bucketName, String objectKey) {
        validateBucket(bucketName);
        HttpRequest request = requestBuilder(objectPath(objectKey))
                .method("HEAD", HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<InputStream> response =
                send("check object existence", request);
        int status = response.statusCode();
        if (status == 200) {
            closeQuietly(response.body());
            return true;
        }
        if (status == 404) {
            closeQuietly(response.body());
            return false;
        }
        throw responseFailure("check object existence", response);
    }

    @Override
    public boolean upload(
            String bucketName,
            String objectKey,
            String localFileName) {
        validateBucket(bucketName);
        validateKey(objectKey);
        requireText(localFileName, "localFileName");
        return uploadBody(
                objectKey,
                filePublisher(localFileName),
                null);
    }

    private static HttpRequest.BodyPublisher filePublisher(
            String localFileName) {
        try {
            return HttpRequest.BodyPublishers.ofFile(Path.of(localFileName));
        } catch (FileNotFoundException error) {
            throw new RuntimeException(
                    "upload source file is unavailable");
        }
    }

    @Override
    public boolean upload(
            String bucketName,
            String objectKey,
            MultipartFile file) {
        validateBucket(bucketName);
        validateKey(objectKey);
        Objects.requireNonNull(file, "file");
        HttpRequest.BodyPublisher publisher =
                HttpRequest.BodyPublishers.ofInputStream(() -> {
                    try {
                        return file.getInputStream();
                    } catch (IOException error) {
                        throw new UncheckedIOException(error);
                    }
                });
        return uploadBody(objectKey, publisher, file.getContentType());
    }

    private boolean uploadBody(
            String objectKey,
            HttpRequest.BodyPublisher publisher,
            String contentType) {
        HttpRequest.Builder builder = requestBuilder(objectPath(objectKey));
        if (contentType != null && !contentType.isBlank()) {
            builder.header("Content-Type", contentType);
        }
        HttpRequest request = builder.method("PUT", publisher).build();
        HttpResponse<InputStream> response = send("upload object", request);
        closeQuietly(response.body());
        return isSuccessful(response.statusCode());
    }

    @Override
    public boolean delete(String bucketName, String objectKey) {
        validateBucket(bucketName);
        HttpRequest request = requestBuilder(objectPath(objectKey))
                .DELETE()
                .build();
        HttpResponse<InputStream> response = send("delete object", request);
        closeQuietly(response.body());
        return isSuccessful(response.statusCode());
    }

    @Override
    public String getDownloadUrl(
            String bucketName,
            String remoteFileName,
            long timeout,
            TimeUnit unit) {
        validateBucket(bucketName);
        validateKey(remoteFileName);
        return endpoint +
                "/files/" +
                percentEncode(bucketName) +
                "/" +
                encodeObjectKey(remoteFileName);
    }

    @Override
    public void download2Response(
            String bucketName,
            String objectKey,
            HttpServletResponse response) {
        validateBucket(bucketName);
        Objects.requireNonNull(response, "response");
        HttpRequest request = requestBuilder(objectPath(objectKey))
                .GET()
                .build();
        HttpResponse<InputStream> objectResponse =
                send("download object", request);
        if (!isSuccessful(objectResponse.statusCode())) {
            throw responseFailure("download object", objectResponse);
        }

        Optional<String> contentType = objectResponse.headers()
                .firstValue("Content-Type");
        contentType.ifPresent(response::setContentType);
        objectResponse.headers()
                .firstValue("Content-Length")
                .flatMap(RestStoreEngine::parseLong)
                .ifPresent(response::setContentLengthLong);

        try (InputStream input = objectResponse.body()) {
            if (input == null) {
                throw new IOException("empty response body");
            }
            OutputStream output = response.getOutputStream();
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = input.read(buffer)) != -1) {
                if (read > 0) {
                    output.write(buffer, 0, read);
                }
            }
            output.flush();
        } catch (IOException error) {
            throw new RuntimeException(
                    "download object response failed");
        }
    }

    private HttpRequest.Builder requestBuilder(String path) {
        return HttpRequest.newBuilder(URI.create(endpoint + path))
                .timeout(REQUEST_TIMEOUT)
                .header("Authorization", authorization);
    }

    private HttpResponse<InputStream> send(
            String operation,
            HttpRequest request) {
        try {
            return transport.send(request);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    operation + " request was interrupted");
        } catch (IOException error) {
            throw new RuntimeException(operation + " request failed");
        }
    }

    private RuntimeException responseFailure(
            String operation,
            HttpResponse<InputStream> response) {
        String detail = errorDetail(response.body());
        String suffix = detail.isEmpty() ? "" : " (" + detail + ")";
        return new RuntimeException(
                operation +
                        " failed with HTTP " +
                        response.statusCode() +
                        suffix);
    }

    private String errorDetail(InputStream body) {
        if (body == null) {
            return "";
        }
        try (InputStream input = body) {
            byte[] bytes = input.readNBytes(8192);
            if (bytes.length == 0) {
                return "";
            }
            JsonNode root = objectMapper.readTree(bytes);
            JsonNode error = root.path("error");
            String code = error.path("code").isTextual()
                    ? error.get("code").textValue()
                    : "";
            String message = error.path("message").isTextual()
                    ? error.get("message").textValue()
                    : "";
            if (!code.isEmpty() && !message.isEmpty()) {
                return code + ": " + message;
            }
            return code.isEmpty() ? message : code;
        } catch (IOException | RuntimeException error) {
            return "";
        }
    }

    private void validateBucket(String requestedBucket) {
        if (!bucketName.equals(requestedBucket)) {
            throw new IllegalArgumentException(
                    "Unsupported bucket: " + requestedBucket);
        }
    }

    private static void validateKey(String objectKey) {
        requireText(objectKey, "objectKey");
    }

    private static String objectPath(String objectKey) {
        validateKey(objectKey);
        return "/api/v1/objects/" + encodeObjectKey(objectKey);
    }

    private static String encodeObjectKey(String objectKey) {
        String[] segments = objectKey.split("/", -1);
        StringBuilder encoded = new StringBuilder();
        for (int index = 0; index < segments.length; index++) {
            if (index > 0) {
                encoded.append('/');
            }
            encoded.append(percentEncode(segments[index]));
        }
        return encoded.toString();
    }

    private static String percentEncode(String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        StringBuilder encoded = new StringBuilder(bytes.length);
        for (byte item : bytes) {
            int current = item & 0xff;
            if (
                    (current >= 'a' && current <= 'z') ||
                            (current >= 'A' && current <= 'Z') ||
                            (current >= '0' && current <= '9') ||
                            current == '-' ||
                            current == '.' ||
                            current == '_' ||
                            current == '~'
            ) {
                encoded.append((char) current);
            } else {
                encoded.append('%');
                encoded.append(Character.toUpperCase(
                        Character.forDigit((current >>> 4) & 0xf, 16)));
                encoded.append(Character.toUpperCase(
                        Character.forDigit(current & 0xf, 16)));
            }
        }
        return encoded.toString();
    }

    private static boolean isSuccessful(int status) {
        return status >= 200 && status < 300;
    }

    private static Optional<Long> parseLong(String value) {
        try {
            return Optional.of(Long.parseLong(value));
        } catch (NumberFormatException error) {
            return Optional.empty();
        }
    }

    private static void closeQuietly(InputStream input) {
        if (input == null) {
            return;
        }
        try {
            input.close();
        } catch (IOException ignored) {
            // The HTTP result is already known; closing must not change it.
        }
    }
}
