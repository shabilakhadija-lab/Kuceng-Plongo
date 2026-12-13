package id.kucing.oren;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;

/** Menyimpan pilihan jenis, baju, mainan, dan warna bulu. */
class Simpan {
    static void muat(Context c) {
        SharedPreferences pref = c.getSharedPreferences("kucing", Context.MODE_PRIVATE);
        Cat.jenis = pref.getInt("jenis", 0);
        Cat.baju = pref.getInt("baju", 0);
        Cat.mainan = pref.getInt("mainan", 0);
        Cat.bulu = pref.getInt("bulu", 0);
        int[] gambar = {R.drawable.kepala, R.drawable.sopan, R.drawable.gembul, R.drawable.wajah, R.drawable.alien};
        for (int i = 0; i < gambar.length; i++) {
            if (Cat.KEPALA[i] == null) Cat.KEPALA[i] = BitmapFactory.decodeResource(c.getResources(), gambar[i]);
        }
        if (Cat.topiAdat == null) Cat.topiAdat = BitmapFactory.decodeResource(c.getResources(), R.drawable.adat);
    }

    /** Simpan sekaligus terapkan pilihan. */
    static void pilih(Context c, String kunci, int nilai) {
        c.getSharedPreferences("kucing", Context.MODE_PRIVATE).edit().putInt(kunci, nilai).apply();
        if (kunci.equals("jenis")) Cat.jenis = nilai;
        else if (kunci.equals("baju")) Cat.baju = nilai;
        else if (kunci.equals("bulu")) Cat.bulu = nilai;
        else Cat.mainan = nilai;
    }
}
