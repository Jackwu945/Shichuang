package com.cherrysigma.practise.service;

            import com.cherrysigma.practise.exception.FileStorageException;
            import org.springframework.beans.factory.annotation.Value;
            import org.springframework.stereotype.Service;
            import org.springframework.util.StringUtils;
            import org.springframework.web.multipart.MultipartFile;

            import java.io.IOException;
            import java.nio.file.Files;
            import java.nio.file.Path;
            import java.nio.file.Paths;
            import java.nio.file.StandardCopyOption;
            import java.util.UUID;

@Service
            public class FileStorageService {
                @Value("${file.upload-dir}")
                private String uploadDir;

                public String storeFile(MultipartFile file) {
                    String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
                    String fileExtension = StringUtils.getFilenameExtension(originalFileName);
                    String fileName = UUID.randomUUID().toString() + 
                                     (fileExtension != null ? "." + fileExtension : "");
                    Path targetLocation = Paths.get(uploadDir).resolve(fileName);
                    try {
                        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
                        return fileName;
                    } catch (IOException ex) {
                        throw new FileStorageException("无法存储文件 " + fileName, ex);
                    }
                }
            }