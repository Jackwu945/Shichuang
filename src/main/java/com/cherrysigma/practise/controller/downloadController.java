package com.cherrysigma.practise.controller;
import com.cherrysigma.practise.vo.ResultVO;
import com.cherrysigma.practise.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/files")
public class downloadController {

    private final MaterialService materialService;

    @Autowired
    public downloadController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<?> downloadFile(@PathVariable Long id) {
        try {
            // Get file details and resource from service
            var fileDetails = materialService.getFileDetails(id);
            Resource fileResource = materialService.loadFileAsResource(fileDetails.getFilePath());

            // Prepare filename for download with proper encoding
            String encodedFilename = URLEncoder.encode(fileDetails.getOriginalName(), StandardCharsets.UTF_8.toString())
                    .replaceAll("\\+", "%20");

            // Set content disposition header with filename
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(fileDetails.getContentType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename*=UTF-8''" + encodedFilename)
                    .body(fileResource);
        } catch (IOException e) {
            System.out.println("File download failed: " + e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ResultVO.fail("File download failed: " + e.getMessage()));
        } catch (Exception e) {
            System.out.println("File not found: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
}