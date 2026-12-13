package id.kucing.oren;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

/** Memutar suara kucing dan membacakan lawakan si badut. */
class Suara {
    static boolean nyala = true;
    private final AudioTrack[] trek = new AudioTrack[8];
    private final long[] bolehLagi = new long[8];
    private TextToSpeech tts;
    private boolean ttsSiap;
    private String terucap;

    Suara(Context c) {
        tts = new TextToSpeech(c.getApplicationContext(), status -> {
            if (status != TextToSpeech.SUCCESS || tts == null) return;
            ttsSiap = tts.setLanguage(new Locale("id", "ID")) >= TextToSpeech.LANG_AVAILABLE;
            tts.setPitch(1.6f);
        });
    }

    /** Dipanggil tiap bingkai: putar apa yang diminta kucing. */
    void urus(Cat cat) {
        int minta = cat.bunyi;
        cat.bunyi = 0;
        String lucu = nyala ? cat.lelucon : null;
        if (lucu != terucap) {
            terucap = lucu;
            if (ttsSiap) {
                if (lucu == null) tts.stop();
                else {
                    tts.playSilentUtterance(500, TextToSpeech.QUEUE_FLUSH, "jeda");
                    tts.speak(lucu, TextToSpeech.QUEUE_ADD, null, "lawak");
                }
            }
        }
        if (nyala && minta != 0) mainkan(minta);
    }

    private void mainkan(int jenis) {
        long kini = SystemClock.uptimeMillis();
        if (kini < bolehLagi[jenis]) return;
        if (trek[jenis] == null) {
            short[] data = Nada.bentuk(jenis);
            AudioTrack baru = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(Nada.HZ)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(data.length * 2)
                    .build();
            baru.write(data, 0, data.length);
            trek[jenis] = baru;
        } else {
            trek[jenis].stop();
            trek[jenis].reloadStaticData();
        }
        trek[jenis].play();
        bolehLagi[jenis] = kini + (jenis == Cat.DENGKUR ? 2000 : jenis == Cat.BOING ? 500 : 900);
    }

    void tutup() {
        for (int i = 0; i < trek.length; i++) {
            if (trek[i] != null) trek[i].release();
            trek[i] = null;
        }
        if (tts != null) tts.shutdown();
        tts = null;
        ttsSiap = false;
    }
}
