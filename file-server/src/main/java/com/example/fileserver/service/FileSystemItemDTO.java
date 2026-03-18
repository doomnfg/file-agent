package com.example.fileserver.service;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * 檔案系統項目 DTO (傳遞檔案或資料夾資訊給前端)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileSystemItemDTO {
    /** 檔案或資料夾名稱 */
    private String name;
    
    /** 相對於儲存根目錄的路徑 */
    private String path;
    
    /** 是否為資料夾 */
    private boolean isDirectory;
    
    /** 檔案大小 (Bytes)，若是資料夾則為 null 或 0 */
    private Long size;
    
    /** 最後修改時間 (Epoch milliseconds) */
    private Long lastModified;
}
