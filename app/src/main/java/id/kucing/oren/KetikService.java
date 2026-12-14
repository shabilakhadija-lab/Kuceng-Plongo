package id.kucing.oren;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import android.view.accessibility.AccessibilityEvent;

import java.util.List;

/**
 * Memberi tahu kucing setiap kali ada huruf diketik. Huruf hanya dipakai untuk menyalakan
 * tombol di keyboard mainan: tidak disimpan, tidak dikirim, dan kolom sandi dilewati.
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
        char huruf = '\b';
        if (tambah > 0) {
            huruf = ' ';
            List<CharSequence> teks = e.getText();
            int akhir = di + tambah - 1;
            if (!teks.isEmpty() && teks.get(0) != null && di >= 0 && akhir >= 0 && akhir < teks.get(0).length()) huruf = teks.get(0).charAt(akhir);
        }
        PetService.ketik(huruf);
    }

    @Override
    public void onInterrupt() {
    }
}
