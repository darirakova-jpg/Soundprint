package model;

import java.time.LocalDateTime;

public class ListeningEvent {

    private Song song;
    private LocalDateTime playedAt;

    public ListeningEvent(Song song, LocalDateTime playedAt) {
        this.song = song;
        this.playedAt = playedAt;
    }

    public Song getSong() {
        return song;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }
}