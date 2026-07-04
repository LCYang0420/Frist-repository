# 项目结构

```
mp3-converter/
├── README.md                    # 项目说明文档
├── pom.xml                     # Maven依赖管理
├── PROJECT_STRUCTURE.md         # 项目结构说明
├── git-push.sh                 # Git推送脚本 (Linux/Mac)
├── git-push.bat                # Git推送脚本 (Windows)
├── mp3-converter.html          # 前端页面
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       ├── mp3converter/        # 主应用包
│       │       │   ├── Mp3ConverterApplication.java     # Spring Boot启动类
│       │       │   ├── config/                        # 配置类
│       │       │   │   └── FileUploadConfig.java      # 文件上传配置
│       │       │   ├── dto/                          # 数据传输对象
│       │       │   │   ├── ApiResponse.java         # 统一响应格式
│       │       │   │   └── ConversionRequest.java    # 转换请求对象
│       │       │   ├── exception/                   # 异常处理
│       │       │   │   ├── ConversionException.java  # 转换异常
│       │       │   │   ├── FileStorageException.java # 文件存储异常
│       │       │   │   └── GlobalExceptionHandler.java # 全局异常处理器
│       │       │   ├── service/                     # 服务层
│       │       │   │   ├── AudioConversionService.java # 音频转换服务
│       │       │   │   └── FileStorageService.java     # 文件存储服务
│       │       │   └── util/                        # 工具类
│       │       │       └── FileUtils.java            # 文件工具类
│       │       └── mp3controller/                   # 控制器包
│       │           └── AudioConverterController.java  # 音频转换控制器
│       └── resources/
│           └── application.properties                # Spring Boot配置文件
├── uploads/                     # 上传文件目录 (运行时创建)
└── logs/                       # 日志目录 (运行时创建)
```

## 主要文件说明

### 前端文件
- `mp3-converter.html` - 完整的前端页面，支持拖拽上传、批量转换等功能

### 后端文件
- `Mp3ConverterApplication.java` - Spring Boot应用入口
- `AudioConverterController.java` - REST API控制器，处理所有HTTP请求
- `AudioConversionService.java` - 音频转换核心服务，集成FFmpeg
- `FileStorageService.java` - 文件存储服务
- `FileUploadConfig.java` - 文件上传配置
- `FileUtils.java` - 文件处理工具类

### 配置文件
- `pom.xml` - Maven项目配置和依赖
- `application.properties` - Spring Boot配置文件

### 文档
- `README.md` - 项目使用说明
- `PROJECT_STRUCTURE.md` - 项目结构说明

## 运行步骤

1. **安装FFmpeg**
   - 从 https://ffmpeg.org/download.html 下载安装
   - 在`application.properties`中配置正确的路径

2. **运行后端**
   ```bash
   mvn spring-boot:run
   ```

3. **使用前端**
   - 直接打开`mp3-converter.html`
   - 或使用简单的HTTP服务器

4. **推送到GitHub**
   ```bash
   ./git-push.sh  # Linux/Mac
   git-push.bat    # Windows
   ```