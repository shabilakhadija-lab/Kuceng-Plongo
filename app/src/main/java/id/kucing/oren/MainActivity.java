package id.kucing.oren;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.webkit.MimeTypeMap;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int BATAS = 200;
    private CatView catView;
    private EditText input;
    private TextView status;
    private ArrayAdapter<String> adapter;
    private final List<File> hasil = new ArrayList<>();
    private volatile int nomorCari;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);

        catView = new CatView(this);
        root.addView(catView, new LinearLayout.LayoutParams(-1, 0, 1));

        baris(root, tombol("Munculkan di home screen", () -> panggil(null)),
                tombol("Sembunyikan", () -> stopService(new Intent(this, PetService.class))));
        baris(root, tombol("Beri makan", () -> {
                    catView.cat.makan();
                    if (Settings.canDrawOverlays(this)) panggil(PetService.MAKAN);
                }),
                tombol("Mainan", () -> pilih("Kotak mainan", "mainan", Cat.MAINAN)));
        baris(root, tombol("Ganti baju", () -> pilih("Lemari baju", "baju", Cat.BAJU)),
                tombol("Warna bulu", () -> pilih("Warna bulu", "bulu", Cat.BULU)));

        input = new EditText(this);
        input.setHint("Ketik nama file...");
        input.setSingleLine(true);
        root.addView(input);

        Button cari = new Button(this);
        cari.setText("Cari, Cing!");
        cari.setOnClickListener(v -> cari());
        root.addView(cari);

        status = new TextView(this);
        status.setPadding(24, 8, 24, 8);
        root.addView(status);

        ListView list = new ListView(this);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<String>());
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, pos, id) -> buka(hasil.get(pos)));
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
        }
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

    private void pilih(String judul, String kunci, String[] daftar) {
        new AlertDialog.Builder(this).setTitle(judul).setItems(daftar, (dialog, nomor) -> {
            Simpan.tulis(this, kunci, nomor);
            if (kunci.equals("baju")) {
                Cat.baju = nomor;
                catView.cat.pet();
            } else if (kunci.equals("bulu")) {
                Cat.bulu = nomor;
            } else {
                Cat.mainan = nomor;
                catView.cat.throwBall(catView.getWidth() * 0.85f, catView.cat.y);
                if (Settings.canDrawOverlays(this)) panggil(PetService.MAIN);
            }
        }).show();
    }

    private boolean bolehBaca() {
        if (Build.VERSION.SDK_INT >= 30) {
            if (Environment.isExternalStorageManager()) return true;
            Toast.makeText(this, "Izinkan akses file untuk Kucing Oren, lalu kembali", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            return false;
        }
        if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
            return true;
        }
        requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
        return false;
    }

    private void cari() {
        String kata = input.getText().toString().trim().toLowerCase();
        if (kata.isEmpty() || !bolehBaca()) return;
        final int nomor = ++nomorCari;
        status.setText("Kucing lagi mengendus-endus...");
        catView.cat.throwBall(catView.getWidth() * 0.9f, catView.cat.y);
        new Thread(() -> {
            List<File> ketemu = new ArrayList<>();
            ArrayDeque<File> antre = new ArrayDeque<>();
            antre.add(Environment.getExternalStorageDirectory());
            while (!antre.isEmpty() && ketemu.size() < BATAS && nomor == nomorCari) {
                File[] isi = antre.poll().listFiles();
                if (isi == null) continue;
                for (File f : isi) {
                    if (f.isDirectory()) antre.add(f);
                    else if (ketemu.size() < BATAS && f.getName().toLowerCase().contains(kata)) ketemu.add(f);
                }
            }
            runOnUiThread(() -> tampilkan(nomor, ketemu));
        }).start();
    }

    private void tampilkan(int nomor, List<File> ketemu) {
        if (nomor != nomorCari) return;
        hasil.clear();
        hasil.addAll(ketemu);
        adapter.clear();
        for (File f : ketemu) adapter.add(f.getName() + "\n" + f.getParent());
        status.setText(ketemu.isEmpty() ? "Meong... tidak ketemu."
                : "Meong! Ketemu " + ketemu.size() + " file. Ketuk untuk membuka.");
        catView.cat.pet();
    }

    private void buka(File f) {
        String nama = f.getName();
        String ext = nama.substring(nama.lastIndexOf('.') + 1).toLowerCase();
        String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
        Uri uri = new Uri.Builder().scheme("content").authority("id.kucing.oren.files")
                .path(f.getAbsolutePath()).build();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(uri, mime == null ? "*/*" : mime)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
        } catch (Exception e) {
            Toast.makeText(this, "Belum ada aplikasi untuk membuka file ini", Toast.LENGTH_SHORT).show();
        }
    }
}
