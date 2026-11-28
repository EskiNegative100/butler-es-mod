package mxmod;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public final class Gen {
    public static final int MAX_NEW = 6;
    private static final int PER_MESSAGE = 1500;
    private static final int TOTAL = 24000;

    private Gen() {
    }

    public static final class Line {
        public final boolean bot;
        public final String text;

        public Line(boolean z6, String str) {
            this.bot = z6;
            this.text = str;
        }
    }

    public static List<List<Line>> batches(List<Line> list) {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        int i7 = 0;
        ArrayList arrayList3 = arrayList2;
        for (Line line : list) {
            int min = Math.min((line.text == null ? "" : line.text.trim()).length(), 1503) + 60;
            if (!arrayList3.isEmpty() && i7 + min > TOTAL) {
                arrayList.add(arrayList3);
                arrayList3 = new ArrayList();
                i7 = 0;
            }
            arrayList3.add(line);
            i7 += min;
        }
        if (!arrayList3.isEmpty()) {
            arrayList.add(arrayList3);
        }
        return arrayList;
    }

    public static String systemPrompt() {
        return "You keep the long-term memory of a roleplay or story chat. From the new messages, write short memory cards for facts the story must not forget later: events that happened, promises and decisions, relationships and how they changed, secrets, injuries, places, objects that matter. Skip small talk, style, and anything already covered by an existing card. Write every card in the same language the chat is written in, in plain past or present tense, no more than 350 characters, and name the characters. Answer with a JSON array only, no other text, at most 6 items, each {\"title\": short title, \"text\": the memory, \"type\": one of plot|fact|relationship|event, \"characters\": comma-separated names}. If nothing is worth remembering, answer [].";
    }

    public static String userPrompt(String str, String str2, List<String> list, List<Line> list2) {
        StringBuilder sb = new StringBuilder();
        sb.append("Character: ").append(str == null ? "" : str).append('\n');
        StringBuilder append = sb.append("Player: ");
        if (str2 == null || str2.length() == 0) {
            str2 = "the user";
        }
        append.append(str2).append('\n');
        if (!list.isEmpty()) {
            sb.append("\nExisting memory cards (do not repeat them):\n");
            int i7 = 0;
            for (String str3 : list) {
                int i8 = i7 + 1;
                if (i7 >= 80) {
                    break;
                }
                sb.append("- ").append(str3).append('\n');
                i7 = i8;
            }
        }
        ArrayList arrayList = new ArrayList();
        int size = list2.size() - 1;
        int i9 = 0;
        while (size >= 0) {
            Line line = list2.get(size);
            String trim = line.text == null ? "" : line.text.trim();
            if (trim.length() > PER_MESSAGE) {
                trim = trim.substring(0, PER_MESSAGE) + "...";
            }
            String sb2 = new StringBuilder().append(line.bot ? "[" + (str == null ? "Character" : str) + "] " : "[Player] ").append(trim).toString();
            if (sb2.length() + i9 > TOTAL && !arrayList.isEmpty()) {
                break;
            }
            arrayList.add(0, sb2);
            size--;
            i9 += sb2.length();
        }
        sb.append("\nNew messages:\n");
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            sb.append((String) it.next()).append("\n\n");
        }
        return sb.toString();
    }

    public static List<Card> parse(String str, int i7) {
        ArrayList arrayList = new ArrayList();
        if (str != null) {
            int indexOf = str.indexOf(91);
            int lastIndexOf = str.lastIndexOf(93);
            if (indexOf >= 0 && lastIndexOf > indexOf) {
                try {
                    JSONArray jSONArray = new JSONArray(str.substring(indexOf, lastIndexOf + 1));
                    for (int i8 = 0; i8 < jSONArray.length() && arrayList.size() < 6; i8++) {
                        JSONObject optJSONObject = jSONArray.optJSONObject(i8);
                        if (optJSONObject != null) {
                            Card card = new Card();
                            card.title = Card.clip(optJSONObject.optString("title", ""), 80);
                            card.text = Card.clip(optJSONObject.optString("text", ""), Card.MAX_TEXT);
                            if (card.text.length() != 0) {
                                if (card.title.length() == 0) {
                                    card.title = Card.clip(card.text, 40);
                                }
                                card.type = Card.cleanType(optJSONObject.optString("type", "plot"));
                                if (card.type.equals("custom")) {
                                    card.type = "plot";
                                }
                                card.characters = Card.clip(optJSONObject.optString("characters", ""), 120);
                                card.turn = i7;
                                card.auto = true;
                                arrayList.add(card);
                            }
                        }
                    }
                } catch (Throwable th) {
                }
            }
        }
        return arrayList;
    }

    public static String endpoint(String str) {
        String trim = str == null ? "" : str.trim();
        while (trim.endsWith("/")) {
            trim = trim.substring(0, trim.length() - 1);
        }
        return (trim.length() == 0 || trim.endsWith("/chat/completions")) ? trim : trim + "/chat/completions";
    }

    public static String complete(String str, String str2, String str3, String str4, String str5) throws Exception {
        String endpoint = endpoint(str);
        if (endpoint.length() == 0) {
            throw new Exception("no URL");
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("model", str3);
        jSONObject.put("temperature", 0.3d);
        JSONArray jSONArray = new JSONArray();
        jSONArray.put(new JSONObject().put("role", "system").put("content", str4));
        jSONArray.put(new JSONObject().put("role", "user").put("content", str5));
        jSONObject.put("messages", jSONArray);
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(endpoint).openConnection();
        try {
            httpURLConnection.setConnectTimeout(20000);
            httpURLConnection.setReadTimeout(120000);
            httpURLConnection.setRequestMethod("POST");
            httpURLConnection.setDoOutput(true);
            httpURLConnection.setRequestProperty("Content-Type", "application/json");
            if (str2 != null && str2.trim().length() > 0) {
                httpURLConnection.setRequestProperty("Authorization", "Bearer " + str2.trim());
            }
            OutputStream outputStream = httpURLConnection.getOutputStream();
            outputStream.write(jSONObject.toString().getBytes("UTF-8"));
            outputStream.close();
            int responseCode = httpURLConnection.getResponseCode();
            InputStream errorStream = responseCode >= 400 ? httpURLConnection.getErrorStream() : httpURLConnection.getInputStream();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            if (errorStream != null) {
                byte[] bArr = new byte[8192];
                while (true) {
                    int read = errorStream.read(bArr);
                    if (read <= 0) {
                        break;
                    }
                    byteArrayOutputStream.write(bArr, 0, read);
                }
                errorStream.close();
            }
            String str6 = new String(byteArrayOutputStream.toByteArray(), "UTF-8");
            if (responseCode >= 400) {
                throw new Exception("HTTP " + responseCode + ": " + (str6.length() > 160 ? str6.substring(0, 160) : str6));
            }
            JSONObject jSONObject2 = new JSONObject(str6);
            Ctx.fromUsage(str3, jSONObject2, (str5 != null ? str5.length() : 0) + (str4 == null ? 0 : str4.length()));
            return jSONObject2.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
        } finally {
            httpURLConnection.disconnect();
        }
    }
}
