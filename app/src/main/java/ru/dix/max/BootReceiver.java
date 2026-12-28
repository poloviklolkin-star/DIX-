package ru.dix.max;
import android.content.*;import android.os.*;import android.provider.Settings;
public class BootReceiver extends BroadcastReceiver { public void onReceive(Context c,Intent i){if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())&&(Build.VERSION.SDK_INT<23||Settings.canDrawOverlays(c)))c.startService(new Intent(c,BubbleService.class));} }
