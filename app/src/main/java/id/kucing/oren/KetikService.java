package id.kucing.oren;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

import java.util.List;

/**
 * Memberi tahu kucing setiap kali ada huruf diketik. Huruf hanya dipakai untuk menyalakan
 * tombol di keyboard mainan: tidak disimpan, tidak dikirim, dan kolom sandi dilewati.
 */
public class KetikService extends AccessibilityService {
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
            if (!teks.isEmpty() && di >= 0 && akhir < teks.get(0).length()) huruf = teks.get(0).charAt(akhir);
        }
        PetService.ketik(huruf);
    }

    @Override
    public void onInterrupt() {
    }
}
