package src.main.java.com.cherrysigma.practise.service.impl;

import src.main.java.com.cherrysigma.practise.dao.MaterialDAO;
import src.main.java.com.cherrysigma.practise.entity.FileMaterial;
import src.main.java.com.cherrysigma.practise.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class MaterialServiceImpl implements MaterialService {

    private final MaterialDAO materialDAO;
    private final Path fileStorageLocation;

    @Autowired
    public MaterialServiceImpl(MaterialDAO materialDAO) {
        this.materialDAO = materialDAO;
        this.fileStorageLocation = Paths.get("uploads")
                .toAbsolutePath().normalize();

        // Create directory if it doesn't exist
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    @Override
    public FileMaterial getFileDetails(Long id) throws Exception {
        FileMaterial material = materialDAO.getMaterialById(id);
        if (material == null) {
            throw new Exception("File not found with id: " + id);
        }
        return material;
    }

    @Override
    public Resource loadFileAsResource(String filePath) throws IOException {
        try {
            Path path = this.fileStorageLocation.resolve(filePath).normalize();
            Resource resource = new UrlResource(path.toUri());

            if (resource.exists()) {
                return resource;
            } else {
                throw new IOException("File not found: " + filePath);
            }
        } catch (MalformedURLException ex) {
            throw new IOException("File not found: " + filePath, ex);
        }
    }
}