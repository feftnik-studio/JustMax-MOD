package one.me.justmax;
import android.app.*;import android.os.*;import android.graphics.Color;import android.view.*;import android.widget.*;import android.content.*;import java.net.*;import java.io.*;
public class JustMaxSettingsActivity extends Activity{
 LinearLayout root; SharedPreferences p; int bg=0xff0a0c12,panel=0xff191d28;
 public void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("justmax",0);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(22,28,22,28);root.setBackgroundColor(bg);sc.addView(root);setContentView(sc);
 addText("JUSTMAX",30,-1);addText("MOD 1.0 • персональные настройки",13,0xff9ca3b5);gap(24);section("ВНЕШНИЙ ВИД");
 item("Обои личных чатов","Выбрать цвет фона",()->choose(new String[]{"Графитовый","Фиолетовый","Синий","Чёрный"},new int[]{0xff171b25,0xff21183a,0xff14253c,0xff050608},"chat_bg"));
 item("Цвет акцента","Изменить оформление",()->choose(new String[]{"Фиолетовый","Голубой","Зелёный","Розовый"},new int[]{0xff825cff,0xff36a8ff,0xff35c98a,0xffff65ad},"accent"));
 gap(14);section("ПРИВАТНОСТЬ");toggle("Скрывать мой номер","hide_phone");toggle("Показывать точное время сообщений","exact_time");
 gap(14);section("АККАУНТ");card("ID аккаунта","Интеграция с профилем MAX — следующий этап.");card("Бейджи JustMax","friend • tester • developer — следующий этап интеграции.");
 gap(14);section("ОБНОВЛЕНИЯ");item("Проверить обновления","Текущая версия: 1.0",()->update());gap(20);addText("JustMax MOD • Неофициальная модификация MAX",12,0xff747b8e);}
 interface Action{void run();}
 TextView tv(String s,int z,int c){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);return t;}
 void addText(String s,int z,int c){root.addView(tv(s,z,c));}void gap(int h){root.addView(new View(this),new LinearLayout.LayoutParams(1,h));}
 void section(String s){addText(s,12,0xffa99aff);gap(8);}
 void card(String a,String b){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(16,14,16,14);l.setBackgroundColor(panel);l.addView(tv(a,16,-1));TextView d=tv(b,12,0xffaab0c0);d.setPadding(0,6,0,0);l.addView(d);addBox(l);}
 void item(String a,String b,Action act){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(16,12,16,12);l.setBackgroundColor(panel);l.addView(tv(a,16,-1));TextView d=tv(b,12,0xffaab0c0);d.setPadding(0,4,0,0);l.addView(d);l.setOnClickListener(v->act.run());addBox(l);}
 void addBox(View v){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=9;root.addView(v,lp);}
 void toggle(String label,String key){LinearLayout l=new LinearLayout(this);l.setPadding(16,16,16,16);l.setGravity(Gravity.CENTER_VERTICAL);l.setBackgroundColor(panel);l.addView(tv(label,15,-1),new LinearLayout.LayoutParams(0,-2,1));TextView st=tv(p.getBoolean(key,false)?"ВКЛ":"ВЫКЛ",13,0xffa99aff);l.addView(st);l.setOnClickListener(v->{boolean n=!p.getBoolean(key,false);p.edit().putBoolean(key,n).apply();st.setText(n?"ВКЛ":"ВЫКЛ");});addBox(l);}
 void choose(String[] names,int[] colors,String key){new AlertDialog.Builder(this).setTitle("Выбрать оформление").setItems(names,(d,w)->p.edit().putInt(key,colors[w]).apply()).show();}
 void update(){new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL("https://justmaxversion-default-rtdb.europe-west1.firebasedatabase.app/.json").openConnection();c.setConnectTimeout(7000);c.setReadTimeout(7000);BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream()));StringBuilder s=new StringBuilder();String x;while((x=r.readLine())!=null)s.append(x);String out=s.toString();runOnUiThread(()->new AlertDialog.Builder(this).setTitle("JustMax • Обновления").setMessage(out).setPositiveButton("ОК",null).show());}catch(Exception e){runOnUiThread(()->new AlertDialog.Builder(this).setMessage("Не удалось проверить обновления.").setPositiveButton("ОК",null).show());}}).start();}
}