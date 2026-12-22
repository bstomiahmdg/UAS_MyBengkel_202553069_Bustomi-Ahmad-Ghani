package mybengkel.report;

/** Satu baris laporan L2: rekap servis per pelanggan dalam satu periode. */
public record RekapPelanggan(String nama, String jenis, int jumlahServis, int jumlahItem,
                             long totalBiaya, long totalDiskon) {

    public long totalBayar() {
        return totalBiaya - totalDiskon;
    }
}
