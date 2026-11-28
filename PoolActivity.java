package com.cherry.butler.es;

import android.R;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.cherry.butler.es.Pool;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class PoolActivity extends Activity {
    private LinearLayout body;
    private int cAccent;
    private int cBg;
    private int cCard;
    private int cSub;
    private int cText;
    private boolean night;

    private int dp(float f7) {
        return (int) TypedValue.applyDimension(1, f7, getResources().getDisplayMetrics());
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        this.night = (getResources().getConfiguration().uiMode & 48) == 32;
        setTheme(this.night ? R.style.Theme.Material.NoActionBar : R.style.Theme.Material.Light.NoActionBar);
        super.onCreate(bundle);
        Pool.init(getApplicationContext());
        this.cBg = this.night ? Color.parseColor("#121212") : Color.parseColor("#FFFFFF");
        this.cCard = this.night ? Color.parseColor("#1F1F23") : Color.parseColor("#F1F1F4");
        this.cText = this.night ? Color.parseColor("#EDEDED") : Color.parseColor("#141414");
        this.cSub = this.night ? Color.parseColor("#A0A0A8") : Color.parseColor("#5C5C66");
        this.cAccent = Color.parseColor("#7C6CF0");
        setContentView(buildUi());
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        render();
    }

    private TextView tv(String str, float f7, int i7, boolean z6) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(f7);
        textView.setTextColor(i7);
        if (z6) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return textView;
    }

    private View buildUi() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(this.cBg);
        final int dp = dp(16.0f);
        linearLayout.setPadding(dp, dp, dp, dp);
        linearLayout.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.cherry.butler.es.PoolActivity.1
            @Override // android.view.View.OnApplyWindowInsetsListener
            public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                view.setPadding(dp, dp + windowInsets.getSystemWindowInsetTop(), dp, dp + windowInsets.getSystemWindowInsetBottom());
                return windowInsets;
            }
        });
        linearLayout.addView(tv("Model pools", 22.0f, this.cText, true));
        TextView tv = tv("Choose which of your proxy presets handle each task. Tick none to keep the model chosen in Settings, tick one to always use it, tick several to take turns between them.", 12.0f, this.cSub, false);
        tv.setPadding(0, dp(2.0f), 0, dp(10.0f));
        linearLayout.addView(tv);
        ScrollView scrollView = new ScrollView(this);
        this.body = new LinearLayout(this);
        this.body.setOrientation(1);
        scrollView.addView(this.body, new ViewGroup.LayoutParams(-1, -2));
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        return linearLayout;
    }

    private LinearLayout card() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(this.cCard);
        gradientDrawable.setCornerRadius(dp(14.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(10.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(12.0f);
        linearLayout.setLayoutParams(layoutParams);
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void render() {
        this.body.removeAllViews();
        List<Pool.Preset> known = Pool.known();
        if (known.isEmpty()) {
            LinearLayout card = card();
            card.addView(tv("No proxy presets loaded yet", 15.0f, this.cText, true));
            TextView tv = tv("Butler reads your presets from your JanitorAI account when you open Settings › Model. Open that screen once, then come back here.", 13.0f, this.cSub, false);
            tv.setPadding(0, dp(4.0f), 0, dp(4.0f));
            card.addView(tv);
            this.body.addView(card);
        }
        section(0, "Write for me", "The models that write your turn when you use Write for me.", known);
        section(1, "Summaries", "The models that write the chat summary (the memory), including when it is compacted.", known);
        section(2, "Agent mode", "The models that check and fix replies in Agent mode (the one Settings calls “Checks use”). The first draft still comes from the chat’s own model.", known);
        TextView tv2 = tv("Presets come from your account. Add or edit them in Settings › Model; a new one shows up here after Butler reloads that screen.", 11.0f, this.cSub, false);
        tv2.setPadding(dp(2.0f), 0, dp(2.0f), dp(16.0f));
        this.body.addView(tv2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String status(int i7) {
        return i7 == 0 ? "Off · uses the model chosen in Settings" : i7 == 1 ? "Always uses this preset" : "Taking turns between " + i7 + " presets";
    }

    private void section(final int i7, String str, String str2, List<Pool.Preset> list) {
        LinearLayout card = card();
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.addView(tv(str, 17.0f, this.cText, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button button = new Button(this, null, R.attr.borderlessButtonStyle);
        button.setText("Clear");
        button.setAllCaps(false);
        button.setTextSize(13.0f);
        button.setTextColor(this.cAccent);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.cherry.butler.es.PoolActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Pool.setSelected(i7, new ArrayList());
                PoolActivity.this.render();
            }
        });
        linearLayout.addView(button);
        card.addView(linearLayout);
        TextView tv = tv(str2, 12.0f, this.cSub, false);
        tv.setPadding(0, 0, 0, dp(4.0f));
        card.addView(tv);
        final List<String> selected = Pool.selected(i7);
        final TextView tv2 = tv(status(selected.size()), 12.0f, this.cAccent, true);
        tv2.setPadding(0, dp(2.0f), 0, dp(4.0f));
        card.addView(tv2);
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (Pool.Preset preset : list) {
            arrayList.add(preset.id);
            String str3 = preset.name.length() > 0 ? preset.name : "Untitled preset";
            if (preset.model.length() > 0) {
                str3 = str3 + "  ·  " + preset.model;
            }
            arrayList2.add(str3);
        }
        if (!list.isEmpty()) {
            for (String str4 : selected) {
                if (!arrayList.contains(str4)) {
                    arrayList.add(str4);
                    arrayList2.add("Missing preset (no longer on your account)");
                }
            }
        }
        for (int i8 = 0; i8 < arrayList.size(); i8++) {
            final String str5 = (String) arrayList.get(i8);
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText((CharSequence) arrayList2.get(i8));
            checkBox.setTextSize(14.0f);
            checkBox.setTextColor(this.cText);
            checkBox.setButtonTintList(ColorStateList.valueOf(this.cAccent));
            checkBox.setChecked(selected.contains(str5));
            checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.cherry.butler.es.PoolActivity.3
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton compoundButton, boolean z6) {
                    if (!z6) {
                        selected.remove(str5);
                    } else if (!selected.contains(str5)) {
                        selected.add(str5);
                    }
                    Pool.setSelected(i7, selected);
                    tv2.setText(PoolActivity.status(selected.size()));
                }
            });
            card.addView(checkBox);
        }
        this.body.addView(card);
    }
}
