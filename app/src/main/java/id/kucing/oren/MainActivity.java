package id.kucing.oren;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private CatView catView;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);

        catView = new CatView(this);
        root.addView(catView, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView petunjuk = new TextView(this);
        petunjuk.setText("Di home screen: tekan lama kucingnya untuk membuka menu.");
        petunjuk.setPadding(24, 12, 24, 12);
        root.addView(petunjuk);

        baris(root, tombol("Munculkan di home screen", () -> panggil(null)),
                tombol("Sembunyikan", () -> stopService(new Intent(this, PetService.class))));
        baris(root, tombol("Beri makan", () -> new AlertDialog.Builder(this).setTitle("Beri makan")
                        .setItems(Cat.MAKANAN, (d, n) -> catView.cat.makan(n)).show()),
                tombol("Olahraga", () -> catView.cat.olahraga()));
        baris(root, tombol("Ganti kucing", () -> pilih("Pilih kucing", "jenis", Cat.JENIS)),
                tombol("Ganti baju", () -> lemari()));
        baris(root, tombol("Mainan", () -> pilih("Kotak mainan", "mainan", Cat.MAINAN)),
                tombol("Tidur", () -> catView.cat.tidur()));

        tombolKetik = tombol("Ikut mengetik", this::izinKetik);
        baris(root, tombolKetik,
                tombol("Suara nyala/mati", () -> {
                    Simpan.suara(this, !Suara.nyala);
                    Toast.makeText(this, Suara.nyala ? "Suara nyala" : "Suara mati", Toast.LENGTH_SHORT).show();
                }));

        Button tengkar = tombol("Bertengkar", () -> catView.cat.bertengkar());
        root.addView(tengkar, new LinearLayout.LayoutParams(-1, -2));

        root.addView(tombol("Mini game", () -> startActivity(new Intent(this, GameActivity.class))),
                new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
        }
    }

    private Button tombolKetik;

    @Override
    protected void onResume() {
        super.onResume();
        tampilkanStatusKetik();
        // sambungan layanan bisa menyusul sebentar setelah aplikasi dibuka
        tombolKetik.postDelayed(this::tampilkanStatusKetik, 1500);
    }

    private void tampilkanStatusKetik() {
        int status = KetikService.status(this);
        tombolKetik.setText(status == KetikService.AKTIF ? "Ngetik: AKTIF"
                : status == KetikService.MACET ? "Ngetik: MACET" : "Ngetik: MATI");
    }

    private Button tombol(String teks, Runnable aksi) {
        Button t = new Button(this);
        t.setText(teks);
        t.setOnClickListener(v -> aksi.run());
        return t;
    }

    private void baris(LinearLayout root, Button kiri, Button kanan) {
        LinearLayout baris = new LinearLayout(this);
        baris.addView(kiri, new LinearLayout.LayoutParams(0, -2, 1));
        baris.addView(kanan, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(baris);
    }

    private void panggil(String perintah) {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Izinkan Kucing Oren tampil di atas aplikasi lain", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        startForegroundService(new Intent(this, PetService.class).setAction(perintah));
    }

    private void izinKetik() {
        new AlertDialog.Builder(this).setTitle("Kucing ikut mengetik")
                .setMessage((KetikService.status(this) == KetikService.MACET
                        ? "Layanannya MACET: matikan dulu, lalu nyalakan lagi.\n\n" : "")
                        + "Supaya tidak mati sendiri: jangan geser tutup aplikasinya dari daftar aplikasi terakhir "
                        + "(atau kunci di situ), dan atur baterainya ke Tidak dibatasi.\n\n"
                        + getString(R.string.ketik_penjelasan)
                        + "\n\nDi layar berikutnya pilih \"Kucing Oren ikut mengetik\" lalu aktifkan. "
                        + "Kalau tombolnya terkunci: buka Info aplikasi, ketuk titik tiga, pilih Izinkan setelan terbatas. "
                        + "Kucingnya harus sedang tampil di layar.")
                .setPositiveButton("Buka pengaturan",
                        (d, w) -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void lemari() {
        new AlertDialog.Builder(this).setTitle("Lemari " + Cat.JENIS[Cat.jenis])
                .setItems(Cat.KATEGORI, (d, k) -> {
                    if (k == 0) pakai(0);
                    else new AlertDialog.Builder(this).setTitle(Cat.KATEGORI[k])
                            .setItems(Cat.namaBaju(k), (e, n) -> pakai(Cat.ISI[k][n])).show();
                }).show();
    }

    private void pakai(int nomor) {
        Simpan.pilih(this, "baju", nomor);
        catView.cat.pet();
    }

    private void pilih(String judul, String kunci, String[] daftar) {
        new AlertDialog.Builder(this).setTitle(judul).setItems(daftar, (dialog, nomor) -> {
            Simpan.pilih(this, kunci, nomor);
            if (kunci.equals("mainan")) catView.cat.throwBall(catView.getWidth() * 0.85f, catView.cat.y);
            else catView.cat.pet();
        }).show();
    }
}
