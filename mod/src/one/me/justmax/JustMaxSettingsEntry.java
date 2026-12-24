package one.me.justmax;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class JustMaxSettingsEntry {
  private JustMaxSettingsEntry() {}
  private static int dp(Activity a, int v) { return (int)(v * a.getResources().getDisplayMetrics().density + 0.5f); }

  public static void attach(one.me.settings.SettingsListScreen screen) {
    try {
      final Activity activity = screen.getActivity();
      final View content = screen.getView();
      if (activity == null || content == null || content.getParent() == null) return;
      ViewParent parent = content.getParent();
      if (!(parent instanceof ViewGroup)) return;
      final ViewGroup host = (ViewGroup) parent;
      if (host.findViewWithTag("justmax_settings_entry") != null) return;

      TextView button = new TextView(activity);
      button.setTag("justmax_settings_entry");
      button.setText("✦   Настройки JustMax     ›");
      button.setTextSize(15);
      button.setTextColor(Color.WHITE);
      button.setGravity(Gravity.CENTER_VERTICAL);
      button.setPadding(dp(activity,18), 0, dp(activity,18), 0);
      GradientDrawable shape = new GradientDrawable();
      shape.setColor(Color.rgb(31, 35, 48));
      shape.setCornerRadius(dp(activity,14));
      shape.setStroke(dp(activity,1), Color.rgb(75, 82, 112));
      button.setBackground(shape);
      button.setElevation(dp(activity,5));
      button.setOnClickListener(v -> {
        try {
          Intent intent = new Intent(activity, JustMaxSettingsActivity.class);
          Bundle args = screen.getArgs();
          if (args != null) intent.putExtra("account_id", args.getInt("arg_account_id_override", -1));
          activity.startActivity(intent);
        } catch (Exception ignored) {}
      });

      if (host instanceof FrameLayout) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, dp(activity,52), Gravity.TOP);
        lp.leftMargin = dp(activity,16);
        lp.rightMargin = dp(activity,16);
        lp.topMargin = dp(activity,72);
        host.addView(button, lp);
      } else if (host instanceof LinearLayout) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(activity,52));
        lp.leftMargin = dp(activity,16);
        lp.rightMargin = dp(activity,16);
        lp.bottomMargin = dp(activity,8);
        host.addView(button, 0, lp);
      } else {
        host.addView(button, new ViewGroup.LayoutParams(-1, dp(activity,52)));
      }

      content.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
        public void onViewAttachedToWindow(View v) {}
        public void onViewDetachedFromWindow(View v) {
          try { host.removeView(button); } catch (Exception ignored) {}
        }
      });
    } catch (Exception ignored) {}
  }
}
