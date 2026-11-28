package struktur;

/**
 * Struktur data STACK (LIFO: Last In First Out) berbasis array.
 * Dipakai untuk menyimpan riwayat aktivitas, sehingga aktivitas TERBARU berada di paling atas.
 *
 * Modul 7: Stack (push, pop, peek, isEmpty, isFull, ukuran).
 * Modul 1: array satu dimensi.
 * Modul 3: perulangan for dan while.
 * Modul 6: encapsulation (atribut private).
 */
public class StackAktivitas {

    private final String[] data;
    private int top;
    private final int capacity;

    public StackAktivitas(int size) {
        data = new String[size];
        capacity = size;
        top = -1;               // -1 berarti stack masih kosong
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == capacity - 1;
    }

    public int size() {
        return top + 1;
    }

    // Push: menambah data di posisi paling atas
    public void push(String nilai) {
        if (isFull()) {
            buangDasar();       // jika penuh, entri paling lama dibuang agar riwayat tetap berjalan
        }
        data[++top] = nilai;
    }

    // Pop: mengambil sekaligus menghapus data paling atas
    public String pop() {
        if (isEmpty()) {
            return null;
        }
        String nilai = data[top];
        data[top] = null;
        top--;
        return nilai;
    }

    // Peek: hanya melihat data paling atas tanpa menghapus
    public String peek() {
        if (isEmpty()) {
            return null;
        }
        return data[top];
    }

    // Mengembalikan seluruh isi stack dengan urutan dari paling atas (terbaru) ke bawah
    public String[] toArray() {
        String[] hasil = new String[size()];
        int indeks = 0;
        for (int i = top; i >= 0; i--) {
            hasil[indeks] = data[i];
            indeks++;
        }
        return hasil;
    }

    // Mengosongkan stack dengan pop berulang
    public void clear() {
        while (!isEmpty()) {
            pop();
        }
    }

    // Menggeser seluruh isi ke kiri satu langkah sehingga entri paling lama (dasar stack) terbuang
    private void buangDasar() {
        for (int i = 1; i <= top; i++) {
            data[i - 1] = data[i];
        }
        data[top] = null;
        top--;
    }
}