package com.example.fileserver.repository;

import com.example.fileserver.entity.DownloadRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DownloadRecordRepository extends JpaRepository<DownloadRecord, String> {
    // 依據下載時間倒序排序
    List<DownloadRecord> findAllByOrderByDownloadedAtDesc();
}
