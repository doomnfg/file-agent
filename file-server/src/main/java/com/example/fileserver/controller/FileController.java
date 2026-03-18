package com.example.fileserver.controller;

import com.example.fileserver.entity.FileMetadata;
import com.example.fileserver.service.FileStorageService;
import com.example.fileserver.entity.DownloadRecord;
import com.example.fileserver.repository.DownloadRecordRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import com.example.fileserver.service.FileSystemItemDTO;

/**
 * 檔案上傳與下載的控制器 (File Controller)
 */
@RestController
@RequestMapping("/api/files")
@Tag(name = "File Management", description = "檔案上傳與下載 API")
@CrossOrigin(origins = "*") // 允許前端跨域存取 (CORS)
public class FileController {

    private final FileStorageService fileStorageService;
    private final DownloadRecordRepository downloadRecordRepository;

    @Autowired
    public FileController(FileStorageService fileStorageService, DownloadRecordRepository downloadRecordRepository) {
        this.fileStorageService = fileStorageService;
        this.downloadRecordRepository = downloadRecordRepository;
    }

    @Operation(summary = "初始化上傳任務 (Init Upload)")
    @PostMapping("/upload/init")
    public ResponseEntity<Map<String, String>> initUpload(@RequestParam String filename,
                                                          @RequestParam(required = false) String contentType) {
        String uploadId = fileStorageService.initUpload(filename, contentType);
        return ResponseEntity.ok(Map.of("uploadId", uploadId));
    }

    @Operation(summary = "上傳檔案分塊 (Upload Chunk)")
    @PostMapping("/upload/{uploadId}")
    public ResponseEntity<Void> uploadChunk(@PathVariable String uploadId,
                                            @RequestParam("chunkIndex") int chunkIndex,
                                            @RequestParam("file") MultipartFile file) {
        fileStorageService.uploadChunk(uploadId, chunkIndex, file);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "合併檔案分塊 (Merge Chunks)")
    @PostMapping("/upload/{uploadId}/merge")
    public ResponseEntity<FileMetadata> mergeChunks(@PathVariable String uploadId,
                                                    @RequestParam("filename") String filename,
                                                    @RequestParam("totalSize") long totalSize) {
        FileMetadata metadata = fileStorageService.mergeChunks(uploadId, filename, totalSize);
        return ResponseEntity.ok(metadata);
    }

    @Operation(summary = "取得已上傳檔案清單 (List Files)")
    @GetMapping
    public ResponseEntity<List<FileMetadata>> listFiles() {
        return ResponseEntity.ok(fileStorageService.listCompletedFiles());
    }

    @Operation(summary = "下載檔案 (Download File)")
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String id) {
        FileMetadata metadata = fileStorageService.getMetadata(id);
        Resource resource = fileStorageService.loadFileAsResource(id);

        String contentType = metadata.getContentType();
        String filename = metadata.getOriginalFileName();

        try {
            filename = java.net.URLEncoder.encode(filename, "UTF-8").replaceAll("\\+", "%20");
        } catch (java.io.UnsupportedEncodingException e) {
            // Ignore, UTF-8 is always supported
        }

        // 紀錄下載
        DownloadRecord record = new DownloadRecord();
        record.setFileName(metadata.getOriginalFileName());
        downloadRecordRepository.save(record);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType != null ? contentType : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .body(resource);
    }

    @Operation(summary = "瀏覽實體目錄 (Explore Directory)")
    @GetMapping("/explore")
    public ResponseEntity<List<FileSystemItemDTO>> exploreDirectory(
            @RequestParam(required = false, defaultValue = "") String path) {
        List<FileSystemItemDTO> items = fileStorageService.exploreDirectory(path);
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "以路徑下載檔案 (Download File by Path)")
    @GetMapping("/download/path")
    public ResponseEntity<Resource> downloadFileByPath(@RequestParam String path) {
        Resource resource = fileStorageService.loadFileAsResourceByPath(path);
        
        // 解析檔名
        String filename = resource.getFilename();
        if (filename == null) {
            filename = "downloaded_file";
        }
        
        try {
            filename = java.net.URLEncoder.encode(filename, "UTF-8").replaceAll("\\+", "%20");
        } catch (java.io.UnsupportedEncodingException e) {
            // Ignore
        }

        // 簡單判斷 Mime Type
        String contentType = "application/octet-stream";
        try {
            java.nio.file.Path nioPath = resource.getFile().toPath();
            contentType = java.nio.file.Files.probeContentType(nioPath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
        } catch (Exception e) {
            // Ignore
        }

        // 紀錄下載
        DownloadRecord record = new DownloadRecord();
        record.setFileName(resource.getFilename());
        downloadRecordRepository.save(record);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .body(resource);
    }
}
