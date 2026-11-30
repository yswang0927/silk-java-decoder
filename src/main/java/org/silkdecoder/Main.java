package org.silkdecoder;

import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        // (String silkFilePath, String mp3FilePath, int sampleRate, int bitrate)
        if (args == null || args.length < 2) {
            System.out.println("Usage: \n    java -jar silkdecoder.jar <input.silk> <output.mp3|wav> [sampleRate(Default:24000)] [bitrate(Default:128)]");
            System.out.println("Example: \n    java -jar silkdecoder.jar /path/input.silk /path/output.mp3" +
                    "\n    java -jar silkdecoder.jar /path/input.silk /path/output.mp3 16000 128" +
                    "\n    java -jar silkdecoder.jar /path/input.silk /path/output.wav" +
                    "\n    java -jar silkdecoder.jar /path/input.silk /path/output.wav 16000"
            );
            return;
        }

        int sampleRate = 24000;
        int bitrate = 128;

        String inputFilePath = args[0];
        String outputFilePath = args[1];

        if (args.length > 2) {
            try {
                sampleRate = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid sample rate: " + args[2]);
                return;
            }
        }

        if (args.length > 3) {
            try {
                bitrate = Integer.parseInt(args[3]);
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid bitrate: " + args[3]);
                return;
            }
        }

        // sampleRate有效值： 8000、12000、16000、24000、32000、44100、48000
        if (sampleRate != 8000
                && sampleRate != 12000
                && sampleRate != 16000
                && sampleRate != 24000
                && sampleRate != 32000
                && sampleRate != 44100
                && sampleRate != 48000) {
            System.out.println("Error: Invalid sample rate: " + sampleRate + ", valid values: 8000, 12000, 16000, 24000, 32000, 44100, 48000");
            return;
        }

        // bitrate有效值：64、128、192
        if (bitrate != 64 && bitrate != 128 && bitrate != 192) {
            System.out.println("Error: Invalid bitrate: " + bitrate + ", valid values: 64, 128, 192");
            return;
        }


        boolean ok = false;

        if (outputFilePath.toLowerCase(Locale.ENGLISH).endsWith(".mp3")) {
            ok = SilkDecoder.decodeToMp3(inputFilePath, outputFilePath, sampleRate, bitrate);
        }
        else if (outputFilePath.toLowerCase(Locale.ENGLISH).endsWith(".wav")) {
            ok = SilkDecoder.decodeToWav(inputFilePath, outputFilePath, sampleRate);
        }

        System.out.println(">> Decoding " + inputFilePath + " to " + outputFilePath + ": " + (ok ? "succeeded" : "failed"));
    }
}
