# MP3格式转换器

一个基于Spring Boot的音频格式转换服务，支持将各种音频格式转换为MP3格式。

## 功能特性

- 🎵 支持多种音频格式（WAV, AAC, FLAC, OGG, M4A, WMA, MP3）
- 🔄 批量转换功能
- ⚡ 实时转换进度显示
- 📁 文件上传和下载
- 🔧 可配置比特率（128-320 kbps）
- 🌐 RESTful API接口
- 🚀 高性能音频处理

## 技术栈

- 后端：Spring Boot 3.2.0
- 音频处理：FFmpeg + JavaCV
- 文件处理：Apache Commons FileUpload
- 构建工具：Maven

## 安装与运行

### 前端要求

1. 确保已安装 [FFmpeg](https://ffmpeg.org/download.html)
2. 在 `application.properties` 中配置正确的 FFmpeg 路径：
   ```properties
   ffmpeg.path=C:/ffmpeg/bin/ffmpeg.exe
   ```

### 后端运行

```bash
# 克隆项目
git clone https://github.com/LCYang0420/Frist-repository.git
cd mp3-converter

# 构建项目
mvn clean package

# 运行应用
java -jar target/mp3-converter-1.0.0.jar
```

或使用 Maven 直接运行：
```bash
mvn spring-boot:run
```

### 前端使用

1. 打开 `mp3-converter.html`
2. 拖拽或点击上传音频文件
3. 选择比特率
4. 点击转换并下载结果

## API 接口

### 上传文件
```
POST /api/upload
Content-Type: multipart/form-data
```

### 单文件转换
```
POST /api/convert
Content-Type: multipart/form-data
Parameters:
- file: 音频文件
- bitrate: 比特率 (可选，默认192)
```

### 批量转换
```
POST /api/convert-batch
Content-Type: multipart/form-data
Parameters:
- files: 多个音频文件
- bitrate: 比特率 (可选，默认192)
```

### 下载文件
```
GET /api/download/{filename}
```

### 获取状态
```
GET /api/status
```

### 获取支持的格式
```
GET /api/supported-formats
```

### 删除文件
```
DELETE /api/file/{filename}
```

## 配置说明

### application.properties 主要配置项

```properties
# 服务器配置
server.port=8080
server.servlet.context-path=/mp3-converter

# 文件上传配置
file.upload.max-size=10MB
file.upload.max-request-size=50MB
file.upload.upload-dir=uploads

# FFmpeg路径
ffmpeg.path=C:/ffmpeg/bin/ffmpeg.exe

# CORS配置
cors.allowed-origins=http://localhost:3000,http://localhost:8080,http://127.0.0.1:3000
```

## 支持的音频格式

- **MP3** - MPEG-1 Audio Layer III
- **WAV** - Waveform Audio File Format
- **AAC** - Advanced Audio Coding
- **FLAC** - Free Lossless Audio Codec
- **OGG** - Ogg Vorbis
- **M4A** - MPEG-4 Audio
- **WMA** - Windows Media Audio

## 开发说明

### 项目结构

```
src/
├── main/
│   ├── java/com/mp3converter/
│   │   ├── Mp3ConverterApplication.java      # 主应用类
│   │   ├── config/                           # 配置类
│   │   ├── controller/                       # 控制器
│   │   ├── dto/                             # 数据传输对象
│   │   ├── exception/                      # 异常处理
│   │   ├── service/                        # 服务层
│   │   └── util/                           # 工具类
│   └── resources/
│       ├── application.properties          # 配置文件
└── test/
```

### 添加新的音频格式支持

1. 在 `FileUtils.isAudioFile()` 中添加格式检查
2. 在 `AudioConversionService` 中添加对应的转换逻辑
3. 更新 `application.properties` 中的MIME类型映射

## 注意事项

1. 确保FFmpeg已正确安装并在系统PATH中
2. 大文件转换可能需要较多内存
3. 建议在生产环境中增加文件大小限制
4. 考虑添加用户认证和权限控制

## 许可证

MIT License

## 贡献

欢迎提交 Issue 和 Pull Request！

## 作者

LCYang0420