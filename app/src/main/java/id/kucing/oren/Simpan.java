package id.kucing.oren;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;

/** Menyimpan pilihan kucing, baju, mainan, dan berat badan. */
class Simpan {
    static void muat(Context c) {
        SharedPreferences pref = c.getSharedPreferences("kucing", Context.MODE_PRIVATE);
        Cat.jenis = pref.getInt("jenis", 0);
        Cat.baju = pref.getInt("baju" + Cat.jenis, 0);   // tiap kucing punya baju sendiri
        Cat.mainan = pref.getInt("mainan", 0);
        Suara.nyala = pref.getBoolean("suara", true);
        for (int i = 0; i < Cat.LEMAK.length; i++) Cat.LEMAK[i] = pref.getFloat("lemak" + i, 0);
        int[] gambar = {R.drawable.kepala, R.drawable.sopan, R.drawable.gembul, R.drawable.wajah, R.drawable.alien,
                R.drawable.kopi, R.drawable.tabby, R.drawable.hitam};
        for (int i = 0; i < gambar.length; i++) {
            if (Cat.KEPALA[i] == null) Cat.KEPALA[i] = BitmapFactory.decodeResource(c.getResources(), gambar[i]);
        }
        if (Cat.topiAdat == null) Cat.topiAdat = BitmapFactory.decodeResource(c.getResources(), R.drawable.adat);
    }

    static void suara(Context c, boolean nyala) {
        Suara.nyala = nyala;
        c.getSharedPreferences("kucing", Context.MODE_PRIVATE).edit().putBoolean("suara", nyala).apply();
    }

    static void berat(Context c) {
        if (!Cat.lemakBerubah) return;
        Cat.lemakBerubah = false;
        SharedPreferences.Editor e = c.getSharedPreferences("kucing", Context.MODE_PRIVATE).edit();
        for (int i = 0; i < Cat.LEMAK.length; i++) e.putFloat("lemak" + i, Cat.LEMAK[i]);
        e.apply();
    }

    /** Simpan sekaligus terapkan pilihan. */
    static void pilih(Context c, String kunci, int nilai) {
        SharedPreferences pref = c.getSharedPreferences("kucing", Context.MODE_PRIVATE);
        String simpanDi = kunci.equals("baju") ? kunci + Cat.jenis : kunci;
        pref.edit().putInt(simpanDi, nilai).apply();
        if (kunci.equals("jenis")) {
            Cat.jenis = nilai;
            Cat.baju = pref.getInt("baju" + nilai, 0);
        }
        else if (kunci.equals("baju")) Cat.baju = nilai;
        else Cat.mainan = nilai;
    }
}
