package one.me.justmax;

import android.app.AlertDialog;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.widget.TextView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.content.SharedPreferences;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public final class JustMaxBadges {
  private JustMaxBadges() {}
  public static void attach(final one.me.profile.ProfileScreen screen) {
    try {
      final long userId = screen.getArgs().getLong("profile:id", -1L);
      if (userId <= 0) return;
      final TextView title = screen.E1();
      new Thread(() -> {
        HttpURLConnection c = null;
        try {
          URL u = new URL("https://justmax-29d6c-default-rtdb.firebaseio.com/badges/" + userId + ".json");
          c = (HttpURLConnection)u.openConnection();
          c.setConnectTimeout(5000); c.setReadTimeout(5000); c.setRequestMethod("GET");
          BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream()));
          StringBuilder body = new StringBuilder(); String line;
          while ((line = br.readLine()) != null) body.append(line);
          br.close();
          String raw = body.toString().trim();
          String role = raw;
          if (raw.startsWith("{")) {
            JSONObject o = new JSONObject(raw);
            role = o.optString("badge", o.optString("role", o.optString("type", "")));
          }
          role = role.replace("\"", "").trim().toLowerCase();
          final String badge = role;
          final String symbol, explanation;
          if ("friend".equals(badge)) {
            symbol = " ♟"; explanation = "является другом разработчика JustMax.";
          } else if ("tester".equals(badge)) {
            symbol = " 💻"; explanation = "является тестером JustMax.";
          } else if ("developer".equals(badge)) {
            symbol = " 👑"; explanation = "является разработчиком JustMax.";
          } else return;
          screen.getActivity().runOnUiThread(() -> {
            String name = title.getText() == null ? "" : title.getText().toString();
            String display = name.contains(" · ID ") ? name : name + " · ID " + userId;
            if (display.contains(symbol)) return;
            SpannableString styled = new SpannableString(display + symbol);
            styled.setSpan(new ForegroundColorSpan(0xff9ca3b5), name.length(), display.length(), 33);
            styled.setSpan(new ForegroundColorSpan(0xff35c9b8), display.length(), styled.length(), 33);
            styled.setSpan(new StyleSpan(Typeface.BOLD), display.length(), styled.length(), 33);
            title.setText(styled);
            title.setOnClickListener(v -> new AlertDialog.Builder(title.getContext())
              .setMessage(name + " " + explanation)
              .setPositiveButton("ОК", null).show());
            try {
              SharedPreferences prefs=screen.getActivity().getSharedPreferences("justmax",0);
              View phone=title.getRootView().findViewById(0x7f090a29);
              if(phone!=null && prefs.getBoolean("hide_phone",false)){
                phone.setVisibility(View.GONE);
                ViewParent vp=phone.getParent();
                if(vp instanceof ViewGroup){
                  ViewGroup parent=(ViewGroup)vp;
                  if(parent.findViewWithTag("justmax_phone_eye")==null){
                    TextView eye=new TextView(screen.getActivity());
                    eye.setTag("justmax_phone_eye");eye.setText("◉ Показать номер");eye.setTextSize(13);eye.setTextColor(0xff35c9b8);
                    eye.setPadding(12,8,12,8);
                    eye.setOnClickListener(ev->{boolean hidden=phone.getVisibility()!=View.VISIBLE;phone.setVisibility(hidden?View.VISIBLE:View.GONE);eye.setText(hidden?"◉ Скрыть номер":"◉ Показать номер");});
                    ViewGroup.LayoutParams lp=phone.getLayoutParams();
                    int index=parent.indexOfChild(phone);
                    parent.addView(eye,index+1,lp==null?new ViewGroup.LayoutParams(-2,-2):new ViewGroup.LayoutParams(lp));
                  }
                }
              }
            }catch(Exception ignored){}

          });
        } catch (Exception ignored) {
        } finally { if (c != null) c.disconnect(); }
      }).start();
    } catch (Exception ignored) {}
  }
}