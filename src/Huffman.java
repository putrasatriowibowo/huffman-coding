import java.util.Scanner;

/*  class node digunakan untuk:
    leaf node = karakter unik
    internal node = penjumlahan frequency left node dan right node
*/
class Node {
  int freq;         // jumlah kemunculan karakter
  char character;   // karakter node
  int index;        // posisi urutan di array
  Node left, right; // node anak kiri dan kanan

  // constructor untuk leaf node
  Node(char character, int freq, int index) {
    this.character = character;
    this.freq = freq;
    this.index = index;
    this.left = null;   // leaf node tidak memiliki anak (left, right)
    this.right = null;
  }

  // constructor untuk internal node
  Node(Node l, Node r) {
    this.character = '\0';                                // node internal tidak memiliki karakter
    this.freq = l.freq + r.freq;                          // jumlah frequency anak
    this.index = (l.index < r.index) ? l.index : r.index; // urutan terkecil dari anaknya
    this.left = l;
    this.right = r;
  }
}

public class Huffman {

  public static void main(String[] args) {
    // mendapatkan input user yang akan di encode dengan huffman coding
    Scanner scanner = new Scanner(System.in);
    System.out.print("Masukkan kalimat: ");
    String input = scanner.nextLine();
    if (input.isEmpty()) return;

    // --- MENCARI KARAKTER UNIK DAN FREQUENCY ---
    char[] tempChars = new char[input.length()];  // membuat array character sementara
    int[] tempFreqs = new int[input.length()];    // membuat array frequency sementara
    int unikCount = 0;                            // jumlah karakter unik

    for (int i = 0; i < input.length(); i++) {
      char currentChar = input.charAt(i); // karakter saat ini
      boolean sudahAda = false;           // status sudah ada di dalam tempChars

      // cek apakah karakter sudah ada dalam tempChars
      for (int j = 0; j < unikCount; j++) {
        if (tempChars[j] == currentChar) {  // kalau sudah ada
          tempFreqs[j]++; // tambah frequency karakter tersebut
          sudahAda = true; // ubah status sudahAda menjadi true
          break;
        }
      }

      // jika belum ada, tambahkan sebagai karakter baru
      if (!sudahAda) {
        tempChars[unikCount] = currentChar;
        tempFreqs[unikCount] = 1;
        unikCount++;
      }
    }

    // Pindahkan ke array dengan ukuran yang pas
    Node[] nodeArray = new Node[unikCount];
    for (int i = 0; i < unikCount; i++) {
      nodeArray[i] = new Node(tempChars[i], tempFreqs[i], i); // buat node leaf setiap karakter unik
    }

    System.out.println("\n--- Tabel Frekuensi ---");
    for (int i = 0; i < unikCount; i++) {
      System.out.println("'" + tempChars[i] + "' muncul " + tempFreqs[i] + " kali");
    }

    // --- MEMBANGUN POHON HUFFMAN ---

    int nodesAktif = unikCount;
    while (nodesAktif > 1) {
      int m1 = cariTerkecil(nodeArray);   // ambil index node dengan frequency terkecil dalam nodeArray
      Node node1 = nodeArray[m1];         // ambil node tersebut
      nodeArray[m1] = null;               // buat index node dengan frequency terkecil dalam nodeArray menjadi null

      int m2 = cariTerkecil(nodeArray); // ambil index node dengan frequency terkecil dalam nodeArray
      Node node2 = nodeArray[m2];       // ambil node tersebut

      Node gabungan = new Node(node1, node2); // buat node baru dengan anak left = n1 dan right = n2
      nodeArray[m2] = gabungan;               // menaruh node gabungan ke dalam nodeArray index terkecil kedua (m2)
      nodesAktif--;                           // mengurangi nodesAktif karena 2 node sudah dijadikan 1 node
    }                                         // ulangi hingga nodesAktif = 1, yaitu tersisa 1 node (root)

    // mencari anggota nodeArray yang tidak null, yaitu anggota terakhir/teratas atau root
    Node root = null;
    for (Node n : nodeArray) {
      if (n != null) {
        root = n;
        break;
      }
    }

    // --- TAMPILKAN HASIL ---
    System.out.println("\n--- Kode Huffman ---");
    String[] hasilKode = new String[256]; // array penyimpan kode berdasarkan kode ASCII
    simpanKode(root, "", hasilKode); // menyimpan kode biner dari pohon yang sudah dibuat ke array hasilKode

    // cetak daftar kode yang ditemukan
    for (int i = 0; i < unikCount; i++) {
      char c = tempChars[i];
      System.out.println("'" + c + "': " + hasilKode[(int)c]);
    }

    System.out.println("\n--- Hasil Encode Kalimat ---");
    for (int i = 0; i < input.length(); i++) {
      System.out.print(hasilKode[(int)input.charAt(i)]);
    }
    System.out.println();

    // --- STATISTIK PERBANDINGAN UKURAN ---
    int ukuranAsli = input.length() * 8; // menghitung ukuran asli dalam bit (8-bit per karakter)
    int ukuranHuffman = 0;

    for (int i = 0; i < input.length(); i++) {
      ukuranHuffman += hasilKode[(int)input.charAt(i)].length(); // menghitung total bit hasil huffman
    }

    System.out.println("\n--- Statistik Kompresi ---");
    System.out.println("Ukuran Asli (8-bit)   : " + ukuranAsli + " bit");
    System.out.println("Ukuran Setelah Huffman: " + ukuranHuffman + " bit");

    // penghematan ruang
    double efisiensi = (double) (ukuranAsli - ukuranHuffman) / ukuranAsli * 100;
    System.out.printf("Ruang yang dihemat    : %.2f%%\n", efisiensi);
  }

  // fungsi untuk mencari index dari node dengan frequency terkecil
  public static int cariTerkecil(Node[] nodes) {
    int minIndex = -1;                                 // belum ada index terkecil
    for (int i = 0; i < nodes.length; i++) {
      if (nodes[i] != null) {
        if (minIndex == -1) {                          // kalau belum menemukan index node dengan frequency terkecil
          minIndex = i;
        } else {                                       // kalau sudah menemukan index node dengan frequency terkecil
          if (nodes[i].freq < nodes[minIndex].freq) {  // membandingkan frequency node dan menentukan yang memiliki frequency terkecil
            minIndex = i;
          } else if (nodes[i].freq == nodes[minIndex].freq) {
            if (nodes[i].index < nodes[minIndex].index) {
              minIndex = i;
            }
          }
        }
      }
    }
    return minIndex;  // mengembalikan index dari node dengan frequency terkecil
  }

  // fungsi untuk menyimpan semua kode biner dalam pohon huffman
  public static void simpanKode(Node root, String code, String[] daftarKode) {
    if (root == null) return;

    // pelabelan kode biner untuk leaf
    if (root.left == null && root.right == null) {
      daftarKode[(int)root.character] = (code.equals("") ? "0" : code); //
      return;
    }

    // recursive function untuk melanjutkan pelabelan kode biner pada left dan right node
    simpanKode(root.left, code + "0", daftarKode);
    simpanKode(root.right, code + "1", daftarKode);
  }
}