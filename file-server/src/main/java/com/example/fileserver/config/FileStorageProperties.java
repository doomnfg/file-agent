package com.example.fileserver.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 檔案伺服器相關設定屬性映射
 */
@Configuration
@ConfigurationProperties(prefix = "file")
public class FileStorageProperties {

    private Storage storage = new Storage();
    private Upload upload = new Upload();
    private Admin admin = new Admin();

    public Admin getAdmin() {
        return admin;
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
    }

    public Storage getStorage() {
        return storage;
    }

    public void setStorage(Storage storage) {
        this.storage = storage;
    }

    public Upload getUpload() {
        return upload;
    }

    public void setUpload(Upload upload) {
        this.upload = upload;
    }

    public static class Storage {
        private String basePath = "./uploads";

        public String getBasePath() {
            return basePath;
        }

        public void setBasePath(String basePath) {
            this.basePath = basePath;
        }
    }

    public static class Upload {
        private long maxSize = 1073741824L; // Default 1GB
        private List<String> excludeExtensions = List.of("exe", "sh", "bat", "cmd");

        public long getMaxSize() {
            return maxSize;
        }

        public void setMaxSize(long maxSize) {
            this.maxSize = maxSize;
        }

        public List<String> getExcludeExtensions() {
            return excludeExtensions;
        }

        public void setExcludeExtensions(List<String> excludeExtensions) {
            this.excludeExtensions = excludeExtensions;
        }
    }

    public static class Admin {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
