package org.silkdecoder;

/**
 * JNI 声明层。
 *
 * <p>注意：类名、方法名、参数类型必须与 C++ 中的
 * {@code Java_xyz_xxin_silkdecoder_DecodeNative_*} 符号保持一致，
 * 修改本类包名或方法签名会导致找不到 native 方法。</p>
 */
public final class DecodeNative {

    static {
        NativeLibraryLoader.load("silk_decoder");
    }

    private DecodeNative() {
    }

    /**
     * silk 转 pcm，支持微信、QQ 语音格式。
     *
     * @param silkFilePath silk 文件路径
     * @param pcmFilePath  输出的 pcm 文件路径
     * @param sampleRate   采样率，有效值：8000/12000/16000/24000/32000/44100/48000
     * @return true 表示成功
     */
    protected static native boolean silk2pcm(String silkFilePath, String pcmFilePath, int sampleRate);

    /**
     * silk 转 wav，支持微信、QQ 语音格式。
     *
     * @param silkFilePath silk 文件路径
     * @param pcmFilePath  中间 pcm 文件路径
     * @param wavFilePath  输出的 wav 文件路径
     * @param sampleRate   采样率，有效值：8000/12000/16000/24000/32000/44100/48000
     * @return true 表示成功
     */
    protected static native boolean silk2wav(String silkFilePath, String pcmFilePath, String wavFilePath, int sampleRate);

    /**
     * silk 转 mp3，支持微信、QQ 语音格式。
     *
     * @param silkFilePath silk 文件路径
     * @param pcmFilePath  中间 pcm 文件路径
     * @param mp3FilePath  输出的 mp3 文件路径
     * @param sampleRate   采样率，有效值：8000/12000/16000/24000/32000/44100/48000
     * @param bitrate      比特率，通常取 64/128/192
     * @return true 表示成功
     */
    protected static native boolean silk2mp3(String silkFilePath, String pcmFilePath, String mp3FilePath,
                                             int sampleRate, int bitrate);
}
