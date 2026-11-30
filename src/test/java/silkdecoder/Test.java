package silkdecoder;

import org.silkdecoder.SilkDecoder;

public class Test {
    public static void main(String[] args) {

        String src = "./src/test/resources/test2.silk";
        String dest = "./src/test/resources/test2.mp3";

        SilkDecoder.decodeToMp3(src, dest);

    }
}
