# Spring Boot + Vue 3 檔案上下傳系統 (File Upload/Download System)

這是一個基於前後端分離架構設計的檔案上傳與下載系統，支援大檔案的分塊上傳 (Chunked Upload) 與斷點續傳機制。

## 技術棧 (Tech Stack)

### 後端 (Backend)
- **Java 21**
- **Spring Boot 3.4.3**
- **Spring Data JPA** (與 SQLite 整合)
- **SQLite** (本機輕量資料庫 `file_system.db`)
- **Swagger UI** (OpenAPI API 文件生成)
- **Maven** (專案建置與依賴管理)

### 前端 (Frontend)
- **Vue 3** (Composition API)
- **Vite** (前端建置工具)
- **Element Plus** (UI 元件庫，提供拖曳上傳與列表介面)
- **Axios** (處理 HTTP 請求)

---

## 系統特色 (Features)

1. **大檔案分塊上傳 (Chunked Upload)**
   - 預設前端會將大檔案分割成多個 5MB 的小區塊上傳。
   - 所有區塊上傳完畢後，發送合併請求由後端合併成完整檔案。
   - 解決單一請求過大被伺服器阻擋的問題，並為續傳打下基礎。
2. **拖曳上傳 (Drag and Drop)**
   - 支援將檔案直接拖曳至網頁指定區域進行上傳。
3. **副檔名過濾 (File Extension Filter)**
   - 預設拒絕 `.exe`, `.sh`, `.bat`, `.cmd` 等可執行檔，保障伺服器安全。
   - 可透過 `application.yml` 輕鬆設定。
4. **檔案目錄結構**
   - 實體檔案儲存於本地端的 `uploads` 資料夾（可於設定檔調整）。
   - 檔案元資料（名稱、大小、類型）儲存於 SQLite 資料庫。
5. **API 文件**
   - 內建 Swagger UI，提供視覺化的 API 介面測試。

---

## 專案啟動指南 (Getting Started)

### 1. 啟動後端 (Spring Boot)

請確保您的電腦已安裝 **Java 21 (或以上)** 與 **Maven**。

1. 進入後端根目錄：
   ```bash
   cd file-server
   ```
2. 編譯並啟動應用程式：
   ```bash
   mvn spring-boot:run
   ```
3. 啟動成功後，後端服務將運行於 `http://localhost:8080`。
4. 存取 API 文件 (Swagger UI)：
   [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

### 2. 啟動前端 (Vue 3)

這部分專案設定位於根目錄的 `file-client`（即將建立）。
請確保安裝了 **Node.js (18+)**。

1. 進入前端根目錄：
   ```bash
   cd file-client
   ```
2. 安裝依賴套件：
   ```bash
   npm install
   ```
3. 啟動開發伺服器：
   ```bash
   npm run dev
   ```
4. 開啟瀏覽器存取終端機提示的本地網址（通常為 `http://localhost:5173`）。

---

## 資料庫結構 (Database Schema)

系統啟動時會自動在後端根目錄建立 `file_system.db`（SQLite 檔案），並透過 Hibernate 自動生成資料表。主要使用單一資料表 `file_metadata`。

| 欄位名稱 (Column)    | 類型 (Type)      | 說明 (Description)                 |
| :------------------- | :--------------- | :--------------------------------- |
| `id`                 | VARCHAR(255) (PK)| UUID，上傳任務的唯一識別碼           |
| `original_file_name` | VARCHAR(255)     | 使用者上傳時的原始檔案名稱           |
| `stored_file_path`   | VARCHAR(255)     | 儲存在伺服器硬碟上的相對路徑         |
| `file_size`          | BIGINT           | 檔案大小 (Bytes)                   |
| `content_type`       | VARCHAR(255)     | 檔案的 MIME 類型 (例如 image/png)   |
| `upload_status`      | VARCHAR(255)     | 上傳狀態 (UPLOADING / COMPLETED)   |
| `created_at`         | DATETIME         | 任務建立時間                       |

### `download_record` (下載紀錄表)

| 欄位名稱 (Column)    | 類型 (Type)      | 說明 (Description)                 |
| :------------------- | :--------------- | :--------------------------------- |
| `id`                 | VARCHAR(255) (PK)| UUID，下載紀錄的唯一識別碼           |
| `file_name`          | VARCHAR(255)     | 下載的檔案名稱                      |
| `downloaded_at`      | DATETIME         | 下載時間                           |

---

## 自訂設定 (Customizing Settings)

您可以修改後端專案中的 `src/main/resources/application.yml` 來調整系統行為：

```yaml
file:
  storage:
    base-path: ./uploads # 修改儲存目錄 (支援相對與絕對路徑)
  upload:
    max-size: 1073741824 # 設定單一檔案大小上限 (預設 1GB = 1024 * 1024 * 1024 bytes)
    exclude-extensions: exe,sh,bat,cmd # 新增或移除阻擋的副檔名
```
