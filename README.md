# SilkDecoder Spring Boot 适配模块

把 Android 库里的 `DecodeNative.java`、`SilkDecoder.java` 剥离成可在 Spring Boot（普通 JVM）中使用的独立模块。

## 与原项目的差异

| 项 | 原 Android 库 | 本适配模块 |
|---|---|---|
| Java 依赖 | 仅 `java.io.File` | 无 Android 依赖，Java 8+ 可用 |
| native 日志 | `__android_log_print` / `liblog` | 非 Android 平台输出到 stdout |
| 链接库 | `android`, `log` | 仅 `libm`（Linux） |
| 临时 PCM | 固定在 silk 同目录，并发会冲突 | `Files.createTempFile`，`finally` 清理 |
| 库加载 | `System.loadLibrary` | 先 `loadLibrary`，失败再从 classpath 资源解压加载 |

JNI 方法名保持 `Java_xyz_xxin_silkdecoder_DecodeNative_*`，因此**不要修改 `xyz.xxin.silkdecoder` 包名或 native 方法签名**。

## 目录结构

```text
springboot-adapter/
├── src/main/java/xyz/xxin/silkdecoder/
│   ├── SilkDecoder.java          # 对外 API
│   ├── DecodeNative.java         # JNI 声明
│   └── NativeLibraryLoader.java  # 跨平台 native 库加载
├── src/main/cpp/                 # 完整 native 源码（从原 decoder 模块复制）
│   ├── CMakeLists.txt            # JVM 版构建脚本
│   ├── head/PUBLIC.h             # 已改为跨平台日志
│   └── jni-headers/              # 无 JDK 时的 JNI 头文件回退
├── src/main/resources/native/    # 按平台放置 so/dylib/dll
└── scripts/build-native.sh       # Linux/macOS 一键编译
```

## 方式一：作为独立 Maven 模块引入

1. 把 `springboot-adapter` 复制到你的 Spring Boot 工程下（例如 `silkdecoder/`）。
2. 在父工程 `pom.xml` 的 `<modules>` 中加入该模块。
3. 业务模块添加依赖：

```xml
<dependency>
    <groupId>xyz.xxin</groupId>
    <artifactId>silkdecoder-springboot</artifactId>
    <version>1.0.0</version>
</dependency>
```

4. 确认 `src/main/resources/native/linux-x86_64/libdecoder.so` 存在（仓库已附带）。若目标机器架构不同，需在该机器上重新编译。

## 方式二：直接把源码拷进现有 Spring Boot 工程

把以下三个目录/文件拷到对应位置即可：

- `src/main/java/xyz/xxin/silkdecoder/*.java`
- `src/main/resources/native/<平台>/libdecoder.so`
- （仅在需要重新编译 native 时）`src/main/cpp/` 和 `scripts/build-native.sh`

## 重新编译 native 库

在目标平台执行：

```bash
./scripts/build-native.sh
```

产物会写入 `src/main/resources/native/<平台>/`。脚本优先使用本机 JDK 的 JNI 头文件；没有 JDK 时使用内置的 `jni-headers/`。

Windows 需要自行用 MSVC 编译 `src/main/cpp`，产物命名为 `decoder.dll` 并放到 `native/windows-x86_64/`。

## 在 Spring Boot 中使用

```java
import org.silkdecoder.SilkDecoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;

@RestController
public class SilkController {

    @PostMapping("/silk/to-mp3")
    public String toMp3(@RequestParam("file") MultipartFile file) throws Exception {
        Path silk = Files.createTempFile("upload-", ".silk");
        Path mp3 = Files.createTempFile("output-", ".mp3");
        try {
            file.transferTo(silk.toFile());
            boolean ok = SilkDecoder.decodeToMp3(silk.toString(), mp3.toString(), 24000, 128);
            if (!ok) {
                throw new IllegalStateException("silk 解码失败，请检查文件是否为微信/QQ silk 格式");
            }
            return mp3.toString();
        } finally {
            Files.deleteIfExists(silk);
        }
    }
}
```

若选择把 so 放到 jar 外部，也可以启动时指定：

```bash
java -Djava.library.path=/opt/silkdecoder -jar app.jar
```

## 注意事项

- `SilkDecoder` 的方法返回 `boolean`，native 内部的详细错误码目前不会传到 Java 层。
- 解码状态在每次 native 调用中独立创建，并发调用安全；但同一路径作为输出时仍需业务侧自行避免冲突。
- 默认日志开启，若不需要可给 CMake 增加 `-DDEBUG=0` 重新编译。
- 源码包含 Silk SDK（BSD 风格，含专利免责声明）与 LAME 3.100（LGPL/GPL），`jni-headers/jni.h` 来自 OpenJDK 17（GPLv2 + Classpath Exception），商用分发前请做许可证合规审查。
