package com.example.fileserver.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

/**
 * 檔案下載紀錄實體 (Entity for File Download Record)
 */
@Entity
@Table(name = "download_record")
@Data
@NoArgsConstructor
public class DownloadRecord {

    @Id
    @UuidGenerator
    private String id; // 使用 Hibernate UUID 生成器

    private String fileName; // 下載的檔案名稱
    
    private LocalDateTime downloadedAt; // 下載時間

    @PrePersist
    protected void onCreate() {
        this.downloadedAt = LocalDateTime.now();
    }
}
