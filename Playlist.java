import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Playlist {

    /** Satu simpul pada double linked list. */
    static class Node {
        Song data;
        Node prev, next;
        Node(Song data) { this.data = data; }
    }

    public static final String[] ALGO_NAMES = {
        "Bubble Sort", "Selection Sort", "Insertion Sort", "Merge Sort", "Quick Sort"
    };
    public static final String[] ALGO_BIGO = {
        "O(n^2)", "O(n^2)", "O(n^2)", "O(n log n)", "O(n log n) rata2"
    };

    private Node head, tail, current;
    private int size;

    private long comparisons;   // jumlah perbandingan
    private long operations;    // jumlah tukar / geser / sambung node

    //  Operasi dasar linked list
    public int size()          { return size; }
    public boolean isEmpty()   { return size == 0; }
    public long getComparisons() { return comparisons; }
    public long getOperations()  { return operations; }

    public void addLast(Song s) {
        Node n = new Node(s);
        if (head == null) {
            head = tail = current = n;
        } else {
            tail.next = n;
            n.prev = tail;
            tail = n;
        }
        size++;
    }

    public void addFirst(Song s) {
        Node n = new Node(s);
        if (head == null) {
            head = tail = current = n;
        } else {
            n.next = head;
            head.prev = n;
            head = n;
        }
        size++;
    }

    /** Hapus lagu pertama yang judulnya cocok. Return true jika berhasil. */
    public boolean remove(String title) {
        for (Node cur = head; cur != null; cur = cur.next) {
            if (cur.data.getTitle().equalsIgnoreCase(title)) {
                unlink(cur);
                return true;
            }
        }
        return false;
    }

    private void unlink(Node n) {
        if (n == current) current = (n.next != null) ? n.next : n.prev;
        if (n.prev != null) n.prev.next = n.next; else head = n.next;
        if (n.next != null) n.next.prev = n.prev; else tail = n.prev;
        size--;
        if (size == 0) current = null;
    }

    public void clear() {
        head = tail = current = null;
        size = 0;
    }

    public List<Song> toList() {
        List<Song> list = new ArrayList<>();
        for (Node cur = head; cur != null; cur = cur.next) list.add(cur.data);
        return list;
    }

    public Playlist copy() {
        Playlist p = new Playlist();
        for (Song s : toList()) p.addLast(s);
        return p;
    }

    //  Pemutar: next / previous (memanfaatkan pointer prev dan next)
    public Song nowPlaying() { return current == null ? null : current.data; }

    public Song next() {
        if (current == null) return null;
        current = (current.next != null) ? current.next : head;   // habis -> balik ke awal
        return current.data;
    }

    public Song previous() {
        if (current == null) return null;
        current = (current.prev != null) ? current.prev : tail;   // di awal -> loncat ke akhir
        return current.data;
    }

    //  Tampilan
    public void print() {
        if (isEmpty()) {
            System.out.println("  (playlist kosong)");
            return;
        }
        System.out.printf("  %-3s %-4s %-26s %-18s %s%n", "", "No", "Judul", "Artis", "Durasi");
        System.out.println("  " + "-".repeat(62));
        int i = 1;
        for (Node cur = head; cur != null; cur = cur.next, i++) {
            String mark = (cur == current) ? ">>>" : "";
            System.out.printf("  %-3s %-4d %-26s %-18s %s%n", mark, i,
                    cut(cur.data.getTitle(), 26), cut(cur.data.getArtist(), 18),
                    cur.data.durationText());
        }
        System.out.println("  Total: " + size + " lagu   (>>> = sedang diputar)");
    }

    /** Gambar rantai node, contoh: null <- [A] <-> [B] <-> [C] -> null */
    public void printChain() {
        if (isEmpty()) return;
        StringBuilder sb = new StringBuilder("  null <- ");
        List<Song> l = toList();
        int n = l.size();
        for (int i = 0; i < n; i++) {
            if (n > 8 && i == 4) { sb.append("... <-> "); i = n - 3; }
            sb.append("[").append(cut(l.get(i).getTitle(), 14)).append("]");
            if (i < n - 1) sb.append(" <-> ");
        }
        sb.append(" -> null");
        System.out.println(sb);
    }

    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "~";
    }

    //  Utilitas internal untuk sorting
    private int cmp(Song a, Song b, Comparator<Song> c) {
        comparisons++;
        return c.compare(a, b);
    }

    private void swapData(Node a, Node b) {
        if (a == b) return;
        Song t = a.data; a.data = b.data; b.data = t;
        operations++;
    }

    private Song savedCurrent;

    private void beforeSort() {
        comparisons = 0;
        operations = 0;
        savedCurrent = (current == null) ? null : current.data;
    }

    /** Setelah data berpindah, arahkan current ke lagu yang tadi sedang diputar. */
    private void afterSort() {
        if (savedCurrent == null) return;
        for (Node n = head; n != null; n = n.next) {
            if (n.data == savedCurrent) { current = n; return; }
        }
    }

    public boolean isSorted(Comparator<Song> c) {
        for (Node cur = head; cur != null && cur.next != null; cur = cur.next) {
            if (c.compare(cur.data, cur.next.data) > 0) return false;
        }
        return true;
    }

    /** Pintu masuk: pilih algoritma 1..5 (lihat ALGO_NAMES). */
    public void sort(int algo, Comparator<Song> c) {
        beforeSort();
        switch (algo) {
            case 1: bubbleSort(c);    break;
            case 2: selectionSort(c); break;
            case 3: insertionSort(c); break;
            case 4: mergeSort(c);     break;
            case 5: quickSort(c);     break;
            default: throw new IllegalArgumentException("Algoritma tidak dikenal");
        }
        afterSort();
    }

    //  1. Bubble Sort
    private void bubbleSort(Comparator<Song> c) {
        if (head == null) return;
        boolean swapped;
        Node end = null;
        do {
            swapped = false;
            Node cur = head;
            while (cur.next != end) {
                if (cmp(cur.data, cur.next.data, c) > 0) {
                    swapData(cur, cur.next);
                    swapped = true;
                }
                cur = cur.next;
            }
            end = cur;
        } while (swapped);
    }

    //  2. Selection Sort
    private void selectionSort(Comparator<Song> c) {
        for (Node i = head; i != null; i = i.next) {
            Node min = i;
            for (Node j = i.next; j != null; j = j.next) {
                if (cmp(j.data, min.data, c) < 0) min = j;
            }
            if (min != i) swapData(i, min);
        }
    }

    //  3. Insertion Sort (versi Double Linked List: mundur lewat prev)
    private void insertionSort(Comparator<Song> c) {
        if (head == null) return;
        for (Node cur = head.next; cur != null; cur = cur.next) {
            Song key = cur.data;
            Node j = cur.prev;
            while (j != null && cmp(j.data, key, c) > 0) {
                j.next.data = j.data;       // geser ke kanan
                operations++;
                j = j.prev;
            }
            if (j == null) head.data = key;
            else j.next.data = key;
        }
    }

    //  4. Merge Sort (bagi dua dengan slow-fast, lalu gabung)
    private void mergeSort(Comparator<Song> c) {
        head = mergeSort(head, c);
        fixLinks();   // merge hanya mengatur next, jadi prev dan tail dibenahi di sini
    }

    private Node mergeSort(Node h, Comparator<Song> c) {
        if (h == null || h.next == null) return h;
        Node mid = getMiddle(h);
        Node right = mid.next;
        mid.next = null;                 // putus menjadi 2 list
        Node left = mergeSort(h, c);
        right = mergeSort(right, c);
        return merge(left, right, c);
    }

    private Node getMiddle(Node h) {
        Node slow = h, fast = h.next;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }

    private Node merge(Node a, Node b, Comparator<Song> c) {
        Node dummy = new Node(null);
        Node tailM = dummy;
        while (a != null && b != null) {
            if (cmp(a.data, b.data, c) <= 0) { tailM.next = a; a = a.next; }
            else                             { tailM.next = b; b = b.next; }
            tailM = tailM.next;
            operations++;
        }
        tailM.next = (a != null) ? a : b;
        return dummy.next;
    }

    /** Pasang ulang semua pointer prev dan perbarui tail. */
    private void fixLinks() {
        Node prev = null;
        for (Node n = head; n != null; n = n.next) {
            n.prev = prev;
            prev = n;
        }
        tail = prev;
    }

    //  5. Quick Sort (versi Double Linked List, partisi Lomuto)
    private void quickSort(Comparator<Song> c) {
        quickSort(head, tail, c);
    }

    private void quickSort(Node low, Node high, Comparator<Song> c) {
        if (high != null && low != high && low != high.next) {
            Node p = partition(low, high, c);
            quickSort(low, p.prev, c);
            quickSort(p.next, high, c);
        }
    }

    private Node partition(Node low, Node high, Comparator<Song> c) {
        Song pivot = high.data;
        Node i = low.prev;
        for (Node j = low; j != high; j = j.next) {
            if (cmp(j.data, pivot, c) <= 0) {
                i = (i == null) ? low : i.next;
                swapData(i, j);
            }
        }
        i = (i == null) ? low : i.next;
        swapData(i, high);
        return i;
    }

    //  SEARCHING (berdasarkan judul, tidak membedakan huruf besar/kecil)
    //  Mengembalikan nomor urut (mulai 0), atau -1 jika tidak ketemu.
    private boolean sameTitle(Song s, String key) {
        comparisons++;
        return s.getTitle().equalsIgnoreCase(key);
    }

    /** Sequential search: periksa node satu per satu dari head. */
    public int sequentialSearch(String key) {
        comparisons = 0;
        Node cur = head;
        int index = 0;
        while (cur != null) {
            if (sameTitle(cur.data, key)) return index;
            cur = cur.next;
            index++;
        }
        return -1;
    }

    /** Sequential search dua arah: dari head ke kanan dan dari tail ke kiri sekaligus. */
    public int sequentialSearchTwoWay(String key) {
        comparisons = 0;
        Node kiri = head, kanan = tail;
        int ik = 0, ir = size - 1;
        while (kiri != null && kanan != null) {
            if (sameTitle(kiri.data, key))  return ik;
            if (sameTitle(kanan.data, key)) return ir;
            if (kiri == kanan || kiri.next == kanan) break;
            kiri = kiri.next;  ik++;
            kanan = kanan.prev; ir--;
        }
        return -1;
    }

    /** Binary search: WAJIB dipanggil saat playlist sudah terurut A-Z berdasarkan judul. */
    public int binarySearch(String key) {
        comparisons = 0;
        Node start = head, end = null;
        while (start != end) {
            Node mid = middle(start, end);
            comparisons++;
            int r = String.CASE_INSENSITIVE_ORDER.compare(mid.data.getTitle(), key);
            if (r == 0) return indexOf(mid);
            else if (r < 0) start = mid.next;
            else end = mid;
        }
        return -1;
    }

    private Node middle(Node start, Node end) {
        Node slow = start, fast = start;
        while (fast != end && fast.next != end) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }

    private int indexOf(Node target) {
        int i = 0;
        for (Node cur = head; cur != null; cur = cur.next, i++) {
            if (cur == target) return i;
        }
        return -1;
    }

    public Song get(int index) {
        Node cur = head;
        for (int i = 0; i < index && cur != null; i++) cur = cur.next;
        return cur == null ? null : cur.data;
    }

    //  Acak urutan (untuk demo: acak dulu, lalu urutkan)
    public void shuffle() {
        Song saved = (current == null) ? null : current.data;
        List<Song> list = toList();
        Collections.shuffle(list);
        Node n = head;
        for (Song s : list) { n.data = s; n = n.next; }
        savedCurrent = saved;
        afterSort();
    }
}
