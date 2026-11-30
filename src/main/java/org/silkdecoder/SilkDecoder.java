package org.silkdecoder;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;

/**
 * Silk 解码对外 API，与原 Android 库保持相同的公开方法签名。
 *
 * <p>采样率有效值：8000、12000、16000、24000、32000、44100、48000；
 * MP3 比特率通常取 64、128、192。</p>
 */
public final class SilkDecoder {

    private SilkDecoder() {
    }

    /** 将 silk 解码为 mp3，默认 24000 Hz / 128 kbps。 */
    public static boolean decodeToMp3(String silkFilePath, String mp3FilePath) {
        return decodeToMp3(silkFilePath, mp3FilePath, 24000, 128);
    }

    /** 将 silk 解码为 mp3。 */
    public static boolean decodeToMp3(String silkFilePath, String mp3FilePath, int sampleRate, int bitrate) {
        if (!isReadableSilk(silkFilePath) || isBlank(mp3FilePath)) {
            return false;
        }

        String tempPcmPath = createTempPcmPath();
        try {
            return DecodeNative.silk2mp3(silkFilePath, tempPcmPath, mp3FilePath, sampleRate, bitrate);
        } finally {
            deleteQuietly(tempPcmPath);
        }
    }

    /** 将 silk 解码为 wav，默认 24000 Hz。 */
    public static boolean decodeToWav(String silkFilePath, String wavFilePath) {
        return decodeToWav(silkFilePath, wavFilePath, 24000);
    }

    /** 将 silk 解码为 wav。 */
    public static boolean decodeToWav(String silkFilePath, String wavFilePath, int sampleRate) {
        if (!isReadableSilk(silkFilePath) || isBlank(wavFilePath)) {
            return false;
        }

        String tempPcmPath = createTempPcmPath();
        try {
            return DecodeNative.silk2wav(silkFilePath, tempPcmPath, wavFilePath, sampleRate);
        } finally {
            deleteQuietly(tempPcmPath);
        }
    }

    /** 将 silk 解码为 pcm，默认 24000 Hz。 */
    public static boolean decodeToPcm(String silkFilePath, String pcmFilePath) {
        return decodeToPcm(silkFilePath, pcmFilePath, 24000);
    }

    /** 将 silk 解码为 pcm。 */
    public static boolean decodeToPcm(String silkFilePath, String pcmFilePath, int sampleRate) {
        if (!isReadableSilk(silkFilePath) || isBlank(pcmFilePath)) {
            return false;
        }

        return DecodeNative.silk2pcm(silkFilePath, pcmFilePath, sampleRate);
    }

    private static boolean isReadableSilk(String silkFilePath) {
        if (isBlank(silkFilePath)) {
            return false;
        }
        File silkFile = new File(silkFilePath);
        return silkFile.exists() && !silkFile.isDirectory() && silkFile.canRead();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * 使用系统临时目录生成唯一文件名，避免原实现中
     * {@code silkFilePath + "__decode_temp.pcm"} 在并发/同名场景下的冲突。
     */
    private static String createTempPcmPath() {
        try {
            return Files.createTempFile("silk-decode-", ".pcm").toString();
        } catch (IOException e) {
            throw new UncheckedIOException("无法创建临时 PCM 文件", e);
        }
    }

    private static void deleteQuietly(String path) {
        try {
            Files.deleteIfExists(new File(path).toPath());
        } catch (IOException ignored) {
            // 清理失败不应影响转换结果
        }
    }
}
