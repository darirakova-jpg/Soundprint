package model;

import java.util.List;

public class Song {

    private String songId;
    private String title;
    private String artist;
    private List<String> genres;
    private int durationMs;

    public Song(String songId, String title, String artist,
                List<String> genres, int durationMs) {

        this.songId = songId;
        this.title = title;
        this.artist = artist;
        this.genres = List.copyOf(genres);
        this.durationMs = durationMs;
    }

    public String getSongId() {
        return songId;
    }

    public String getTitle() {
        return title;
    }

    public String getArtist() {
        return artist;
    }

    public List<String> getGenres() {
        return genres;
    }

    public int getDurationMs() {
        return durationMs;
    }
}