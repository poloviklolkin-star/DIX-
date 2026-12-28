package ru.dix.max;

import android.app.*;
import android.os.*;
import android.content.*;
import android.speech.*;
import android.speech.tts.TextToSpeech;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
  TextToSpeech tts; EditText input; TextView output;
  public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(0xff101820); getWindow().setNavigationBarColor(0xff101820);
    LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(24,36,24,24); root.setBackgroundColor(0xff101820);
    TextView title=new TextView(this); title.setText("ДИКС MAX"); title.setTextColor(0xff61dafb); title.setTextSize(28); root.addView(title);
    output=new TextView(this); output.setText("Привет. Я Дикс. Чем помочь?"); output.setTextColor(-1); output.setTextSize(18); root.addView(output);
    input=new EditText(this); input.setHint("Напиши команду…"); input.setTextColor(-1); input.setHintTextColor(0xffaaaaaa); root.addView(input);
    Button send=new Button(this); send.setText("Выполнить"); root.addView(send); send.setOnClickListener(v->command(input.getText().toString()));
    Button mic=new Button(this); mic.setText("🎙 Говорить"); root.addView(mic); mic.setOnClickListener(v->listen());
    Button bubble=new Button(this); bubble.setText("Включить плавающую кнопку"); root.addView(bubble); bubble.setOnClickListener(v->{if(Build.VERSION.SDK_INT>=23&&!android.provider.Settings.canDrawOverlays(this)){startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:"+getPackageName())));}else startService(new Intent(this,BubbleService.class));});
    setContentView(root);
    tts=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS)tts.setLanguage(new Locale("ru","RU"));});
  }
  void say(String s){output.setText(s); if(tts!=null)tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,"dix");}
  void listen(){try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ru-RU");startActivityForResult(i,7);}catch(Exception e){say("Голосовой ввод недоступен на этом устройстве.");}}
  protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==7&&c==RESULT_OK&&d!=null){ArrayList<String>a=d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(a!=null&&!a.isEmpty())command(a.get(0));}}
  void command(String s){String q=s.toLowerCase(new Locale("ru","RU")); if(q.contains("youtube")||q.contains("ютуб")){open("https://www.youtube.com/results?search_query="+android.net.Uri.encode(s));return;} if(q.contains("google")||q.contains("найди")||q.contains("поиск")){open("https://www.google.com/search?q="+android.net.Uri.encode(s));return;} if(q.contains("telegram")||q.contains("телеграм")){launch("org.telegram.messenger");return;} if(q.contains("вк")||q.contains("вконтакте")){open("https://vk.com");return;} if(q.contains("настройки")){startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));return;} say("Пока умею открывать поиск, YouTube, Telegram, VK и настройки. Онлайн-ИИ ещё не подключён.");}
  void open(String u){try{startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(u)));}catch(Exception e){say("Не удалось открыть ссылку.");}}
  void launch(String p){try{startActivity(getPackageManager().getLaunchIntentForPackage(p));}catch(Exception e){say("Приложение не найдено.");}}
  protected void onDestroy(){if(tts!=null)tts.shutdown();super.onDestroy();}
}
