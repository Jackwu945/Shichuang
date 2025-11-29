package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.service.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
            contentType = resource.getURL().openConnection().getContentType();
        } catch (Exception ignored) {}
        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType)
                .body(resource);
    }
}
