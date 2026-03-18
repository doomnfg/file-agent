package com.example.fileserver.repository;

import com.example.fileserver.entity.FileMetadata;
import com.example.fileserver.entity.UploadStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 檔案元資料資料庫操作庫 (Repository for File Metadata)
 */
public interface FileMetadataRepository extends JpaRepository<FileMetadata, String> {
    List<FileMetadata> findByUploadStatus(UploadStatus status);
}
