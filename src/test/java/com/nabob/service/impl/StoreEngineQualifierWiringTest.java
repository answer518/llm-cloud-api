package com.nabob.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import java.util.List;
import java.util.concurrent.TimeUnit;

import com.amazonaws.services.s3.model.Bucket;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.nabob.component.StoreEngine;
import com.nabob.config.StorageProperties;
import com.nabob.controller.req.FileUploadReq;
import com.nabob.enums.BizCodeEnum;
import com.nabob.exception.BizException;
import com.nabob.mapper.AccountFileMapper;
import com.nabob.mapper.AccountMapper;
import com.nabob.mapper.FileMapper;
import com.nabob.mapper.StorageMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

class StoreEngineQualifierWiringTest {
    private static final String BUCKET = "llmcloud";

    private final CapturingStoreEngine restEngine =
            new CapturingStoreEngine("rest");
    private final CapturingStoreEngine minioEngine =
            new CapturingStoreEngine("minio");
    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void createContext() {
        StorageProperties properties = new StorageProperties();
        properties.setType("rest");
        StorageProperties.Rest rest = new StorageProperties.Rest();
        rest.setEndpoint("http://127.0.0.1:9000");
        rest.setAccessKey("access");
        rest.setSecretKey("secret");
        rest.setBucketName(BUCKET);
        properties.setRest(rest);

        context = new AnnotationConfigApplicationContext();
        context.registerBean(
                AccountFileMapper.class,
                () -> mock(AccountFileMapper.class));
        context.registerBean(
                AccountMapper.class,
                () -> mock(AccountMapper.class));
        context.registerBean(
                FileMapper.class,
                () -> mock(FileMapper.class));
        context.registerBean(
                StorageMapper.class,
                () -> mock(StorageMapper.class));
        context.registerBean(
                "restStoreEngine",
                StoreEngine.class,
                () -> restEngine);
        context.registerBean(
                "minioFileStoreEngine",
                StoreEngine.class,
                () -> minioEngine);
        context.registerBean(
                StorageProperties.class,
                () -> properties);
        context.registerBean(AccountFileServiceImpl.class);
        context.registerBean(AccountServiceImpl.class);
        context.refresh();
    }

    @AfterEach
    void closeContext() {
        context.close();
    }

    @Test
    void accountFileUploadUsesTheQualifiedRestStoreEngine() {
        MultipartFile file = file("report.pdf");
        FileUploadReq request = new FileUploadReq()
                .setFileName(file.getOriginalFilename())
                .setFile(file);

        String objectKey = context.getBean(AccountFileServiceImpl.class)
                .storeFile(request);

        assertThat(objectKey)
                .startsWith("files/")
                .endsWith(".pdf");
        assertThat(restEngine.bucketName).isEqualTo(BUCKET);
        assertThat(restEngine.objectKey).isEqualTo(objectKey);
        assertThat(restEngine.file).isSameAs(file);
        assertThat(minioEngine.uploadCalls).isZero();
    }

    @Test
    void avatarUploadUsesTheQualifiedRestStoreEngine() {
        MultipartFile file = file("avatar.png");

        String url = context.getBean(AccountServiceImpl.class)
                .uploadAvatar(file);

        assertThat(restEngine.bucketName).isEqualTo(BUCKET);
        assertThat(restEngine.objectKey)
                .startsWith("avatars/")
                .endsWith(".png");
        assertThat(url).isEqualTo(
                "http://store.example/files/" +
                        BUCKET +
                        "/" +
                        restEngine.objectKey);
        assertThat(minioEngine.uploadCalls).isZero();
    }

    @Test
    void accountFileUploadRejectsMissingMultipartFileBeforeStorageCall() {
        FileUploadReq request = new FileUploadReq()
                .setFileName("report.pdf");

        assertThatThrownBy(() -> context
                .getBean(AccountFileServiceImpl.class)
                .storeFile(request))
                .isInstanceOf(BizException.class)
                .hasMessage(BizCodeEnum.FILE_UPLOAD_FAILED.getMessage());

        assertThat(restEngine.uploadCalls).isZero();
        assertThat(minioEngine.uploadCalls).isZero();
    }

    private static MultipartFile file(String name) {
        return new MockMultipartFile(
                "file",
                name,
                "application/octet-stream",
                "content".getBytes());
    }

    private static final class CapturingStoreEngine implements StoreEngine {
        private final String name;
        private String bucketName;
        private String objectKey;
        private MultipartFile file;
        private int uploadCalls;

        private CapturingStoreEngine(String name) {
            this.name = name;
        }

        @Override
        public boolean upload(
                String bucketName,
                String objectKey,
                MultipartFile file) {
            this.bucketName = bucketName;
            this.objectKey = objectKey;
            this.file = file;
            uploadCalls++;
            return true;
        }

        @Override
        public String getDownloadUrl(
                String bucketName,
                String remoteFileName,
                long timeout,
                TimeUnit unit) {
            return "http://store.example/files/" +
                    bucketName +
                    "/" +
                    remoteFileName;
        }

        @Override
        public boolean bucketExists(String bucketName) {
            throw new UnsupportedOperationException(name);
        }

        @Override
        public boolean removeBucket(String bucketName) {
            throw new UnsupportedOperationException(name);
        }

        @Override
        public void createBucket(String bucketName) {
            throw new UnsupportedOperationException(name);
        }

        @Override
        public List<Bucket> getAllBucket() {
            throw new UnsupportedOperationException(name);
        }

        @Override
        public List<S3ObjectSummary> listObjects(String bucketName) {
            throw new UnsupportedOperationException(name);
        }

        @Override
        public boolean doesObjectExist(String bucketName, String objectKey) {
            throw new UnsupportedOperationException(name);
        }

        @Override
        public boolean upload(
                String bucketName,
                String objectKey,
                String localFileName) {
            throw new UnsupportedOperationException(name);
        }

        @Override
        public boolean delete(String bucketName, String objectKey) {
            throw new UnsupportedOperationException(name);
        }

        @Override
        public void download2Response(
                String bucketName,
                String objectKey,
                HttpServletResponse response) {
            throw new UnsupportedOperationException(name);
        }
    }
}
