import java.util.Comparator;
import java.util.Random;
import java.util.Scanner;

public class Main {

    private static final Scanner in = new Scanner(System.in);
    private static final Playlist playlist = new Playlist();
    private static final Random rnd = new Random();

    public static void main(String[] args) {
        loadSample();
        boolean running = true;
        while (running) {
            showMenu();
            switch (readInt("Pilih menu: ")) {
                case 1:  showPlaylist();        break;
                case 2:  addSong(false);        break;
                case 3:  addSong(true);         break;
                case 4:  removeSong();          break;
                case 5:  player();              break;
                case 6:  sortMenu();            break;
                case 7:  searchMenu();          break;
                case 8:  shuffle();             break;
                case 9:  benchmark();           break;
                case 10: dataMenu();            break;
                case 0:  running = false;       break;
                default: System.out.println("  Pilihan tidak valid.");
            }
        }
        System.out.println("Terima kasih!");
    }

    //  Menu utama
    private static void showMenu() {
        System.out.println();
        System.out.println("==========================================");
        System.out.println("   PLAYLIST MUSIK (Double Linked List)");
        System.out.println("==========================================");
        System.out.println(" 1. Tampilkan playlist");
        System.out.println(" 2. Tambah lagu di akhir");
        System.out.println(" 3. Tambah lagu di awal");
        System.out.println(" 4. Hapus lagu");
        System.out.println(" 5. Putar lagu (Next / Previous)");
        System.out.println(" 6. Urutkan playlist (Sorting)");
        System.out.println(" 7. Cari lagu (Searching)");
        System.out.println(" 8. Acak urutan (Shuffle)");
        System.out.println(" 9. Bandingkan semua algoritma sorting");
        System.out.println("10. Data: isi contoh / buat lagu acak / kosongkan");
        System.out.println(" 0. Keluar");
        System.out.println("------------------------------------------");
    }

    private static void showPlaylist() {
        System.out.println();
        playlist.print();
        System.out.println();
        playlist.printChain();
    }
    //  Tambah, hapus, putar
    private static void addSong(boolean atFront) {
        String title = readLine("Judul lagu : ");
        String artist = readLine("Artis      : ");
        int dur = readInt("Durasi (detik): ");
        if (title.isEmpty() || artist.isEmpty() || dur <= 0) {
            System.out.println("  Data tidak valid, lagu tidak ditambahkan.");
            return;
        }
        Song s = new Song(title, artist, dur);
        if (atFront) playlist.addFirst(s); else playlist.addLast(s);
        System.out.println("  Ditambahkan di " + (atFront ? "awal" : "akhir") + ": " + s);
    }

    private static void removeSong() {
        String title = readLine("Judul lagu yang dihapus: ");
        System.out.println(playlist.remove(title) ? "  Lagu dihapus." : "  Lagu tidak ditemukan.");
    }

    private static void player() {
        if (playlist.isEmpty()) { System.out.println("  Playlist kosong."); return; }
        System.out.println("  Perintah: [n] next   [p] previous   [q] kembali");
        while (true) {
            System.out.println("  Sedang diputar: " + playlist.nowPlaying());
            String cmd = readLine("  (n/p/q): ").toLowerCase();
            if (cmd.equals("n"))      playlist.next();
            else if (cmd.equals("p")) playlist.previous();
            else if (cmd.equals("q")) return;
        }
    }
    //  Sorting
    private static void sortMenu() {
        if (playlist.size() < 2) { System.out.println("  Minimal 2 lagu untuk diurutkan."); return; }

        System.out.println("  Pilih algoritma:");
        for (int i = 0; i < Playlist.ALGO_NAMES.length; i++) {
            System.out.printf("   %d. %-15s %s%n", i + 1, Playlist.ALGO_NAMES[i], Playlist.ALGO_BIGO[i]);
        }
        int algo = readInt("  Algoritma (1-5): ");
        if (algo < 1 || algo > 5) { System.out.println("  Pilihan tidak valid."); return; }

        Comparator<Song> c = askCriteria();
        if (c == null) return;

        System.out.println();
        System.out.println("  Sebelum:");
        playlist.printChain();

        long t0 = System.nanoTime();
        playlist.sort(algo, c);
        long us = (System.nanoTime() - t0) / 1000;

        System.out.println("  Sesudah:");
        playlist.printChain();
        System.out.println();
        playlist.print();
        System.out.println();
        System.out.printf("  %s selesai: %d perbandingan, %d operasi data, %d us%n",
                Playlist.ALGO_NAMES[algo - 1], playlist.getComparisons(), playlist.getOperations(), us);
    }

