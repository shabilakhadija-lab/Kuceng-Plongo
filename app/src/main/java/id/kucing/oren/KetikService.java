package id.kucing.oren;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;

import java.util.List;

/**
 * Memberi tahu kucing setiap kali ada huruf diketik. Potongan tulisan terakhir hanya ditampilkan
 * di balon kucing: tidak disimpan, tidak dikirim, dan kolom sandi dilewati.
 */
public class KetikService extends AccessibilityService {
    static final int MATI = 0, MACET = 1, AKTIF = 2;
    private static boolean tersambung;

    /** MACET = izinnya masih menyala di pengaturan, tapi Android tidak menjalankan layanannya. */
    static int status(Context c) {
        String daftar = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (daftar == null || !daftar.contains(c.getPackageName() + "/")) return MATI;
        return tersambung ? AKTIF : MACET;
    }

    static boolean pernahDipakai(Context c) {
        return c.getSharedPreferences("kucing", Context.MODE_PRIVATE).getBoolean("pernahKetik", false);
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        tersambung = true;
        getSharedPreferences("kucing", Context.MODE_PRIVATE).edit().putBoolean("pernahKetik", true).apply();
    }

    @Override
    public boolean onUnbind(Intent i) {
        tersambung = false;
        return super.onUnbind(i);
    }
    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e.getEventType() != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED || e.isPassword()) return;
        int tambah = e.getAddedCount(), di = e.getFromIndex();
        if (tambah <= 0 && e.getRemovedCount() <= 0) return;
        List<CharSequence> daftar = e.getText();
        String isi = daftar.isEmpty() || daftar.get(0) == null ? "" : daftar.get(0).toString();
        // posisi kursor sesudah perubahan; kalau aplikasinya tidak memberi tahu, anggap di ujung
        int akhir = di >= 0 && di + Math.max(tambah, 0) <= isi.length() ? di + Math.max(tambah, 0) : isi.length();
        char huruf = tambah <= 0 ? '\b' : akhir > 0 ? isi.charAt(akhir - 1) : ' ';
        String potongan = isi.substring(Math.max(0, akhir - 30), akhir).replace('\n', ' ');
        PetService.ketik(huruf, potongan);
    }

    @Override
    public void onInterrupt() {
    }
}
