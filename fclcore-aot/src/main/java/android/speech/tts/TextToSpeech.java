package android.speech.tts;
import android.content.Context;
import android.os.Bundle;
import java.util.*;
public class TextToSpeech {
    public static final int SUCCESS = 0, ERROR = -1, QUEUE_FLUSH = 0, QUEUE_ADD = 1;
    public static class Engine {
        public static final String KEY_PARAM_VOLUME = "volume";
    }
    public static class EngineInfo {
        public String name = "";
        public String label = "";
    }
    public interface OnInitListener { void onInit(int status); }
    public TextToSpeech(Context c, OnInitListener l) { if (l != null) l.onInit(ERROR); }
    public TextToSpeech(Context c, OnInitListener l, String engine) { if (l != null) l.onInit(ERROR); }
    public int setLanguage(Locale loc) { return ERROR; }
    public int speak(CharSequence text, int queueMode, Bundle params, String utteranceId) { return ERROR; }
    public int setOnUtteranceProgressListener(UtteranceProgressListener l) { return SUCCESS; }
    public List<EngineInfo> getEngines() { return Collections.emptyList(); }
    public int stop() { return SUCCESS; }
    public void shutdown() {}
}
