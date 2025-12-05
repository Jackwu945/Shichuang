package src.main.java.com.cherrysigma.practise.controller;

import src.main.java.com.cherrysigma.practise.service.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/uploads")
public class DownloadController {

    @Autowired
    private StorageService storageService;

    @GetMapping("/{filename:.+}")
    public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
        // Diagnostic log to show which implementation handles the request
        try {
            System.out.println("[DownloadController] handling request for '" + filename + "' using StorageService impl: " + storageService.getClass().getName());
        } catch (Exception e) {
            System.out.println("[DownloadController] unable to determine StorageService impl: " + e.getMessage());
        }

        Resource resource = storageService.loadAsResource(filename);

        String contentType = null;
        try {
            // 尝试从 URL 连接获取 content type
            contentType = resource.getURL().openConnection().getContentType();
        } catch (Exception e) {
            // 如果失败，从文件扩展名推断
            String lowerFilename = filename.toLowerCase();
            if (lowerFilename.endsWith(".pdf")) {
                contentType = "application/pdf";
            } else if (lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg")) {
                contentType = "image/jpeg";
            } else if (lowerFilename.endsWith(".png")) {
                contentType = "image/png";
            } else if (lowerFilename.endsWith(".gif")) {
                contentType = "image/gif";
            } else if (lowerFilename.endsWith(".txt")) {
                contentType = "text/plain";
            } else if (lowerFilename.endsWith(".doc")) {
                contentType = "application/msword";
            } else if (lowerFilename.endsWith(".docx")) {
                contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            }
        }

        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        // 对文件名进行 URL 编码以支持中文
        String displayFilename = filename;
        if (filename.contains("/")) {
            displayFilename = filename.substring(filename.lastIndexOf("/") + 1);
        }
        String encodedFilename = URLEncoder.encode(displayFilename, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\"" + displayFilename + "\"; filename*=UTF-8''" + encodedFilename)
                .body(resource);
    }
}
