package com.example.famous_camera;
import android.content.Context;
import android.content.SharedPreferences;
/** Per-board calibration; inventory/signing/app IDs are unaffected. */
public final class BoardInputSettings {
    public static final String DEFAULT_ADC="/sys/devices/12d10000.adc/iio:device0/in_voltage4_raw";
    private static SharedPreferences prefs(Context c){return c.getSharedPreferences("board_hardware_v12",Context.MODE_PRIVATE);}
    private BoardInputSettings(){}
    static boolean captureMissOnSpeaker(Context c){return prefs(c).getBoolean("capture_miss_on_speaker",false);}
    static void captureMissOnSpeaker(Context c,boolean enabled){prefs(c).edit().putBoolean("capture_miss_on_speaker",enabled).apply();}
    public static String adc(Context c){return prefs(c).getString("adc",DEFAULT_ADC);}
    public static int left(Context c){return prefs(c).getInt(adc(c)+":left",38);}
    public static int right(Context c){return prefs(c).getInt(adc(c)+":right",1956);}
    public static void channel(Context c,String path){prefs(c).edit().putString("adc",path).apply();}
    public static boolean calibrate(Context c,int left,int right){if(Math.abs((long)right-left)<100)return false;prefs(c).edit().putInt(adc(c)+":left",left).putInt(adc(c)+":right",right).apply();return true;}
}
