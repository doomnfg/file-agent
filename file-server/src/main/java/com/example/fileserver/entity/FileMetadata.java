package com.example.fileserver.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

/**
 * 檔案元資料實體 (Entity for File Metadata)
 */
@Entity
@Table(name = "file_metadata")
@Data
@NoArgsConstructor
public class FileMetadata {

    @Id
    @UuidGenerator
    private String id; // 使用 Hibernate UUID 生成器

    private String originalFileName; // 原始檔案名稱
    
    private String storedFilePath; // 實際儲存的相對路徑
    
    private Long fileSize; // 檔案大小 (Bytes)
    
    private String contentType; // 檔案類型 (MIME type)
    
    @Enumerated(EnumType.STRING)
    private UploadStatus uploadStatus; // 使用 Enum 取代 String
    
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.uploadStatus == null) {
            this.uploadStatus = UploadStatus.UPLOADING;
        }
    }
}
