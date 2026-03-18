package com.example.fileserver.service;

import com.example.fileserver.config.FileStorageProperties;
import com.example.fileserver.entity.FileMetadata;
import com.example.fileserver.entity.UploadStatus;
import com.example.fileserver.repository.FileMetadataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.ArrayList;

/**
 * 檔案儲存服務 (File Storage Service)
 */
@Service
public class FileStorageService {

    private final Path fileStorageLocation;
    private final FileStorageProperties properties;
    private final FileMetadataRepository repository;

    @Autowired
    public FileStorageService(FileStorageProperties properties, FileMetadataRepository repository) {
        this.properties = properties;
        this.repository = repository;
        this.fileStorageLocation = Paths.get(properties.getStorage().getBasePath()).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new FileStorageException("無法建立儲存目錄。", ex);
        }
    }

    @Transactional
    public String initUpload(String originalFilename, String contentType) {
        validateExtension(originalFilename);

        FileMetadata metadata = new FileMetadata();
        metadata.setOriginalFileName(StringUtils.cleanPath(originalFilename));
        metadata.setContentType(contentType);
        metadata.setUploadStatus(UploadStatus.UPLOADING);
        metadata.setFileSize(0L);
        repository.save(metadata);

        Path tempDir = getTempDir(metadata.getId());
        try {
            Files.createDirectories(tempDir);
        } catch (IOException e) {
            throw new FileStorageException("無法建立暫存目錄。", e);
        }

        return metadata.getId();
    }

    public void uploadChunk(String uploadId, int chunkIndex, MultipartFile file) {
        Path tempDir = getTempDir(uploadId);
        if (!Files.exists(tempDir)) {
            throw new FileStorageException("無效的上傳任務 ID。");
        }

        Path targetLocation = tempDir.resolve(uploadId + "-" + chunkIndex + ".part");
        try {
            file.transferTo(targetLocation);
        } catch (IOException ex) {
            throw new FileStorageException("儲存分塊 " + chunkIndex + " 失敗。", ex);
        }
    }

    @Transactional
    public FileMetadata mergeChunks(String uploadId, String originalFilename, long totalSize) {
        validateSize(totalSize);
        FileMetadata metadata = repository.findById(uploadId)
                .orElseThrow(() -> new FileStorageException("找不到上傳任務: " + uploadId));

        if (UploadStatus.COMPLETED.equals(metadata.getUploadStatus())) {
            return metadata;
        }

        Path tempDir = getTempDir(uploadId);
        String cleanFileName = StringUtils.cleanPath(originalFilename);
        
        // 生成儲存路徑，建議使用 UUID 作為實際儲存名稱
        String storedFileName = uploadId + "_" + cleanFileName;
        Path targetLocation = this.fileStorageLocation.resolve(storedFileName);

        try (OutputStream out = Files.newOutputStream(targetLocation, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            try (Stream<Path> paths = Files.list(tempDir)) {
                List<Path> chunks = paths.filter(p -> p.toString().endsWith(".part"))
                        .sorted(Comparator.comparingInt(this::extractChunkIndex))
                        .toList();

                for (Path chunk : chunks) {
                    try (InputStream in = Files.newInputStream(chunk)) {
                        in.transferTo(out);
                    }
                }
            }

            metadata.setStoredFilePath(storedFileName);
            metadata.setFileSize(Files.size(targetLocation));
            metadata.setUploadStatus(UploadStatus.COMPLETED);
            repository.save(metadata);

            deleteDirectory(tempDir);
            return metadata;
        } catch (IOException ex) {
            throw new FileStorageException("合併檔案失敗。", ex);
        }
    }

    public List<FileMetadata> listCompletedFiles() {
        return repository.findByUploadStatus(UploadStatus.COMPLETED);
    }

    public FileMetadata getMetadata(String fileId) {
        return repository.findById(fileId)
                .orElseThrow(() -> new FileStorageException("檔案不存在: " + fileId));
    }

    public Resource loadFileAsResource(String fileId) {
        FileMetadata metadata = getMetadata(fileId);
        try {
            Path filePath = this.fileStorageLocation.resolve(metadata.getStoredFilePath()).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return resource;
            } else {
                throw new FileStorageException("實體檔案未找到: " + metadata.getOriginalFileName());
            }
        } catch (MalformedURLException ex) {
            throw new FileStorageException("檔案路徑無效。", ex);
        }
    }

    public List<FileSystemItemDTO> exploreDirectory(String relativePath) {
        try {
            Path targetPath = this.fileStorageLocation;
            if (StringUtils.hasText(relativePath)) {
                targetPath = this.fileStorageLocation.resolve(relativePath).normalize();
                // Security check to prevent directory traversal
                if (!targetPath.startsWith(this.fileStorageLocation)) {
                    throw new FileStorageException("無法存取該路徑");
                }
            }

            if (!Files.exists(targetPath) || !Files.isDirectory(targetPath)) {
                throw new FileStorageException("目錄不存在: " + relativePath);
            }

            List<FileSystemItemDTO> items = new ArrayList<>();
            try (Stream<Path> stream = Files.list(targetPath)) {
                stream.forEach(path -> {
                    try {
                        BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
                        FileSystemItemDTO dto = new FileSystemItemDTO();
                        dto.setName(path.getFileName().toString());
                        // Calculate relative path from base storage location
                        dto.setPath(this.fileStorageLocation.relativize(path).toString().replace("\\", "/"));
                        dto.setDirectory(attrs.isDirectory());
                        dto.setSize(attrs.isDirectory() ? null : attrs.size());
                        dto.setLastModified(attrs.lastModifiedTime().toMillis());
                        items.add(dto);
                    } catch (IOException e) {
                        // Skip files we can't read attributes for
                    }
                });
            }

            // Sort directories first, then by name
            items.sort((a, b) -> {
                if (a.isDirectory() && !b.isDirectory()) return -1;
                if (!a.isDirectory() && b.isDirectory()) return 1;
                return a.getName().compareToIgnoreCase(b.getName());
            });

            return items;

        } catch (IOException ex) {
            throw new FileStorageException("無法讀取目錄內容", ex);
        }
    }

    public Resource loadFileAsResourceByPath(String relativePath) {
        try {
            Path filePath = this.fileStorageLocation.resolve(relativePath).normalize();

            // Security check
            if (!filePath.startsWith(this.fileStorageLocation)) {
                throw new FileStorageException("不能存取此目錄之外的檔案。");
            }

            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable() && !Files.isDirectory(filePath)) {
                return resource;
            } else {
                throw new FileStorageException("找不到檔案或無法讀取: " + relativePath);
            }
        } catch (MalformedURLException ex) {
            throw new FileStorageException("檔案路徑無效: " + ex.getMessage(), ex);
        }
    }

    // --- Private Helper Methods ---

    private Path getTempDir(String uploadId) {
        return this.fileStorageLocation.resolve("temp_" + uploadId);
    }

    private void validateExtension(String filename) {
        if (!StringUtils.hasText(filename)) return;
        String ext = StringUtils.getFilenameExtension(filename);
        if (ext != null && properties.getUpload().getExcludeExtensions().contains(ext.toLowerCase())) {
            throw new FileStorageException("禁止上傳此類型的檔案。");
        }
    }

    private void validateSize(long size) {
        if (size > properties.getUpload().getMaxSize()) {
            throw new FileStorageException("檔案大小超過限制。");
        }
    }

    private int extractChunkIndex(Path path) {
        String name = path.getFileName().toString();
        String[] parts = name.split("-");
        if (parts.length > 1) {
            String indexStr = parts[parts.length - 1].replace(".part", "");
            try {
                return Integer.parseInt(indexStr);
            } catch (NumberFormatException ignored) {}
        }
        return 0;
    }

    private void deleteDirectory(Path pathToBeDeleted) throws IOException {
        if (Files.exists(pathToBeDeleted)) {
            try (Stream<Path> walk = Files.walk(pathToBeDeleted)) {
                walk.sorted(Comparator.reverseOrder())
                        .forEach(p -> {
                            try {
                                Files.delete(p);
                            } catch (IOException e) {
                                // 忽略個別檔案刪除失敗
                            }
                        });
            }
        }
    }
}
