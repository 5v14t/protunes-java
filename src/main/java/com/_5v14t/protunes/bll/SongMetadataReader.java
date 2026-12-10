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

/**
 * Reads useful information that is stored inside supported song files.
 *
 * <p>At the moment it looks for embedded cover artwork and can ask the player
 * for a song's length. When artwork is absent or cannot be read, it returns
 * no image instead of preventing the song from being used.</p>
 */
public class SongMetadataReader {
    /**
     * Looks for embedded cover artwork in a song file.
     *
     * @param song the song whose file should be checked
     * @return the embedded artwork, or {@code null} when no readable artwork is available
     */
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

    /**
     * Checks whether the beginning of a file looks like artwork information
     * that this reader understands.
     *
     * @param header the first bytes read from the song file
     * @return {@code true} when the header can be read by this class; otherwise {@code false}
     */
    static private boolean isValidHeader(byte[] header) {
        return header.length == 10
                && header[0] == 'I'
                && header[1] == 'D'
                && header[2] == '3'
                && (header[3] == 3 || header[3] == 4)
                && (header[5] & 0xC0) == 0;
    }

    /**
     * Searches the song's stored information for the first usable cover image.
     *
     * @param metadata the information read from the song file
     * @param version the recognized format version for that information
     * @return the cover image when one is found, or {@code null} when none is available
     * @throws IOException when an image is found but cannot be read
     */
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

    /**
     * Reads one embedded artwork section and turns it into an image.
     *
     * @param data the stored song information containing the artwork
     * @param start the first position of the artwork section
     * @param end the position immediately after the artwork section
     * @return the decoded artwork, or {@code null} when the section has no usable image
     * @throws IOException when the image cannot be read
     */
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

    /**
     * Converts four stored size values into one ordinary number.
     *
     * @param bytes the values that describe a size
     * @param offset the position at which the size begins
     * @param bits the number of meaningful bits in each value
     * @return the size described by the four values
     */
    static private int readSize(byte[] bytes, int offset, int bits) {
        int size = 0;
        int mask = (1 << bits) - 1;

        for (int i = 0; i < 4; i++) {
            size = (size << bits) | (bytes[offset + i] & mask);
        }

        return size;
    }

    /**
     * Returns the playing length currently reported for a song file.
     *
     * @param song the song whose length should be requested
     * @return the duration reported for the song
     */
    static public Duration getSongDuration(Song song) {
        return PlayerManager.getMediaOf(song).getDuration();
    }
}
