package com.nabob.component;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.services.s3.model.Bucket;
import com.amazonaws.services.s3.model.S3ObjectSummary;

import jakarta.servlet.http.HttpServletResponse;

public class LocalFileStoreEngine implements StoreEngine {

    @Override
    public void createBucket(String bucketName) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createBucket'");
    }

    @Override
    public List<Bucket> getAllBucket() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getAllBucket'");
    }

    @Override
    public List<S3ObjectSummary> listObjects(String bucketName) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'listObjects'");
    }

    @Override
    public boolean bucketExist(String bucketName, String objectKey) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'doesBucketExist'");
    }

    @Override
    public boolean upload(String bucketName, String objectKey, String localFilePath) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'upload'");
    }

    @Override
    public boolean upload(String bucketName, String objectKey, MultipartFile file) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'upload'");
    }

    @Override
    public boolean removeBucket(String bucketName, String objectKey) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    @Override
    public String getDownloadUrl(String bucketName, String remoteFileName, long timeout, TimeUnit unit) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getDownloadUrl'");
    }

    @Override
    public void download2Response(String bucketName, String objectKey, HttpServletResponse response) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'download2Response'");
    }

}
