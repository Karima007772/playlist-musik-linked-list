import java.util.Comparator;

/** Data satu lagu. Objek inilah yang disimpan di dalam setiap Node. */
public class Song {
    private final String title;
    private final String artist;
    private final int durationSec;

    // Comparator siap pakai untuk sorting (naik / ascending)
    public static final Comparator<Song> BY_TITLE =
            Comparator.comparing(Song::getTitle, String.CASE_INSENSITIVE_ORDER);
    public static final Comparator<Song> BY_ARTIST =
            Comparator.comparing(Song::getArtist, String.CASE_INSENSITIVE_ORDER);
    public static final Comparator<Song> BY_DURATION =
            Comparator.comparingInt(Song::getDurationSec);

    public Song(String title, String artist, int durationSec) {
        this.title = title;
        this.artist = artist;
        this.durationSec = durationSec;
    }

    public String getTitle()     { return title; }
    public String getArtist()    { return artist; }
    public int getDurationSec()  { return durationSec; }

    /** Format durasi menjadi m:ss, misalnya 215 detik -> 3:35 */
    public String durationText() {
        return (durationSec / 60) + ":" + String.format("%02d", durationSec % 60);
    }

    @Override
    public String toString() {
        return title + " - " + artist + " (" + durationText() + ")";
    }
}
