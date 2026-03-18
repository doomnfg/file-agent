package com.example.fileserver.controller;

import com.example.fileserver.config.FileStorageProperties;
import com.example.fileserver.entity.DownloadRecord;
import com.example.fileserver.entity.FileMetadata;
import com.example.fileserver.repository.DownloadRecordRepository;
import com.example.fileserver.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

/**
 * 管理後台控制器 (Admin Controller)
 */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin Management", description = "管理後台專用 API")
@CrossOrigin(origins = "*") // 允許前端跨域存取
public class AdminController {

    private final FileStorageProperties properties;
    private final FileStorageService fileStorageService;
    private final DownloadRecordRepository downloadRecordRepository;

    @Autowired
    public AdminController(FileStorageProperties properties, 
                           FileStorageService fileStorageService, 
                           DownloadRecordRepository downloadRecordRepository) {
        this.properties = properties;
        this.fileStorageService = fileStorageService;
        this.downloadRecordRepository = downloadRecordRepository;
    }

    @Operation(summary = "管理員登入驗證 (Admin Login)")
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        // 簡單驗證，比對 application.yml 設定值
        if (properties.getAdmin().getUsername().equals(username) &&
            properties.getAdmin().getPassword().equals(password)) {
            return ResponseEntity.ok(Map.of("success", true, "message", "登入成功"));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success", false, "message", "帳號或密碼錯誤"));
        }
    }

    @Operation(summary = "取得磁碟空間資訊 (Get Space Info)")
    @GetMapping("/space")
    public ResponseEntity<Map<String, Long>> getSpaceInfo() {
        File uploadDir = Paths.get(properties.getStorage().getBasePath()).toAbsolutePath().normalize().toFile();
        
        long totalSpace = uploadDir.getTotalSpace();
        long freeSpace = uploadDir.getFreeSpace();
        long usableSpace = uploadDir.getUsableSpace();

        return ResponseEntity.ok(Map.of(
                "totalSpace", totalSpace,
                "freeSpace", freeSpace,
                "usableSpace", usableSpace
        ));
    }

    @Operation(summary = "取得上傳紀錄 (Get Upload Records)")
    @GetMapping("/uploads")
    public ResponseEntity<List<FileMetadata>> getUploads() {
        return ResponseEntity.ok(fileStorageService.listCompletedFiles());
    }

    @Operation(summary = "取得下載紀錄 (Get Download Records)")
    @GetMapping("/downloads")
    public ResponseEntity<List<DownloadRecord>> getDownloads() {
        return ResponseEntity.ok(downloadRecordRepository.findAllByOrderByDownloadedAtDesc());
    }
}
