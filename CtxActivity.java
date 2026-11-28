package mxmod;

import android.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import java.util.Locale;
import mxmod.Ctx;

/* loaded from: classes2.dex */
public class CtxActivity extends Activity {
    private int cAccent;
    private int cBg;
    private int cCard;
    private int cSub;
    private int cText;
    private int cTrack;
    private LinearLayout list;
    private boolean night;
    private Button sliderBtn;

    /* JADX INFO: Access modifiers changed from: private */
    public static String s(String str, String str2) {
        return Env.t(str, str2);
    }

    private int dp(float f7) {
        return (int) TypedValue.applyDimension(1, f7, getResources().getDisplayMetrics());
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        this.night = (getResources().getConfiguration().uiMode & 48) == 32;
        setTheme(this.night ? R.style.Theme.Material.NoActionBar : R.style.Theme.Material.Light.NoActionBar);
        super.onCreate(bundle);
        Env.init(getApplicationContext());
        this.cBg = this.night ? Color.parseColor("#121212") : Color.parseColor("#FFFFFF");
        this.cCard = this.night ? Color.parseColor("#1F1F23") : Color.parseColor("#F1F1F4");
        this.cText = this.night ? Color.parseColor("#EDEDED") : Color.parseColor("#141414");
        this.cSub = this.night ? Color.parseColor("#A0A0A8") : Color.parseColor("#5C5C66");
        this.cTrack = this.night ? Color.parseColor("#34343B") : Color.parseColor("#D6D6DC");
        this.cAccent = Color.parseColor("#7C6CF0");
        setContentView(buildUi());
        render();
        if (Ctx.catalogStale()) {
            refreshCatalog(false);
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.list != null) {
            render();
        }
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

    private Button btn(String str, View.OnClickListener onClickListener) {
        Button button = new Button(this, null, R.attr.borderlessButtonStyle);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextSize(13.0f);
        button.setTextColor(this.cAccent);
        button.setOnClickListener(onClickListener);
        return button;
    }

    private View buildUi() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(this.cBg);
        final int dp = dp(16.0f);
        linearLayout.setPadding(dp, dp, dp, dp);
        linearLayout.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: mxmod.CtxActivity.1
            @Override // android.view.View.OnApplyWindowInsetsListener
            public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                view.setPadding(dp, dp + windowInsets.getSystemWindowInsetTop(), dp, dp + windowInsets.getSystemWindowInsetBottom());
                return windowInsets;
            }
        });
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.addView(tv(s("Contexto", "Context"), 22.0f, this.cText, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(btn(s("Actualizar", "Refresh"), new View.OnClickListener() { // from class: mxmod.CtxActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CtxActivity.this.render();
                CtxActivity.this.refreshCatalog(true);
            }
        }));
        linearLayout.addView(linearLayout2);
        TextView tv = tv(s("Cuánto contexto usó cada modelo frente a su ventana real. El % de Janitor es un porcentaje de tu slider Context.", "How much context each model has used against its real window. Janitor's % is a share of your Context slider."), 12.0f, this.cSub, false);
        tv.setPadding(0, dp(2.0f), 0, dp(4.0f));
        linearLayout.addView(tv);
        this.sliderBtn = btn("", new View.OnClickListener() { // from class: mxmod.CtxActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CtxActivity.this.editSlider();
            }
        });
        this.sliderBtn.setGravity(8388627);
        linearLayout.addView(this.sliderBtn);
        ScrollView scrollView = new ScrollView(this);
        this.list = new LinearLayout(this);
        this.list.setOrientation(1);
        scrollView.addView(this.list);
        linearLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void render() {
        this.list.removeAllViews();
        this.sliderBtn.setText(s("Slider Context: ", "Context slider: ") + fmt(Ctx.slider()) + " ✎");
        section(s("Chat (medidor de Janitor)", "Chat (Janitor's meter)"));
        row(s("Última generación", "Last generation"), "", "chat", -1, "");
        String[] strArr = {s("Escribir", "Write"), s("Memoria", "Memory"), s("Agente", "Agent")};
        List<Ctx.Preset> known = Ctx.known();
        for (int i7 = 0; i7 < 3; i7++) {
            section(s("Pool · ", "Pool · ") + strArr[i7]);
            List<String> selected = Ctx.selected(i7);
            if (selected.isEmpty()) {
                this.list.addView(note(s("Sin modelos en este pool.", "No models in this pool.")));
            } else {
                for (String str : selected) {
                    Ctx.Preset preset = null;
                    for (Ctx.Preset preset2 : known) {
                        if (!preset2.id.equals(str)) {
                            preset2 = preset;
                        }
                        preset = preset2;
                    }
                    row((preset == null || preset.name.length() <= 0) ? str : preset.name, preset != null ? preset.model : "", Ctx.key(str, i7), i7, str);
                }
            }
        }
        section("Memory Matrix");
        String model = Env.model();
        row(model.length() > 0 ? model : s("(sin configurar)", "(not set)"), model, "mm", -2, "");
        String[] split = Ctx.diagnostics().split("\\|", -1);
        if (split.length >= 6) {
            TextView tv = tv(s("Diagnóstico · elecciones W/M/A: ", "Diagnostics · picks W/M/A: ") + split[0] + s(" · enviadas: ", " · sent: ") + split[1] + s(" (del pool: ", " (from pool: ") + split[2] + ") · usage: " + split[3] + (split[4].length() > 0 ? s("\núltimo modelo enviado: ", "\nlast model sent: ") + split[4] : "") + (split[5].length() > 0 ? s("\nsin pool que coincida: ", "\nno matching pool pick: ") + split[5] : ""), 11.0f, this.cSub, false);
            tv.setPadding(dp(4.0f), dp(6.0f), 0, dp(16.0f));
            this.list.addView(tv);
        }
    }

    private void row(String str, final String str2, String str3, int i7, String str4) {
        int i8;
        Ctx.Win window = Ctx.window(str2);
        Ctx.Reading reading = Ctx.get(str3);
        int slider = Ctx.slider();
        long j7 = -1;
        if (reading != null) {
            if (reading.tokens >= 0) {
                j7 = reading.tokens;
            } else if (reading.pct >= 0) {
                j7 = Math.round((reading.pct * slider) / 100.0d);
            }
        }
        StringBuilder sb = new StringBuilder();
        if (str2.length() > 0) {
            sb.append(s("Ventana: ", "Window: "));
            if (window.size > 0) {
                sb.append(fmt(window.size)).append(" tokens (").append(srcLabel(window.src)).append(")");
            } else {
                sb.append(s("desconocida · toca para fijarla", "unknown · tap to set it"));
            }
        } else if (i7 == -1) {
            sb.append(s("Modelo no identificado: solo se conoce el % del slider.", "Model not identified: only the slider % is known."));
        }
        StringBuilder sb2 = new StringBuilder();
        float f7 = 0.0f;
        int parseColor = Color.parseColor("#4CAF50");
        String str5 = "";
        if (j7 >= 0) {
            if (window.size > 0 && str2.length() > 0) {
                double d4 = (100.0d * j7) / window.size;
                f7 = (float) Math.min(1.0d, j7 / window.size);
                sb2.append(s("Usado ≈ ", "Used ≈ ")).append(fmt(j7)).append(" (").append(String.format(Locale.US, "%.1f", Double.valueOf(d4))).append("%)").append(s(" · quedan ≈ ", " · left ≈ ")).append(fmt(Math.max(0L, window.size - j7)));
                if (d4 >= 90.0d) {
                    parseColor = Color.parseColor("#E53935");
                } else if (d4 >= 70.0d) {
                    parseColor = Color.parseColor("#FB8C00");
                }
            } else {
                sb2.append(s("Usado ≈ ", "Used ≈ ")).append(fmt(j7)).append(" tokens");
                if (reading != null && reading.pct >= 0) {
                    f7 = reading.pct / 100.0f;
                    if (reading.pct >= 90) {
                        parseColor = Color.parseColor("#E53935");
                    } else if (reading.pct >= 70) {
                        parseColor = Color.parseColor("#FB8C00");
                    }
                }
            }
            if (reading != null && reading.src.equals("janitor")) {
                sb2.append("\n").append(s("Janitor: ", "Janitor: ")).append(reading.pct).append(s("% de tu slider (", "% of your slider (")).append(fmt(slider)).append(")");
                if (window.size > 0 && str2.length() > 0 && slider > window.size) {
                    sb2.append("\n⚠ ").append(s("Tu slider supera la ventana de este modelo.", "Your slider is larger than this model's window."));
                }
            }
            str5 = readingSrc(reading) + " · " + ago(reading.at);
            i8 = parseColor;
        } else {
            sb2.append(s("Aún sin lectura: aparece la próxima vez que este rol use este modelo.", "No reading yet: shows the next time this role uses this model."));
            if (i7 >= 0 && str4.length() > 0) {
                long usedAt = Ctx.usedAt(i7, str4);
                if (usedAt > 0) {
                    str5 = s("elegido ", "picked ") + ago(usedAt);
                    i8 = parseColor;
                }
            }
            i8 = parseColor;
        }
        View.OnClickListener onClickListener = null;
        if (str2.length() > 0) {
            onClickListener = new View.OnClickListener() { // from class: mxmod.CtxActivity.4
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    CtxActivity.this.editWindow(str2);
                }
            };
        }
        this.list.addView(card(str, str2, sb.toString(), sb2.toString(), f7, i8, str5, j7 >= 0, onClickListener));
    }

    private View card(String str, String str2, String str3, String str4, float f7, int i7, String str5, boolean z6, View.OnClickListener onClickListener) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(this.cCard);
        gradientDrawable.setCornerRadius(dp(12.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(10.0f));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(8.0f);
        linearLayout.setLayoutParams(layoutParams);
        linearLayout.addView(tv(str, 15.0f, this.cText, true));
        if (str2.length() > 0 && !str2.equals(str)) {
            linearLayout.addView(tv(str2, 12.0f, this.cSub, false));
        }
        if (str3.length() > 0) {
            TextView tv = tv(str3, 13.0f, this.cText, false);
            tv.setPadding(0, dp(6.0f), 0, 0);
            linearLayout.addView(tv);
        }
        if (z6) {
            LinearLayout linearLayout2 = new LinearLayout(this);
            GradientDrawable gradientDrawable2 = new GradientDrawable();
            gradientDrawable2.setColor(this.cTrack);
            gradientDrawable2.setCornerRadius(dp(4.0f));
            linearLayout2.setBackground(gradientDrawable2);
            View view = new View(this);
            GradientDrawable gradientDrawable3 = new GradientDrawable();
            gradientDrawable3.setColor(i7);
            gradientDrawable3.setCornerRadius(dp(4.0f));
            view.setBackground(gradientDrawable3);
            linearLayout2.addView(view, new LinearLayout.LayoutParams(0, dp(8.0f), Math.max(0.0f, Math.min(1.0f, f7))));
            linearLayout2.addView(new View(this), new LinearLayout.LayoutParams(0, dp(8.0f), 1.0f - Math.max(0.0f, Math.min(1.0f, f7))));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, dp(8.0f));
            layoutParams2.topMargin = dp(8.0f);
            layoutParams2.bottomMargin = dp(6.0f);
            linearLayout.addView(linearLayout2, layoutParams2);
        }
        if (str4.length() > 0) {
            TextView tv2 = tv(str4, 13.0f, this.cText, false);
            if (!z6) {
                tv2.setPadding(0, dp(4.0f), 0, 0);
            }
            linearLayout.addView(tv2);
        }
        if (str5.length() > 0) {
            TextView tv3 = tv(str5, 11.0f, this.cSub, false);
            tv3.setPadding(0, dp(4.0f), 0, 0);
            linearLayout.addView(tv3);
        }
        if (onClickListener != null) {
            linearLayout.setOnClickListener(onClickListener);
        }
        return linearLayout;
    }

    private void section(String str) {
        TextView tv = tv(str, 13.0f, this.cAccent, true);
        tv.setPadding(0, dp(14.0f), 0, dp(6.0f));
        this.list.addView(tv);
    }

    private TextView note(String str) {
        TextView tv = tv(str, 13.0f, this.cSub, false);
        tv.setPadding(dp(4.0f), 0, 0, dp(8.0f));
        return tv;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editWindow(final String str) {
        final EditText editText = new EditText(this);
        editText.setInputType(2);
        Ctx.Win window = Ctx.window(str);
        if (window.src.equals("manual")) {
            editText.setText(String.valueOf(window.size));
        }
        editText.setHint(s("tokens, vacío = automático", "tokens, empty = automatic"));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setPadding(dp(20.0f), dp(8.0f), dp(20.0f), 0);
        linearLayout.addView(editText, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle(s("Ventana de ", "Window of ") + str).setView(linearLayout).setNegativeButton(s("Cancelar", "Cancel"), (DialogInterface.OnClickListener) null).setPositiveButton(s("Guardar", "Save"), new DialogInterface.OnClickListener() { // from class: mxmod.CtxActivity.5
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i7) {
                long j7 = 0;
                try {
                    j7 = Long.parseLong(editText.getText().toString().trim());
                } catch (Throwable th) {
                }
                Ctx.setWindow(str, j7);
                CtxActivity.this.render();
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editSlider() {
        final EditText editText = new EditText(this);
        editText.setInputType(2);
        editText.setText(String.valueOf(Ctx.slider()));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setPadding(dp(20.0f), dp(8.0f), dp(20.0f), 0);
        linearLayout.addView(editText, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle(s("Slider Context de Janitor", "Janitor's Context slider")).setMessage(s("El mismo valor que en los ajustes de generación. Sirve para convertir el % de Janitor en tokens.", "The same value as in the generation settings. Used to turn Janitor's % into tokens.")).setView(linearLayout).setNegativeButton(s("Cancelar", "Cancel"), (DialogInterface.OnClickListener) null).setPositiveButton(s("Guardar", "Save"), new DialogInterface.OnClickListener() { // from class: mxmod.CtxActivity.6
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i7) {
                try {
                    Ctx.setSlider(Integer.parseInt(editText.getText().toString().trim()));
                } catch (Throwable th) {
                }
                CtxActivity.this.render();
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshCatalog(final boolean z6) {
        new Thread(new Runnable() { // from class: mxmod.CtxActivity.7
            @Override // java.lang.Runnable
            public void run() {
                final boolean refreshCatalog = Ctx.refreshCatalog();
                CtxActivity.this.runOnUiThread(new Runnable() { // from class: mxmod.CtxActivity.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!CtxActivity.this.isFinishing()) {
                            if (refreshCatalog) {
                                CtxActivity.this.render();
                            }
                            if (z6) {
                                Toast.makeText(CtxActivity.this, refreshCatalog ? CtxActivity.s("Catálogo de ventanas actualizado", "Window catalog updated") : CtxActivity.s("No pude bajar el catálogo", "Could not download the catalog"), 0).show();
                            }
                        }
                    }
                });
            }
        }).start();
    }

    private static String fmt(long j7) {
        return String.format(Locale.US, "%,d", Long.valueOf(j7));
    }

    private String srcLabel(String str) {
        return str.equals("manual") ? s("manual", "manual") : str.equals("catalog") ? s("catálogo", "catalog") : str.equals("catalog~") ? s("catálogo, nombre cercano", "catalog, closest name") : s("estimada por familia", "family estimate");
    }

    private String readingSrc(Ctx.Reading reading) {
        return reading.src.equals("usage") ? s("tokens reales del proveedor", "provider's real tokens") : reading.src.equals("est") ? s("estimado por el tamaño de lo enviado", "estimate from the size of what was sent") : s("% de Janitor", "Janitor's %");
    }

    private String ago(long j7) {
        long currentTimeMillis = System.currentTimeMillis() - j7;
        return currentTimeMillis < 60000 ? s("ahora", "just now") : currentTimeMillis < 3600000 ? (currentTimeMillis / 60000) + s(" min", " min ago") : currentTimeMillis < 86400000 ? (currentTimeMillis / 3600000) + s(" h", " h ago") : (currentTimeMillis / 86400000) + s(" d", " d ago");
    }
}
