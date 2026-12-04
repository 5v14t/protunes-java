package com._5v14t.protunes.be;

import javafx.scene.media.Media;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Song {
    private String title;
    private String artist;
    private String genre;
    private File file;
    private BufferedImage artwork;
    private int id;
    private Media media;
    private Duration duration = Duration.UNKNOWN;



    // Constructor
    // Constructor: loading from the DATABASE
    public Song(int id, String title, String artist, String genre, File file, int durationSeconds) {
        this.id = id;
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.file = file;
        this.artwork = getImage(file);
        this.duration = Duration.seconds(durationSeconds);
    }

    // Constructor: NEW songs made in the program
    public Song(String title, String artist, String genre, File file) {
        this.title = title;
        this.artist = artist;
        this.genre = genre;
        this.file = file;
        this.media = new Media(file.toURI().toString());
        this.artwork = getImage(file);
        // duration stays UNKNOWN until the media is ready (see below)
    }


    // Getters
    public String getTitle() {return title;}
    public String getArtist() {return artist;}
    public String getGenre() {return genre;}

    public void getFile(Path path) {
        this.file = new File(path.toFile().getPath());
        this.media = null;
    }
    public File getFile() {return file;}

    public BufferedImage getArtwork() {return artwork;}
    public Duration getDuration() { return duration; }
    public int getId(){return id;}

    public Media getMedia() {// Songs loaded from the database have no Media yet, so create it when first needed
        if (media == null && file != null) {
            media = new Media(file.toURI().toString());
        }
        return media;}

    // Used when saving to the database
    public int getDurationSeconds() {
        return duration == null || duration.isUnknown() ? 0 : (int) duration.toSeconds();
    }

    // Setters
    public void setTitle(String title) {this.title = title;}
    public void setArtist(String artist) {this.artist = artist;}
    public void setGenre(String genre) {this.genre = genre;}
    public void setFile(Path path) {this.file = new File(path.toString());}
    public void setArtwork(BufferedImage artwork) {this.artwork = artwork;}
    public void setDuration(Duration duration) { this.duration = duration; }

    // Other
    @Override
    public String toString() {
        return title + " - " + artist;
    }

    public String getFormattedDuration() {
        int total = getDurationSeconds();
        return String.format("%d:%02d", total / 60, total % 60);
    }

    private BufferedImage getImage(File songFile) {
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

    private boolean isValidHeader(byte[] header) {
        return header.length == 10
                && header[0] == 'I'
                && header[1] == 'D'
                && header[2] == '3'
                && (header[3] == 3 || header[3] == 4)
                && (header[5] & 0xC0) == 0;
    }

    private BufferedImage findImage(byte[] metadata, int version)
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

    private BufferedImage extractImage(byte[] data, int start, int end)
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

    private int readSize(byte[] bytes, int offset, int bits) {
        int size = 0;
        int mask = (1 << bits) - 1;

        for (int i = 0; i < 4; i++) {
            size = (size << bits) | (bytes[offset + i] & mask);
        }

        return size;
    }
}
