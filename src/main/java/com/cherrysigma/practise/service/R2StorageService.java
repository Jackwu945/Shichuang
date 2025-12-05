package src.main.java.com.cherrysigma.practise.service;

import src.main.java.com.cherrysigma.practise.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.UUID;

@Service
@ConditionalOnProperty(prefix = "storage", name = "type", havingValue = "r2", matchIfMissing = true)
public class R2StorageService implements StorageService {

    @Value("${r2.endpoint}")
    private String endpoint;

    @Value("${r2.region:us-east-1}")
    private String region;

    @Value("${r2.access-key}")
    private String accessKey;

    @Value("${r2.secret-key}")
    private String secretKey;

    @Value("${r2.bucket}")
    private String bucket;

    private S3Client s3;

    @PostConstruct
    public void init() {
        try {
            S3ClientBuilder b = S3Client.builder()
                    .region(Region.of(region))
                    .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)));
            if (endpoint != null && !endpoint.isEmpty()) {
                b.endpointOverride(URI.create(endpoint));
            }
            s3 = b.build();
            System.out.println("[R2StorageService] initialized. endpoint=" + endpoint + " bucket=" + bucket + " region=" + region);
        } catch (Exception e) {
            throw new FileStorageException("初始化 R2 S3 客户端失败", e);
        }
    }

    @Override
    public String storeFile(MultipartFile file) {
        String original = file.getOriginalFilename();
        String ext = null;
        if (original != null && original.contains("")) {
            ext = original.substring(original.lastIndexOf('.'));
        }
        String key = UUID.randomUUID().toString() + (ext != null ? ext : "");
        try (InputStream is = file.getInputStream()) {
            PutObjectRequest req = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(key)
                    .contentType(file.getContentType())
                    .contentLength(file.getSize())
                    .build();
            s3.putObject(req, RequestBody.fromInputStream(is, file.getSize()));
            return key;
        } catch (IOException e) {
            throw new FileStorageException("上传文件到 R2 失败", e);
        }
    }

    @Override
    public void deleteFile(String path) {
        try {
            DeleteObjectRequest req = DeleteObjectRequest.builder().bucket(bucket).key(path).build();
            s3.deleteObject(req);
        } catch (Exception e) {
            throw new FileStorageException("删除 R2 对象失败: " + path, e);
        }
    }

    @Override
    public Resource loadAsResource(String path) {
        try {
            GetObjectRequest req = GetObjectRequest.builder().bucket(bucket).key(path).build();
            ResponseInputStream<GetObjectResponse> is = s3.getObject(req);
            return new InputStreamResource(is);
        } catch (Exception e) {
            throw new FileStorageException("无法从 R2 加载对象: " + path, e);
        }
    }
}
