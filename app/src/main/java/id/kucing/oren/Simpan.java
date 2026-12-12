package id.kucing.oren;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;

/** Menyimpan pilihan baju, mainan, dan warna bulu. */
class Simpan {
    static void muat(Context c) {
        SharedPreferences pref = c.getSharedPreferences("kucing", Context.MODE_PRIVATE);
        Cat.baju = pref.getInt("baju", 0);
        Cat.mainan = pref.getInt("mainan", 0);
        Cat.bulu = pref.getInt("bulu", 0);
        Cat.foto = BitmapFactory.decodeResource(c.getResources(), R.drawable.kepala);
    }

    static void tulis(Context c, String kunci, int nilai) {
        c.getSharedPreferences("kucing", Context.MODE_PRIVATE).edit().putInt(kunci, nilai).apply();
    }
}
