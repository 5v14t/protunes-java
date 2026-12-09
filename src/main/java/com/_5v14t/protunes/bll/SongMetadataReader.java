package com._5v14t.protunes.bll;

import com._5v14t.protunes.be.Song;
import javafx.scene.media.Media;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class SongMetadataReader {
    static public BufferedImage getImage(Song song) {
        File songFile = song.getFile();
        if (!songFile.exists()) return null;

        try (InputStream stream = Files.newInputStream(songFile.toPath())) {
            byte[] header = stream.readNBytes(10);

            if (!isValidHeader(header)) return null;

            int version = header[3];
            int tagSize = readSize(header, 6, 7);

            byte[] metadata = stream.readNBytes(tagSize);

            return findImage(metadata, version);

        } catch (IOException e) {
            return null;
        }
    }

    static private boolean isValidHeader(byte[] header) {
        return header.length == 10
                && header[0] == 'I'
                && header[1] == 'D'
                && header[2] == '3'
                && (header[3] == 3 || header[3] == 4)
                && (header[5] & 0xC0) == 0;
    }

    static private BufferedImage findImage(byte[] metadata, int version)
            throws IOException {

        int offset = 0;

        while (offset + 10 <= metadata.length) {
            String frameId = new String(
                    metadata, offset, 4, StandardCharsets.US_ASCII
            );

            int frameSize = readSize(
                    metadata, offset + 4, version == 4 ? 7 : 8
            );

            int start = offset + 10;

            if (frameSize <= 0 ||
                    frameSize > metadata.length - start) break;

            int end = start + frameSize;

            if (frameId.equals("APIC")) {
                int flags = metadata[offset + 9];

                if ((flags & (version == 4 ? 0x4F : 0xE0)) == 0) {
                    return extractImage(metadata, start, end);
                }
            }

            offset = end;
        }

        return null;
    }

    static private BufferedImage extractImage(byte[] data, int start, int end)
            throws IOException {

        int position = start;
        int encoding = data[position++];

        // Skip MIME type
        while (position < end && data[position] != 0) {
            position++;
        }

        // Skip MIME terminator and picture type
        position += 2;

        // Skip description
        int step = encoding == 1 || encoding == 2 ? 2 : 1;

        while (position + step <= end) {
            boolean terminated = data[position] == 0 &&
                    (step == 1 || data[position + 1] == 0);

            position += step;

            if (terminated) break;
        }

        if (position >= end) return null;

        return ImageIO.read(new ByteArrayInputStream(
                data, position, end - position
        ));
    }

    static private int readSize(byte[] bytes, int offset, int bits) {
        int size = 0;
        int mask = (1 << bits) - 1;

        for (int i = 0; i < 4; i++) {
            size = (size << bits) | (bytes[offset + i] & mask);
        }

        return size;
    }

    static public Duration getSongDuration(Song song) {
        return PlayerManager.getMediaOf(song).getDuration();
    }
}
