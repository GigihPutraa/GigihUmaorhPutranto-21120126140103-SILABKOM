package struktur;

import model.Peminjaman;

/**
 * Struktur data QUEUE (FIFO: First In First Out) berbasis array melingkar (circular array).
 * Dipakai untuk antrian pengajuan peminjaman: yang mengajukan lebih dulu diproses lebih dulu.
 *
 * Modul 7: Queue (enqueue, dequeue, peek, isEmpty, isFull, front, rear, count).
 * Modul 1: array satu dimensi dengan elemen bertipe objek (UDT Peminjaman).
 */
public class QueuePeminjaman {

    private final Peminjaman[] data;
    private int front;
    private int rear;
    private int count;
    private final int capacity;

    public QueuePeminjaman(int size) {
        data = new Peminjaman[size];
        capacity = size;
        front = 0;
        rear = -1;
        count = 0;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public boolean isFull() {
        return count == capacity;
    }

    public int size() {
        return count;
    }

    // Enqueue: menambah data di belakang antrian. Mengembalikan false bila antrian penuh.
    public boolean enqueue(Peminjaman p) {
        if (isFull()) {
            return false;
        }
        rear = (rear + 1) % capacity;    // modulus membuat posisi kembali ke 0 setelah ujung array
        data[rear] = p;
        count++;
        return true;
    }

    // Dequeue: mengambil sekaligus menghapus data terdepan. Mengembalikan null bila kosong.
    public Peminjaman dequeue() {
        if (isEmpty()) {
            return null;
        }
        Peminjaman p = data[front];
        data[front] = null;
        front = (front + 1) % capacity;
        count--;
        return p;
    }

    // Peek: melihat data terdepan tanpa menghapus
    public Peminjaman peek() {
        if (isEmpty()) {
            return null;
        }
        return data[front];
    }

    // Mengembalikan isi antrian dari yang paling depan sampai paling belakang
    public Peminjaman[] toArray() {
        Peminjaman[] hasil = new Peminjaman[count];
        for (int i = 0; i < count; i++) {
            hasil[i] = data[(front + i) % capacity];
        }
        return hasil;
    }
}