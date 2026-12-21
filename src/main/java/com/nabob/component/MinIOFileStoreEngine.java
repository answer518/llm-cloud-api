package com.nabob.component;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3Client;
import com.amazonaws.services.s3.model.Bucket;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.amazonaws.util.IOUtils;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class MinIOFileStoreEngine implements StoreEngine {

    @Resource
    private AmazonS3Client amazonS3Client;
    @Override
    public void createBucket(String bucketName) {
        if (bucketExist(bucketName, "")) {
            return;
        }
        amazonS3Client.createBucket(bucketName);
        log.info("create bucket {} success", bucketName);
    }
 
    @Override
    public List<Bucket> getAllBucket() {
        log.info("getAll all bucket success");
        return amazonS3Client.listBuckets();
    }

    @Override
    public List<S3ObjectSummary> listObjects(String bucketName) {
        log.info("list objects {} success", bucketName);
        return amazonS3Client.listObjects(bucketName).getObjectSummaries();
    }

    @Override
    public boolean bucketExist(String bucketName, String objectKey) {
        return amazonS3Client.doesObjectExist(bucketName, objectKey);
    }

    @Override
    public boolean upload(String bucketName, String objectKey, String localFilePath) {
        log.info("upload {} {} success", bucketName, objectKey);
        if (bucketExist(bucketName, "")) {
            amazonS3Client.putObject(bucketName, objectKey, new File(localFilePath));
            return true;
        }
        return false;
    }

    @Override
    public boolean upload(String bucketName, String objectKey, MultipartFile file) {
        log.info("upload {} {} success", bucketName, objectKey);
        if (bucketExist(bucketName, "")) {
            try {
                ObjectMetadata objectMetadata = new ObjectMetadata();
                objectMetadata.setContentLength(file.getSize());
                objectMetadata.setContentType(file.getContentType());
                amazonS3Client.putObject(bucketName, objectKey, file.getInputStream(), objectMetadata);
                return true;
            } catch (Exception e) {
                log.error("upload {} {} failed", bucketName, objectKey, e);
            } 
        }
        return false;
    }

    @Override
    public boolean removeBucket(String bucketName, String objectKey) {
        if (!bucketExist(bucketName, objectKey)) {
            return false;
        }
        amazonS3Client.deleteObject(bucketName, objectKey);
        return true;
    }

    @Override
    public String getDownloadUrl(String bucketName, String remoteFileName, long timeout, TimeUnit unit) {
        Date expiration = new Date(System.currentTimeMillis() + unit.toMillis(timeout));
        return amazonS3Client.generatePresignedUrl(bucketName, remoteFileName, expiration).toString();
    }

    @Override
    public void download2Response(String bucketName, String objectKey, HttpServletResponse response) {
        log.info("download2Response {} {} success", bucketName);
        try {
            S3Object s3Object = amazonS3Client.getObject(bucketName, objectKey);
            response.setHeader("Content-Disposition", "attachment; filename=\"" + objectKey.substring(objectKey.lastIndexOf("/") + 1) + "\"");
            response.setContentType("application/force-download");
            response.setCharacterEncoding("UTF-8");
            IOUtils.copy(s3Object.getObjectContent(), response.getOutputStream());
        } catch (IOException e) {
            log.error("download2Response {} {} failed", bucketName, objectKey, e);
        }
    }

}