    /** Tanya kriteria dan arah pengurutan. Return null jika tidak valid. */
    private static Comparator<Song> askCriteria() {
        System.out.println("  Urutkan berdasarkan: 1. Judul   2. Artis   3. Durasi");
        int k = readInt("  Kriteria (1-3): ");
        Comparator<Song> c;
        switch (k) {
            case 1:  c = Song.BY_TITLE;    break;
            case 2:  c = Song.BY_ARTIST;   break;
            case 3:  c = Song.BY_DURATION; break;
            default: System.out.println("  Pilihan tidak valid."); return null;
        }
        int d = readInt("  Arah: 1. Naik (A-Z / pendek-panjang)   2. Turun : ");
        return (d == 2) ? c.reversed() : c;
    }
    //  Searching
    private static void searchMenu() {
        if (playlist.isEmpty()) { System.out.println("  Playlist kosong."); return; }
        System.out.println("  Pilih metode pencarian (berdasarkan judul):");
        System.out.println("   1. Sequential Search");
        System.out.println("   2. Sequential Search Dua Arah (memanfaatkan prev dan tail)");
        System.out.println("   3. Binary Search (playlist harus terurut A-Z berdasarkan judul)");
        int m = readInt("  Metode (1-3): ");
        if (m < 1 || m > 3) { System.out.println("  Pilihan tidak valid."); return; }

        if (m == 3 && !playlist.isSorted(Song.BY_TITLE)) {
            System.out.println("  Playlist belum terurut berdasarkan judul. Diurutkan dulu dengan Merge Sort...");
            playlist.sort(4, Song.BY_TITLE);
            playlist.printChain();
        }

        String key = readLine("  Judul yang dicari: ");
        int idx;
        String name;
        if (m == 1)      { idx = playlist.sequentialSearch(key);       name = "Sequential Search"; }
        else if (m == 2) { idx = playlist.sequentialSearchTwoWay(key); name = "Sequential Dua Arah"; }
        else             { idx = playlist.binarySearch(key);           name = "Binary Search"; }

        if (idx >= 0) System.out.println("  Ketemu di urutan ke-" + (idx + 1) + ": " + playlist.get(idx));
        else          System.out.println("  Lagu \"" + key + "\" tidak ditemukan.");
        System.out.println("  (" + name + ": " + playlist.getComparisons() + " perbandingan dari "
                + playlist.size() + " lagu)");
    }
    //  Shuffle dan benchmark
    private static void shuffle() {
        playlist.shuffle();
        System.out.println("  Urutan diacak.");
        showPlaylist();
    }

    private static void benchmark() {
        if (playlist.size() < 2) { System.out.println("  Minimal 2 lagu."); return; }
        Comparator<Song> c = askCriteria();
        if (c == null) return;

        System.out.println();
        System.out.println("  Data: " + playlist.size() + " lagu. Tiap algoritma memakai salinan data yang sama.");
        System.out.printf("  %-16s %-18s %12s %10s %10s%n",
                "Algoritma", "Kompleksitas", "Perbandingan", "Operasi", "Waktu(us)");
        System.out.println("  " + "-".repeat(70));
        for (int a = 1; a <= 5; a++) {
            Playlist copy = playlist.copy();
            long t0 = System.nanoTime();
            copy.sort(a, c);
            long us = (System.nanoTime() - t0) / 1000;
            System.out.printf("  %-16s %-18s %12d %10d %10d%n",
                    Playlist.ALGO_NAMES[a - 1], Playlist.ALGO_BIGO[a - 1],
                    copy.getComparisons(), copy.getOperations(), us);
        }
        System.out.println("  Tips: coba menu 10 -> buat 1000 lagu acak, lalu jalankan lagi.");
    }
    //  Data
    private static void dataMenu() {
        System.out.println("  1. Isi data contoh (12 lagu)");
        System.out.println("  2. Buat N lagu acak (untuk uji kecepatan)");
        System.out.println("  3. Kosongkan playlist");
        switch (readInt("  Pilih: ")) {
            case 1:
                playlist.clear();
                loadSample();
                System.out.println("  Data contoh dimuat.");
                break;
            case 2:
                int n = readInt("  Jumlah lagu (1-5000): ");
                if (n < 1 || n > 5000) { System.out.println("  Jumlah tidak valid."); return; }
                playlist.clear();
                for (int i = 0; i < n; i++) playlist.addLast(randomSong());
                System.out.println("  " + n + " lagu acak dibuat.");
                break;
            case 3:
                playlist.clear();
                System.out.println("  Playlist dikosongkan.");
                break;
            default:
                System.out.println("  Pilihan tidak valid.");
        }
    }

    private static void loadSample() {
        String[][] d = {
            {"Amnesia", "Algazali", "215"},
            {"Teh Hijau", "Tulus", "198"},
            {"Pupus Cintah Bertepuk Sebelah Tangan", "Dewa 19", "243"},
            {"Sempurna", "Andra & The Backbon", "187"},
            {"Jatuh Suka", "Tulus", "226"},
            {"Iqro", "Raim Laode", "205"},
            {"33x", "Perunggu", "251"},
            {"Laskar Pelangi", "Nidji", "192"},
            {"About You", "The 1975", "178"},
            {"Rumah ke Rumah", "Hindia", "234"},
            {"Where We Are", "One Direction", "201"},
            {"Penyangkalan", "for Revenge", "219"}
        };
        for (String[] r : d) playlist.addLast(new Song(r[0], r[1], Integer.parseInt(r[2])));
    }

    // Bahan untuk membuat lagu acak (menu 10 -> 2), dipakai untuk uji kecepatan sorting
    private static final String[] W1 = {"Teh", "Jatuh", "Rumah", "Pupus", "Laskar", "Cinta", "Hujan",
            "Langit", "Malam", "Senja", "Rindu", "Mimpi", "Bintang", "Hati", "Jalan"};
    private static final String[] W2 = {"Hijau", "Suka", "Sempurna", "Pelangi", "Biru", "You", "Penyangkalan",
            "Abadi", "Sepi", "Where we are", "Baru", "Gelap", "Indah", "Jauh", "Sunyi"};
    private static final String[] ARTISTS = {"Algazali", "Tulus", "Raim Laode", "The 1975",
            "Perunggu", "Nidji", "Hindia", "One Direction", "for Revenge", "Andra", "Dewa 19",};

    private static Song randomSong() {
        String title = W1[rnd.nextInt(W1.length)] + " " + W2[rnd.nextInt(W2.length)] + " " + (1 + rnd.nextInt(999));
        return new Song(title, ARTISTS[rnd.nextInt(ARTISTS.length)], 120 + rnd.nextInt(181));
    }

    // ------------------------------------------------------------------
    //  Input
    // ------------------------------------------------------------------
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    private static int readInt(String prompt) {
        String s = readLine(prompt);
        try { return Integer.parseInt(s); }
        catch (NumberFormatException e) { return -1; }
    }
}
