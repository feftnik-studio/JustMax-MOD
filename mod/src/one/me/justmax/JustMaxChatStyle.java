package one.me.justmax;
import android.app.AlertDialog;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.content.SharedPreferences;

public final class JustMaxChatStyle {
  private JustMaxChatStyle() {}
  private static int dp(one.me.chatscreen.ChatScreen s,int n){return (int)(n*s.getActivity().getResources().getDisplayMetrics().density+0.5f);}
  public static void attach(one.me.chatscreen.ChatScreen screen) {
    try {
      final long chatId=screen.getArgs().getLong("id",-1L);
      if(chatId<=0)return;
      final SharedPreferences prefs=screen.getActivity().getSharedPreferences("justmax",0);
      final String key="chat_bg_"+chatId;
      final View main=screen.getView().findViewById(0x7f09021c);
      if(main!=null)main.setBackgroundColor(prefs.getInt(key,0xff10131b));
      View root=screen.getView();
      if(!(root instanceof ViewGroup))return;
      ViewGroup group=(ViewGroup)root;
      if(group.findViewWithTag("justmax_chat_style")!=null)return;
      TextView button=new TextView(screen.getActivity());
      button.setTag("justmax_chat_style");button.setText("✦");button.setTextSize(20);
      button.setTextColor(Color.WHITE);button.setGravity(Gravity.CENTER);
      button.setBackgroundColor(0xff30364a);button.setElevation(dp(screen,6));
      button.setOnLongClickListener(v->{new AlertDialog.Builder(screen.getActivity()).setTitle("ID чата").setMessage(String.valueOf(chatId)).setPositiveButton("ОК",null).show();return true;});
      button.setOnClickListener(v->new AlertDialog.Builder(screen.getActivity())
        .setTitle("Обои JustMax")
        .setItems(new String[]{"Графит","Чёрный","Фиолетовый","Синий","Зелёный"},(d,w)->{
          int[] colors={0xff10131b,0xff050608,0xff21183a,0xff14253c,0xff102b25};
          prefs.edit().putInt(key,colors[w]).apply();
          if(main!=null)main.setBackgroundColor(colors[w]);
        }).show());
      FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(dp(screen,46),dp(screen,46),Gravity.BOTTOM|Gravity.END);
      lp.setMargins(0,0,dp(screen,14),dp(screen,90));
      group.addView(button,lp);
      screen.getView().addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
        public void onViewAttachedToWindow(View v){}
        public void onViewDetachedFromWindow(View v){try{group.removeView(button);}catch(Exception ignored){}}
      });
    }catch(Exception ignored){}
  }
}