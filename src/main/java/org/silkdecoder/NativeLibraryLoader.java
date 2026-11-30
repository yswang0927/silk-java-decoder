package org.silkdecoder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/**
 * 加载 libsilk_decoder.so / libsilk_decoder.dylib / silk_decoder.dll。
 *
 * <p>加载顺序：</p>
 * <ol>
 *     <li>{@code System.loadLibrary(libraryName)}（可通过 {@code -Djava.library.path} 指定目录）；</li>
 *     <li>从 classpath 的 {@code /native/<平台>/} 目录解压到临时目录后加载。</li>
 * </ol>
 *
 * <p>这样在 Spring Boot 里既可以把 so 放在运行目录并用 java.library.path 指定，
 * 也可以直接打包进 jar 的 resources。</p>
 */
public final class NativeLibraryLoader {

    private static volatile boolean loaded;

    private NativeLibraryLoader() {
    }

    /** 线程安全地加载 native 库，重复调用不会重复加载。 */
    public static synchronized void load(String libraryName) {
        if (loaded) {
            return;
        }

        try {
            System.loadLibrary(libraryName);
            loaded = true;
            return;
        } catch (UnsatisfiedLinkError ignored) {
            // 继续尝试从 classpath 资源加载
        }

        String resource = resolveResource(libraryName);
        try (InputStream in = NativeLibraryLoader.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new UnsatisfiedLinkError(
                        "找不到 native 库：请先尝试 System.loadLibrary(\"" + libraryName + "\")，"
                                + "或在 classpath 中放置 " + resource + "，或设置 -Djava.library.path");
            }

            String fileName = resource.substring(resource.lastIndexOf('/') + 1);
            Path dir = Files.createTempDirectory("silkdecoder-");
            Path lib = dir.resolve(fileName);
            Files.copy(in, lib, StandardCopyOption.REPLACE_EXISTING);
            lib.toFile().deleteOnExit();
            dir.toFile().deleteOnExit();

            System.load(lib.toAbsolutePath().toString());
            loaded = true;
        } catch (IOException e) {
            throw new UnsatisfiedLinkError("解压 native 库失败: " + e.getMessage());
        }
    }

    private static String resolveResource(String libraryName) {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String arch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);

        if ("amd64".equals(arch) || "x86_64".equals(arch)) {
            arch = "x86_64";
        } else if ("aarch64".equals(arch) || "arm64".equals(arch)) {
            arch = "aarch64";
        }

        String platform;
        String fileName;
        if (os.contains("win")) {
            platform = "windows-" + arch;
            fileName = libraryName + ".dll";
        } else if (os.contains("mac") || os.contains("darwin")) {
            platform = "darwin-" + arch;
            fileName = "lib" + libraryName + ".dylib";
        } else if (os.contains("linux")) {
            platform = "linux-" + arch;
            fileName = "lib" + libraryName + ".so";
        } else {
            throw new UnsatisfiedLinkError("不支持的操作系统: " + os + " / " + arch);
        }

        return "/native/" + platform + "/" + fileName;
    }
}
