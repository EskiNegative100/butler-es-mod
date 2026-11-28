package mxmod;

import android.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import mxmod.Env;
import mxmod.GraphView;

/* loaded from: classes2.dex */
public class MatrixActivity extends Activity {
    private int cAccent;
    private int cBg;
    private int cCard;
    private int cSub;
    private int cText;
    private long chatId;
    private Spinner chatSpin;
    private GraphView graph;
    private LinearLayout graphBar;
    private Button graphBtn;
    private boolean graphMode;
    private TextView legend;
    private LinearLayout list;
    private ScrollView listScroll;
    private Switch master;
    private boolean night;
    private EditText search;
    private Button snapBtn;
    private TextView status;
    private List<Env.ChatRef> chats = new ArrayList();
    private List<Card> cards = new ArrayList();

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
        this.cAccent = Color.parseColor("#7C6CF0");
        setContentView(buildUi());
        loadChats();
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
        linearLayout.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: mxmod.MatrixActivity.1
            @Override // android.view.View.OnApplyWindowInsetsListener
            public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                view.setPadding(dp, dp + windowInsets.getSystemWindowInsetTop(), dp, dp + windowInsets.getSystemWindowInsetBottom());
                return windowInsets;
            }
        });
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.addView(tv("Memory Matrix", 22.0f, this.cText, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(btn(s("Contexto", "Context"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MatrixActivity.this.startActivity(new Intent(MatrixActivity.this, (Class<?>) CtxActivity.class));
            }
        }));
        this.master = new Switch(this);
        this.master.setChecked(Env.enabled());
        this.master.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: mxmod.MatrixActivity.3
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z6) {
                Env.setEnabled(z6);
                MatrixActivity.this.refresh();
            }
        });
        linearLayout2.addView(this.master);
        linearLayout.addView(linearLayout2);
        TextView tv = tv(s("Se añade al resumen normal de cada chat. Apagado, Butler funciona exactamente como siempre.", "Added on top of each chat's normal summary. Off, Butler works exactly as before."), 12.0f, this.cSub, false);
        tv.setPadding(0, dp(2.0f), 0, dp(8.0f));
        linearLayout.addView(tv);
        this.chatSpin = new Spinner(this);
        linearLayout.addView(this.chatSpin);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        linearLayout3.addView(btn(s("+ Nueva", "+ New"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MatrixActivity.this.editCard(null);
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout3.addView(btn(s("Generar", "Generate"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MatrixActivity.this.generateNow();
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.graphBtn = btn(s("Grafo", "Graph"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MatrixActivity.this.toggleGraph();
            }
        });
        linearLayout3.addView(this.graphBtn, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout3.addView(btn(s("Ajustes", "Settings"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MatrixActivity.this.settings();
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(linearLayout3);
        this.search = new EditText(this);
        this.search.setHint(s("Buscar…", "Search…"));
        this.search.setSingleLine(true);
        this.search.setTextColor(this.cText);
        this.search.setHintTextColor(this.cSub);
        this.search.addTextChangedListener(new TextWatcher() { // from class: mxmod.MatrixActivity.8
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i7, int i8, int i9) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i7, int i8, int i9) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                MatrixActivity.this.refresh();
            }
        });
        linearLayout.addView(this.search);
        this.graphBar = new LinearLayout(this);
        this.graphBar.setOrientation(0);
        this.graphBar.setVisibility(8);
        this.graphBar.addView(btn(s("Auto-ordenar", "Auto layout"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MatrixActivity.this.graph.autoLayout();
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.snapBtn = btn(s("Cuadrícula: no", "Grid: off"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MatrixActivity.this.graph.setSnap(!MatrixActivity.this.graph.snapOn());
                MatrixActivity.this.snapBtn.setText(MatrixActivity.this.graph.snapOn() ? MatrixActivity.s("Cuadrícula: sí", "Grid: on") : MatrixActivity.s("Cuadrícula: no", "Grid: off"));
            }
        });
        this.graphBar.addView(this.snapBtn, new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.graphBar.addView(btn(s("Centrar", "Fit"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MatrixActivity.this.graph.fit();
            }
        }), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(this.graphBar);
        this.legend = tv("", 12.0f, this.cSub, false);
        this.legend.setPadding(0, dp(6.0f), 0, 0);
        this.legend.setText(legendText());
        this.legend.setVisibility(8);
        linearLayout.addView(this.legend);
        this.status = tv("", 12.0f, this.cSub, false);
        this.status.setPadding(0, dp(6.0f), 0, dp(6.0f));
        linearLayout.addView(this.status);
        FrameLayout frameLayout = new FrameLayout(this);
        this.listScroll = new ScrollView(this);
        this.list = new LinearLayout(this);
        this.list.setOrientation(1);
        this.listScroll.addView(this.list, new ViewGroup.LayoutParams(-1, -2));
        frameLayout.addView(this.listScroll, new FrameLayout.LayoutParams(-1, -1));
        this.graph = new GraphView(this);
        this.graph.setColors(this.cBg, this.cText, this.cSub);
        this.graph.setEmptyText(s("Aún no hay tarjetas. Crea una con + Nueva o con Generar.", "No cards yet. Add one with + New or Generate."));
        this.graph.setVisibility(8);
        this.graph.setListener(new GraphView.Listener() { // from class: mxmod.MatrixActivity.12
            @Override // mxmod.GraphView.Listener
            public void onCard(Card card) {
                MatrixActivity.this.editCard(card);
            }

            @Override // mxmod.GraphView.Listener
            public void onMoved(Map<String, float[]> map) {
                if (MatrixActivity.this.chatId != 0) {
                    Env.store().savePos(MatrixActivity.this.chatId, map);
                }
            }
        });
        frameLayout.addView(this.graph, new FrameLayout.LayoutParams(-1, -1));
        linearLayout.addView(frameLayout, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        return linearLayout;
    }

    private void loadChats() {
        int i7 = 0;
        this.chats = Env.chats();
        if (this.chats.isEmpty()) {
            this.status.setText(s("No pude leer los chats de Butler. Abre Butler, entra a un chat y vuelve aquí.", "Could not read Butler's chats. Open Butler, enter a chat and come back."));
            this.chatSpin.setVisibility(8);
            return;
        }
        ArrayList arrayList = new ArrayList();
        long lastChat = getIntent().getBooleanExtra("fromChat", false) ? 0L : Env.lastChat();
        int i8 = 0;
        while (true) {
            int i9 = i7;
            if (i8 < this.chats.size()) {
                Env.ChatRef chatRef = this.chats.get(i8);
                String str = chatRef.name;
                if (chatRef.persona.length() > 0) {
                    str = str + "  ·  " + chatRef.persona;
                }
                arrayList.add(str);
                i7 = chatRef.id == lastChat ? i8 : i9;
                i8++;
            } else {
                ArrayAdapter arrayAdapter = new ArrayAdapter(this, R.layout.simple_spinner_item, arrayList);
                arrayAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item);
                this.chatSpin.setAdapter((SpinnerAdapter) arrayAdapter);
                this.chatSpin.setSelection(i9);
                this.chatId = this.chats.get(i9).id;
                this.chatSpin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: mxmod.MatrixActivity.13
                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i10, long j7) {
                        MatrixActivity.this.chatId = ((Env.ChatRef) MatrixActivity.this.chats.get(i10)).id;
                        Env.setLastChat(MatrixActivity.this.chatId);
                        MatrixActivity.this.reload();
                    }

                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onNothingSelected(AdapterView<?> adapterView) {
                    }
                });
                reload();
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reload() {
        this.cards = Env.store().load(this.chatId);
        this.graph.clear();
        refresh();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toggleGraph() {
        this.graphMode = !this.graphMode;
        this.listScroll.setVisibility(this.graphMode ? 8 : 0);
        this.graph.setVisibility(this.graphMode ? 0 : 8);
        this.graphBar.setVisibility(this.graphMode ? 0 : 8);
        this.legend.setVisibility(this.graphMode ? 0 : 8);
        this.graphBtn.setText(this.graphMode ? s("Lista", "List") : s("Grafo", "Graph"));
        refresh();
    }

    private List<String> graphNames() {
        ArrayList arrayList = new ArrayList();
        for (Env.ChatRef chatRef : this.chats) {
            if (chatRef.id == this.chatId) {
                if (chatRef.character.trim().length() > 0) {
                    arrayList.add(chatRef.character);
                }
                if (chatRef.persona.trim().length() > 0) {
                    arrayList.add(chatRef.persona);
                }
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void persist() {
        try {
            Env.store().save(this.chatId, this.cards);
        } catch (Throwable th) {
            Toast.makeText(this, s("No pude guardar: ", "Could not save: ") + th.getMessage(), 1).show();
        }
        refresh();
    }

    private CharSequence legendText() {
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        for (int i7 = 0; i7 < Card.TYPES.length; i7++) {
            if (i7 > 0) {
                spannableStringBuilder.append((CharSequence) "   ");
            }
            swatch(spannableStringBuilder, "■", GraphView.typeColor(Card.TYPES[i7]));
            spannableStringBuilder.append(' ').append((CharSequence) typeLabel(Card.TYPES[i7]));
        }
        spannableStringBuilder.append('\n');
        swatch(spannableStringBuilder, "●", -11751558);
        spannableStringBuilder.append(' ').append((CharSequence) s("Personaje", "Character")).append((CharSequence) "   ");
        swatch(spannableStringBuilder, "●", -10929);
        spannableStringBuilder.append(' ').append((CharSequence) s("Fijada (punto amarillo en la tarjeta)", "Pinned (yellow dot on the card)"));
        spannableStringBuilder.append('\n').append((CharSequence) s("Difuminada: inactiva o fuera de la búsqueda. Cada línea une una tarjeta con los personajes que nombra. Toca un personaje para resaltar sus tarjetas.", "Faded: inactive, or outside the search. Each line links a card to the characters it names. Tap a character to highlight its cards."));
        return spannableStringBuilder;
    }

    private static void swatch(SpannableStringBuilder spannableStringBuilder, String str, int i7) {
        int length = spannableStringBuilder.length();
        spannableStringBuilder.append((CharSequence) str);
        spannableStringBuilder.setSpan(new ForegroundColorSpan(i7), length, spannableStringBuilder.length(), 33);
    }

    private String typeLabel(String str) {
        return str.equals("plot") ? s("Trama", "Plot") : str.equals("fact") ? s("Dato", "Fact") : str.equals("relationship") ? s("Relación", "Relationship") : str.equals("event") ? s("Evento", "Event") : s("Otra", "Custom");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refresh() {
        int i7;
        if (this.list != null) {
            this.list.removeAllViews();
            String lowerCase = this.search.getText().toString().trim().toLowerCase(Locale.ROOT);
            ArrayList arrayList = new ArrayList();
            for (Card card : this.cards) {
                if (lowerCase.length() == 0 || card.title.toLowerCase(Locale.ROOT).contains(lowerCase) || card.text.toLowerCase(Locale.ROOT).contains(lowerCase) || card.characters.toLowerCase(Locale.ROOT).contains(lowerCase)) {
                    arrayList.add(card);
                }
            }
            Collections.sort(arrayList, new Comparator<Card>() { // from class: mxmod.MatrixActivity.14
                @Override // java.util.Comparator
                public int compare(Card card2, Card card3) {
                    if (card2.pinned != card3.pinned) {
                        return card2.pinned ? -1 : 1;
                    }
                    if (card2.turn != card3.turn) {
                        return card2.turn >= card3.turn ? -1 : 1;
                    }
                    if (card2.id >= card3.id) {
                        return card2.id > card3.id ? -1 : 0;
                    }
                    return 1;
                }
            });
            Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                this.list.addView(cardView((Card) it.next()));
            }
            if (this.graphMode && this.chatId != 0) {
                this.graph.setQuery(lowerCase);
                this.graph.setData(this.cards, graphNames(), Env.store().loadPos(this.chatId));
            }
            int i8 = 0;
            Iterator<Card> it2 = this.cards.iterator();
            while (true) {
                i7 = i8;
                if (!it2.hasNext()) {
                    break;
                } else {
                    i8 = it2.next().active ? i7 + 1 : i7;
                }
            }
            this.status.setText(this.cards.size() + s(" tarjetas · ", " cards · ") + i7 + s(" activas · ", " active · ") + Store.pinnedCount(this.cards) + s(" fijadas · ~", " pinned · ~") + Compose.block(this.cards, Env.budget()).length() + s(" caracteres al prompt", " characters in the prompt") + (this.master.isChecked() ? "" : s("  (apagado)", "  (off)")));
        }
    }

    private View cardView(final Card card) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(this.cCard);
        gradientDrawable.setCornerRadius(dp(12.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setPadding(dp(12.0f), dp(10.0f), dp(12.0f), dp(4.0f));
        linearLayout.setAlpha(card.active ? 1.0f : 0.55f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(10.0f);
        linearLayout.setLayoutParams(layoutParams);
        linearLayout.addView(tv((card.pinned ? "📌 " : "") + (card.title.length() > 0 ? card.title : s("(sin título)", "(untitled)")), 16.0f, this.cText, true));
        StringBuilder sb = new StringBuilder(typeLabel(card.type));
        if (card.turn > 0) {
            sb.append(" · ").append(s("msg ", "msg ")).append(card.turn);
        }
        if (card.auto) {
            sb.append(" · IA");
        }
        if (!card.active) {
            sb.append(" · ").append(s("inactiva", "inactive"));
        }
        if (card.characters.length() > 0) {
            sb.append(" · ").append(card.characters);
        }
        linearLayout.addView(tv(sb.toString(), 12.0f, this.cSub, false));
        TextView tv = tv(card.text, 14.0f, this.cText, false);
        tv.setPadding(0, dp(6.0f), 0, dp(2.0f));
        linearLayout.addView(tv);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.addView(btn(card.pinned ? s("Quitar pin", "Unpin") : s("Fijar", "Pin"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.15
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!card.pinned && Store.pinnedCount(MatrixActivity.this.cards) >= 12) {
                    Toast.makeText(MatrixActivity.this, MatrixActivity.s("Máximo de tarjetas fijadas: ", "Pin limit: ") + 12 + MatrixActivity.s(". Demasiadas confunden a la IA.", ". Too many confuse the AI."), 1).show();
                    return;
                }
                card.pinned = card.pinned ? false : true;
                MatrixActivity.this.persist();
            }
        }));
        linearLayout2.addView(btn(card.active ? s("Desactivar", "Disable") : s("Activar", "Enable"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.16
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                card.active = !card.active;
                MatrixActivity.this.persist();
            }
        }));
        linearLayout2.addView(btn(s("Editar", "Edit"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.17
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MatrixActivity.this.editCard(card);
            }
        }));
        linearLayout2.addView(btn(s("Borrar", "Delete"), new View.OnClickListener() { // from class: mxmod.MatrixActivity.18
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MatrixActivity.this.confirmDelete(card);
            }
        }));
        linearLayout.addView(linearLayout2);
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDelete(final Card card) {
        new AlertDialog.Builder(this).setMessage(s("¿Borrar esta tarjeta?", "Delete this card?")).setNegativeButton(s("Cancelar", "Cancel"), (DialogInterface.OnClickListener) null).setPositiveButton(s("Borrar", "Delete"), new DialogInterface.OnClickListener() { // from class: mxmod.MatrixActivity.19
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i7) {
                MatrixActivity.this.cards.remove(card);
                MatrixActivity.this.persist();
            }
        }).show();
    }

    private EditText field(String str, String str2, int i7, boolean z6) {
        EditText editText = new EditText(this);
        editText.setHint(str);
        editText.setText(str2);
        editText.setTextColor(this.cText);
        editText.setHintTextColor(this.cSub);
        editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(i7)});
        if (z6) {
            editText.setInputType(147457);
            editText.setMinLines(3);
            editText.setGravity(48);
        }
        return editText;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void editCard(Card card) {
        if (this.chatId != 0) {
            final boolean z6 = card == null;
            final Card card2 = z6 ? new Card() : card;
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(dp(20.0f), dp(8.0f), dp(20.0f), 0);
            final EditText field = field(s("Título", "Title"), card2.title, 80, false);
            final EditText field2 = field(s("Qué debe recordar la IA (máx. 1000)", "What the AI should remember (max 1000)"), card2.text, Card.MAX_TEXT, true);
            final Spinner spinner = new Spinner(this);
            ArrayList arrayList = new ArrayList();
            int i7 = 0;
            for (int i8 = 0; i8 < Card.TYPES.length; i8++) {
                arrayList.add(typeLabel(Card.TYPES[i8]));
                if (Card.TYPES[i8].equals(card2.type)) {
                    i7 = i8;
                }
            }
            ArrayAdapter arrayAdapter = new ArrayAdapter(this, R.layout.simple_spinner_item, arrayList);
            arrayAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter((SpinnerAdapter) arrayAdapter);
            spinner.setSelection(i7);
            final EditText field3 = field(s("Personajes (separados por coma)", "Characters (comma separated)"), card2.characters, 120, false);
            final EditText field4 = field(s("Mensaje del chat (opcional)", "Chat message number (optional)"), card2.turn > 0 ? String.valueOf(card2.turn) : "", 6, false);
            field4.setInputType(2);
            final CheckBox checkBox = new CheckBox(this);
            checkBox.setText(s("Fijada (siempre en el prompt)", "Pinned (always in the prompt)"));
            checkBox.setTextColor(this.cText);
            checkBox.setChecked(card2.pinned);
            final CheckBox checkBox2 = new CheckBox(this);
            checkBox2.setText(s("Activa", "Active"));
            checkBox2.setTextColor(this.cText);
            checkBox2.setChecked(card2.active);
            linearLayout.addView(field);
            linearLayout.addView(field2);
            linearLayout.addView(spinner);
            linearLayout.addView(field3);
            linearLayout.addView(field4);
            linearLayout.addView(checkBox);
            linearLayout.addView(checkBox2);
            ScrollView scrollView = new ScrollView(this);
            scrollView.addView(linearLayout);
            final AlertDialog create = new AlertDialog.Builder(this).setTitle(z6 ? s("Nueva tarjeta", "New card") : s("Editar tarjeta", "Edit card")).setView(scrollView).setNegativeButton(s("Cancelar", "Cancel"), (DialogInterface.OnClickListener) null).setPositiveButton(s("Guardar", "Save"), (DialogInterface.OnClickListener) null).create();
            create.setOnShowListener(new DialogInterface.OnShowListener() { // from class: mxmod.MatrixActivity.20
                @Override // android.content.DialogInterface.OnShowListener
                public void onShow(DialogInterface dialogInterface) {
                    create.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: mxmod.MatrixActivity.20.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            int i9;
                            String clip = Card.clip(field2.getText().toString(), Card.MAX_TEXT);
                            if (clip.length() == 0) {
                                field2.setError(MatrixActivity.s("Escribe algo", "Write something"));
                                return;
                            }
                            if ((checkBox.isChecked() && checkBox2.isChecked()) && ((!card2.pinned || !card2.active) && Store.pinnedCount(MatrixActivity.this.cards) >= 12)) {
                                Toast.makeText(MatrixActivity.this, MatrixActivity.s("Máximo de tarjetas fijadas: ", "Pin limit: ") + 12, 1).show();
                                return;
                            }
                            if (z6 && MatrixActivity.this.cards.size() >= 500) {
                                Toast.makeText(MatrixActivity.this, MatrixActivity.s("Máximo de tarjetas: ", "Card limit: ") + 500, 1).show();
                                return;
                            }
                            card2.title = Card.clip(field.getText().toString(), 80);
                            if (card2.title.length() == 0) {
                                card2.title = Card.clip(clip, 40);
                            }
                            card2.text = clip;
                            card2.type = Card.TYPES[spinner.getSelectedItemPosition()];
                            card2.characters = Card.clip(field3.getText().toString(), 120);
                            try {
                                i9 = Integer.parseInt(field4.getText().toString().trim());
                            } catch (Throwable th) {
                                i9 = 0;
                            }
                            card2.turn = Math.max(0, i9);
                            card2.pinned = checkBox.isChecked();
                            card2.active = checkBox2.isChecked();
                            if (z6) {
                                card2.id = Store.nextId(MatrixActivity.this.cards);
                                card2.createdAt = System.currentTimeMillis();
                                MatrixActivity.this.cards.add(card2);
                            }
                            create.dismiss();
                            MatrixActivity.this.persist();
                        }
                    });
                }
            });
            create.show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void settings() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(20.0f), dp(8.0f), dp(20.0f), 0);
        final CheckBox checkBox = new CheckBox(this);
        checkBox.setText(s("Crear tarjetas automáticamente", "Create cards automatically"));
        checkBox.setTextColor(this.cText);
        checkBox.setChecked(Env.auto());
        final EditText field = field(s("Cada cuántos mensajes, tuyos + respuestas (6–500)", "Every how many messages, yours + replies (6–500)"), String.valueOf(Env.every()), 3, false);
        field.setInputType(2);
        final EditText field2 = field("URL (https://…/v1)", Env.url(), 300, false);
        final EditText field3 = field("API key", Env.key(), 300, false);
        field3.setInputType(129);
        final EditText field4 = field(s("Modelo", "Model"), Env.model(), 120, false);
        final EditText field5 = field(s("Máx. caracteres al prompt (500–20000)", "Max prompt characters (500–20000)"), String.valueOf(Env.budget()), 5, false);
        field5.setInputType(2);
        TextView tv = tv(s("Las tarjetas automáticas las escribe un modelo compatible con OpenAI (chat/completions) que pongas aquí. Es independiente del modelo con el que juegas y gasta tokens de esa cuenta. Los mensajes del chat se envían a ese endpoint.", "Automatic cards are written by an OpenAI-compatible (chat/completions) model you set here. It is separate from the model you play with and spends that account's tokens. Chat messages are sent to that endpoint."), 12.0f, this.cSub, false);
        tv.setPadding(0, dp(8.0f), 0, 0);
        linearLayout.addView(checkBox);
        linearLayout.addView(field);
        linearLayout.addView(field2);
        linearLayout.addView(field3);
        linearLayout.addView(field4);
        linearLayout.addView(field5);
        linearLayout.addView(tv);
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout);
        new AlertDialog.Builder(this).setTitle(s("Ajustes de Memory Matrix", "Memory Matrix settings")).setView(scrollView).setNegativeButton(s("Cancelar", "Cancel"), (DialogInterface.OnClickListener) null).setPositiveButton(s("Guardar", "Save"), new DialogInterface.OnClickListener() { // from class: mxmod.MatrixActivity.21
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i7) {
                Env.setAuto(checkBox.isChecked());
                try {
                    Env.setEvery(Integer.parseInt(field.getText().toString().trim()));
                } catch (Throwable th) {
                }
                try {
                    Env.setBudget(Integer.parseInt(field5.getText().toString().trim()));
                } catch (Throwable th2) {
                }
                Env.setApi(field2.getText().toString(), field3.getText().toString(), field4.getText().toString());
                MatrixActivity.this.refresh();
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void generateNow() {
        if (this.chatId != 0) {
            if (!Env.apiReady()) {
                Toast.makeText(this, s("Primero pon la URL y el modelo en Ajustes.", "Set the URL and model in Settings first."), 1).show();
                settings();
            } else {
                final long j7 = this.chatId;
                Toast.makeText(this, Env.generate(j7, true, new Env.Done() { // from class: mxmod.MatrixActivity.22
                    @Override // mxmod.Env.Done
                    public void done(int i7, String str) {
                        if (!MatrixActivity.this.isFinishing()) {
                            if (i7 < 0) {
                                Toast.makeText(MatrixActivity.this, MatrixActivity.s("Falló: ", "Failed: ") + str, 1).show();
                                return;
                            }
                            Toast.makeText(MatrixActivity.this, i7 > 0 ? MatrixActivity.s("Tarjetas nuevas: ", "New cards: ") + i7 : MatrixActivity.s("No hay nada nuevo que recordar.", "Nothing new to remember."), 1).show();
                            if (j7 == MatrixActivity.this.chatId) {
                                MatrixActivity.this.reload();
                            }
                        }
                    }
                }) ? s("Generando tarjetas…", "Writing cards…") : s("Ya hay una generación en curso.", "A run is already going."), 0).show();
            }
        }
    }
}
