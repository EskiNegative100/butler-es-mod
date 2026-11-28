package mxmod;

import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class Card {
    public static final int MAX_TEXT = 1000;
    public static final int MAX_TITLE = 80;
    public static final String[] TYPES = {"plot", "fact", "relationship", "event", "custom"};
    public boolean auto;
    public long createdAt;
    public long id;
    public boolean pinned;
    public int turn;
    public String title = "";
    public String text = "";
    public String type = "plot";
    public String characters = "";
    public boolean active = true;

    public static String clip(String str, int i7) {
        if (str == null) {
            return "";
        }
        String trim = str.trim();
        return trim.length() > i7 ? trim.substring(0, i7) : trim;
    }

    public static String cleanType(String str) {
        if (str != null) {
            String lowerCase = str.trim().toLowerCase(Locale.ROOT);
            for (String str2 : TYPES) {
                if (str2.equals(lowerCase)) {
                    return str2;
                }
            }
        }
        return "custom";
    }

    public JSONObject toJson() throws JSONException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("id", this.id);
        jSONObject.put("title", this.title);
        jSONObject.put("text", this.text);
        jSONObject.put("type", this.type);
        jSONObject.put("characters", this.characters);
        jSONObject.put("turn", this.turn);
        jSONObject.put("pinned", this.pinned);
        jSONObject.put("active", this.active);
        jSONObject.put("auto", this.auto);
        jSONObject.put("createdAt", this.createdAt);
        return jSONObject;
    }

    public static Card fromJson(JSONObject jSONObject) {
        Card card = new Card();
        card.id = jSONObject.optLong("id");
        card.title = clip(jSONObject.optString("title", ""), 80);
        card.text = clip(jSONObject.optString("text", ""), MAX_TEXT);
        card.type = cleanType(jSONObject.optString("type", "custom"));
        card.characters = clip(jSONObject.optString("characters", ""), 120);
        card.turn = Math.max(0, jSONObject.optInt("turn", 0));
        card.pinned = jSONObject.optBoolean("pinned", false);
        card.active = jSONObject.optBoolean("active", true);
        card.auto = jSONObject.optBoolean("auto", false);
        card.createdAt = jSONObject.optLong("createdAt", 0L);
        return card;
    }
}
