package id.kucing.oren;

import java.util.Random;

/** Semua suara dibuat langsung dengan hitungan, tanpa berkas audio. */
class Nada {
    static final int HZ = 22050;

    static short[] bentuk(int jenis) {
        switch (jenis) {
            case Cat.MEONG: return meong(0.75f, 560, 760, 430);
            case Cat.PROTES: return meong(0.55f, 620, 900, 820);
            case Cat.DENGKUR: return dengkur(1.8f);
            case Cat.NYAM: return nyam();
            case Cat.BOING: return geser(0.22f, 190, 520, 0.5f);
            case Cat.CICIT: return geser(0.12f, 2200, 3400, 0.25f);
            default: return klakson();
        }
    }

    /** Suara "mi-aw": nada naik lalu turun, dengan resonansi mulut yang bergeser. */
    private static short[] meong(float detik, float awal, float puncak, float akhir) {
        int n = (int) (detik * HZ);
        float[] d = new float[n];
        double fase = 0;
        for (int i = 0; i < n; i++) {
            float u = i / (float) n;
            float f0 = u < 0.35f ? awal + (puncak - awal) * (u / 0.35f) : puncak + (akhir - puncak) * ((u - 0.35f) / 0.65f);
            f0 *= 1 + 0.015f * (float) Math.sin(2 * Math.PI * 6 * i / HZ);
            fase += 2 * Math.PI * f0 / HZ;
            float f1 = u < 0.45f ? 450 + 900 * u : 855 - 500 * (u - 0.45f);
            float f2 = 2500 - 1500 * u;
            float jumlah = 0;
            for (int k = 1; k * f0 < 6000; k++) {
                float f = k * f0;
                float kuat = 0.12f / k + resonansi(f, f1, 180) + 0.6f * resonansi(f, f2, 300);
                jumlah += kuat * (float) Math.sin(k * fase);
            }
            float amplop = Math.min(1, u / 0.12f) * Math.min(1, (1 - u) / 0.35f);
            d[i] = jumlah * amplop;
        }
        return normal(d, 0.75f);
    }

    private static float resonansi(float f, float pusat, float lebar) {
        float x = (f - pusat) / lebar;
        return 1 / (1 + x * x);
    }

    private static short[] dengkur(float detik) {
        int n = (int) (detik * HZ);
        float[] d = new float[n];
        Random acak = new Random(7);
        float halus = 0;
        for (int i = 0; i < n; i++) {
            float t = i / (float) HZ, u = i / (float) n;
            halus += 0.08f * (acak.nextFloat() * 2 - 1 - halus);
            float getar = (float) Math.pow(0.5 + 0.5 * Math.sin(2 * Math.PI * 26 * t), 3);
            float tubuh = (float) (Math.sin(2 * Math.PI * 78 * t) + 0.5 * Math.sin(2 * Math.PI * 156 * t));
            float amplop = Math.min(1, u / 0.15f) * Math.min(1, (1 - u) / 0.25f);
            d[i] = (tubuh * 0.6f + halus * 3) * getar * amplop;
        }
        return normal(d, 0.7f);
    }

    private static short[] nyam() {
        int n = (int) (0.9f * HZ);
        float[] d = new float[n];
        Random acak = new Random(3);
        float halus = 0;
        for (int i = 0; i < n; i++) {
            float dalam = (i / (float) HZ) % 0.3f;
            halus += 0.35f * (acak.nextFloat() * 2 - 1 - halus);
            d[i] = dalam < 0.11f ? halus * (1 - dalam / 0.11f) : 0;
        }
        return normal(d, 0.5f);
    }

    private static short[] geser(float detik, float dari, float ke, float keras) {
        int n = (int) (detik * HZ);
        float[] d = new float[n];
        double fase = 0;
        for (int i = 0; i < n; i++) {
            float u = i / (float) n;
            fase += 2 * Math.PI * (dari + (ke - dari) * u) / HZ;
            d[i] = (float) Math.sin(fase) * Math.min(1, u / 0.05f) * (1 - u);
        }
        return normal(d, keras);
    }

    private static short[] klakson() {
        int n = (int) (0.45f * HZ);
        float[] d = new float[n];
        for (int i = 0; i < n; i++) {
            float t = i / (float) HZ;
            boolean bunyi = t < 0.16f || (t > 0.22f && t < 0.45f);
            float f = t < 0.2f ? 370 : 311;
            float jumlah = 0;
            for (int k = 1; k <= 7; k += 2) jumlah += Math.sin(2 * Math.PI * f * k * t) / k;
            d[i] = bunyi ? jumlah : 0;
        }
        return normal(d, 0.4f);
    }

    private static short[] normal(float[] d, float keras) {
        float maks = 0.001f;
        for (float v : d) maks = Math.max(maks, Math.abs(v));
        short[] hasil = new short[d.length];
        for (int i = 0; i < d.length; i++) hasil[i] = (short) (d[i] / maks * keras * 32000);
        return hasil;
    }
}
