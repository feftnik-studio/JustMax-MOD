package one.me.justmax;
import android.app.Activity;import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.view.*;import android.widget.*;import android.text.format.DateFormat;import java.text.SimpleDateFormat;import java.util.Date;import java.util.Locale;import java.net.*;import java.io.*;import org.json.JSONObject;import android.content.SharedPreferences;

public final class JustMaxMessageDecor {
 private JustMaxMessageDecor(){}
 public static void attach(final one.me.messages.list.ui.MessagesListWidget screen){
  try{
   final Activity a=screen.getActivity(); final View root=screen.getView(); if(a==null||root==null)return;
   final int id=a.getResources().getIdentifier("messages_list_recycler_view","id",a.getPackageName());
   final View found=id==0?null:root.findViewById(id); if(!(found instanceof ViewGroup))return;
   final ViewGroup recycler=(ViewGroup)found;
   recycler.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->decorate(screen,recycler,a));
   recycler.post(()->decorate(screen,recycler,a));
  }catch(Throwable ignored){}
 }
 private static void decorate(one.me.messages.list.ui.MessagesListWidget screen,ViewGroup recycler,Activity a){
  try{
   SharedPreferences prefs=a.getSharedPreferences("justmax",0);
   if(!prefs.getBoolean("exact_time",false)&&!prefs.getBoolean("message_badges",true))return;
   for(int i=0;i<recycler.getChildCount();i++){
    View item=recycler.getChildAt(i); int pos=-1;
    try{Object x=recycler.getClass().getMethod("getChildAdapterPosition",View.class).invoke(recycler,item);pos=((Number)x).intValue();}catch(Throwable ignored){}
    if(pos<0)continue;
    one.me.messages.list.loader.MessageModel model=screen.A1(pos);if(model==null||model.a==0)continue;
    FrameLayout host=findFrame(item);if(host==null)continue;
    if(prefs.getBoolean("exact_time",false)&&host.findViewWithTag("justmax_exact_time")==null){
      long millis=model.c; if(millis>0&&millis<100000000000L)millis*=1000L;
      if(millis>0){TextView time=new TextView(a);time.setTag("justmax_exact_time");time.setText(new SimpleDateFormat("HH:mm:ss",Locale.getDefault()).format(new Date(millis)));time.setTextSize(10);time.setTextColor(0xffc7cbd6);time.setPadding(5,2,5,2);time.setBackground(bg(0xdd171b25));
       FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.END);lp.setMargins(0,0,dp(a,7),dp(a,5));host.addView(time,lp);}
    }
    long userId=model.b;
    if(prefs.getBoolean("message_badges",true)&&userId>0&&host.findViewWithTag("justmax_msg_badge")==null)loadBadge(a,host,userId);
   }
  }catch(Throwable ignored){}
 }
 private static FrameLayout findFrame(View v){if(v instanceof FrameLayout)return (FrameLayout)v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){FrameLayout f=findFrame(g.getChildAt(i));if(f!=null)return f;}}return null;}
 private static int dp(Activity a,int n){return (int)(n*a.getResources().getDisplayMetrics().density+.5f);}
 private static GradientDrawable bg(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(20);return d;}
 private static void loadBadge(Activity a,FrameLayout host,long id){
  new Thread(()->{HttpURLConnection c=null;try{
   c=(HttpURLConnection)new URL("https://justmax-29d6c-default-rtdb.firebaseio.com/badges/"+id+".json").openConnection();c.setConnectTimeout(4000);c.setReadTimeout(4000);
   BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream()));StringBuilder b=new StringBuilder();String line;while((line=r.readLine())!=null)b.append(line);r.close();
   String raw=b.toString().trim(),role=raw;if(raw.startsWith("{")){JSONObject o=new JSONObject(raw);role=o.optString("badge",o.optString("role",o.optString("type","")));}
   role=role.replace("\"","").trim().toLowerCase(Locale.ROOT);
   final String label,color; if(role.equals("developer")){label="👑";color="#FFD166";}else if(role.equals("tester")){label="💻";color="#64B5F6";}else if(role.equals("friend")){label="♟";color="#70D6A5";}else return;
   final String badge=label;final int tint=Color.parseColor(color);
   a.runOnUiThread(()->{try{if(host.getParent()==null||host.findViewWithTag("justmax_msg_badge")!=null)return;TextView v=new TextView(a);v.setTag("justmax_msg_badge");v.setText(badge);v.setTextSize(11);v.setTextColor(tint);v.setTypeface(null,Typeface.BOLD);v.setPadding(5,1,5,1);v.setBackground(bg(0xdd171b25));FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.END);lp.setMargins(0,dp(a,4),dp(a,6),0);host.addView(v,lp);}catch(Throwable ignored){}});
  }catch(Throwable ignored){}finally{if(c!=null)c.disconnect();}}).start();
 }
}