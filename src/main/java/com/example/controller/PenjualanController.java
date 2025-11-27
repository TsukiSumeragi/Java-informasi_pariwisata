package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.model.Penjualan;
import com.example.model.PenjualanDetail;
import com.example.model.Barang;
import com.example.service.PenjualanService;
import com.example.service.BarangService;

import java.util.List;

@Controller
@RequestMapping("/penjualan")
public class PenjualanController {

    @Autowired
    private PenjualanService penjualanService;

    @Autowired
    private BarangService barangService;

    /**
     * Menampilkan daftar transaksi penjualan.
     *
     * @param model Model untuk mengirimkan data ke view
     * @return View daftar penjualan
     */
    @GetMapping
    public String listPenjualan(Model model) {
        List<Penjualan> penjualanList = penjualanService.findAll();
        System.out.println("Data Penjualan: " + penjualanList); // Debugging
        model.addAttribute("penjualan", penjualanList);
        return "penjualan/list";
    }

    /**
     * Menampilkan formulir untuk membuat transaksi penjualan baru.
     *
     * @param model Model untuk mengirimkan data ke view
     * @return View formulir penjualan
     */
    @GetMapping("/form")
    public String formPenjualan(Model model) {
        Penjualan penjualan = new Penjualan();
        List<Barang> barangList = barangService.findAll();
        model.addAttribute("penjualan", penjualan);
        model.addAttribute("barangList", barangList);
        return "penjualan/form";
    }

    /**
     * Menyimpan transaksi penjualan dan detailnya.
     *
     * @param penjualan Objek penjualan untuk header transaksi
     * @param barangIds Daftar kode barang
     * @param jumlahs Daftar jumlah barang yang dibeli
     * @return Redirect ke daftar penjualan
     */
    @PostMapping("/save")
    public String savePenjualan(@ModelAttribute Penjualan penjualan,
                                @RequestParam("barangId") List<String> barangIds,
                                @RequestParam("jumlah") List<Integer> jumlahs) {
        // Simpan header transaksi
        Penjualan savedPenjualan = penjualanService.save(penjualan);

        // Simpan detail transaksi
        for (int i = 0; i < barangIds.size(); i++) {
            String barangId = barangIds.get(i);
            int jumlah = jumlahs.get(i);

            Barang barang = barangService.findById(barangId);

            if (barang != null && jumlah > 0) {
                // Membuat detail transaksi
                PenjualanDetail detail = new PenjualanDetail();
                detail.setPenjualan(savedPenjualan);
                detail.setBarang(barang);
                detail.setJumlah(jumlah);
                detail.setSubtotal(jumlah * barang.getHarga());

                // Simpan detail transaksi
                penjualanService.saveDetail(detail);

                // Kurangi stok barang
                barang.setStok(barang.getStok() - jumlah);
                barangService.save(barang);
            }
        }

        return "redirect:/penjualan";
    }

    /**
     * Menampilkan detail transaksi penjualan.
     *
     * @param penjualanId ID header transaksi penjualan
     * @param model Model untuk mengirimkan data ke view
     * @return View detail transaksi
     */
    @GetMapping("/detail/{penjualanId}")
    public String viewDetail(@PathVariable("penjualanId") Long penjualanId, Model model) { 
        // Ambil data penjualan berdasarkan ID
        Penjualan penjualan = penjualanService.findById(penjualanId);

        // Ambil detail transaksi berdasarkan ID penjualan
        List<PenjualanDetail> details = penjualanService.findDetailsByPenjualanId(penjualanId);

        // Kirimkan data ke template
        model.addAttribute("penjualan", penjualan);
        model.addAttribute("details", details);

        return "penjualan/detail"; // Mengarahkan ke templates/penjualan/detail.html
    }
    
    /**
     * Menghapus transaksi penjualan beserta detailnya berdasarkan ID.
     *
     * @param id ID header transaksi penjualan yang akan dihapus
     * @return Redirect ke daftar penjualan
     */
    @GetMapping("/delete/{id}") 
    public String deletePenjualan(@PathVariable("id") Long id) { 
        // 1. Ambil data penjualan yang akan dihapus
        Penjualan penjualan = penjualanService.findById(id);

        if (penjualan != null) {
            // 2. Ambil detail transaksi untuk mengembalikan stok
            List<PenjualanDetail> details = penjualanService.findDetailsByPenjualanId(id);

            // 3. Kembalikan stok barang yang dibeli dalam transaksi ini
            for (PenjualanDetail detail : details) {
                Barang barang = detail.getBarang();
                if (barang != null) {
                    barang.setStok(barang.getStok() + detail.getJumlah()); // Tambahkan kembali jumlah yang dibeli
                    barangService.save(barang); // Simpan perubahan stok
                }
            }

            // 4. Hapus detail transaksi terlebih dahulu (karena memiliki foreign key ke header)
            // (Jika cascade diatur di JPA, ini mungkin otomatis, tapi aman untuk menghapus manual dulu)
            for (PenjualanDetail detail : details) {
                penjualanService.deleteDetail(detail.getId()); // Asumsikan service memiliki metode ini
            }

            // 5. Hapus header transaksi
            penjualanService.delete(id);
        }
        // Jika penjualan tidak ditemukan, tidak ada yang dihapus, tetap redirect ke list

        return "redirect:/penjualan"; // Kembali ke halaman daftar penjualan
    }
}