package com.nabob.component;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.web.multipart.MultipartFile;
import com.amazonaws.services.s3.model.Bucket;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import jakarta.servlet.http.HttpServletResponse;

public interface StoreEngine {

    /**
     * 创建存储桶
     * @param bucketName 存储桶名称
     */
    void createBucket(String bucketName);

    /**
     * 获取存储桶中的对象列表
     * @param bucketName 存储桶名称
     * @return 存储桶中的对象列表
     */
    List<Bucket> getAllBucket();

    /**
     * 获取存储桶中的对象列表
     * @param bucketName 存储桶名称
     * @return 存储桶中的对象列表
     */
    List<S3ObjectSummary> listObjects(String bucketName);
    /**
     * 检查存储桶是否存在
     * @param bucketName 存储桶名称
     * @param objectKey 存储桶中的对象名称
     * @return 存储桶是否存在
     */
    boolean bucketExist(String bucketName, String objectKey);
    /**
     * 将本地文件上传到存储桶
     * @param bucketName 存储桶名称
     * @param objectKey 存储桶中的对象名称
     * @param localFilePath 本地文件路径
     */
    boolean upload(String bucketName, String objectKey, String localFilePath);

    /**
     * 将MultipartFile上传到存储桶
     * @param bucketName 存储桶名称
     * @param objectKey 存储桶中的对象名称
     * @param file 要上传的文件
     */
    boolean upload(String bucketName, String objectKey, MultipartFile file);
    
    /**
     * 从指定存储中删除对象
     * @param bucketName 存储桶名称
     * @param objectKey 存储桶中的对象名称
     */
    boolean removeBucket(String bucketName, String objectKey);

    /**
     * 获取下载文件的URL
     * @param bucketName 存储桶名称
     * @param remoteFileName 存储桶中的对象名称
     * @param timeout 超时时间
     * @param unit 时间单位
     * @return 下载文件的URL
     */
    String getDownloadUrl(String bucketName, String remoteFileName, long timeout, TimeUnit unit);
    
    /**
     * 下载文件到响应体
     * @param bucketName 存储桶名称
     * @param objectKey 存储桶中的对象名称
     * @param response 响应对象
     */
    void download2Response(String bucketName, String objectKey, HttpServletResponse response);
}
