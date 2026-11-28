package mxmod;

import F3.c0;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import mxmod.GraphModel;

/* loaded from: classes2.dex */
public class GraphView extends View {
    static final int CHAR_COLOR = -11751558;
    static final int PIN_COLOR = -10929;
    private int cBg;
    private int cSub;
    private int cText;
    private float downX;
    private float downY;
    private GraphModel.Node dragNode;
    private String emptyText;
    private final Paint fill;
    private boolean fitPending;
    private float lastX;
    private float lastY;
    private boolean laying;
    private final Paint line;
    private Listener listener;
    private boolean[] litNow;
    private final RectF mini;
    private GraphModel model;
    private boolean moved;
    private boolean panning;
    private String query;
    private final RectF rect;
    private float scale;
    private final ScaleGestureDetector scaler;
    private GraphModel.Node selected;
    private final int slop;
    private boolean snap;
    private float tx;
    private final Paint txt;
    private float ty;
    private final Handler ui;

    public interface Listener {
        void onCard(Card card);

        void onMoved(Map<String, float[]> map);
    }

    public GraphView(Context context) {
        super(context);
        this.model = new GraphModel();
        this.scale = 1.0f;
        this.fitPending = true;
        this.query = "";
        this.ui = new Handler(Looper.getMainLooper());
        this.emptyText = "";
        this.cBg = -15592942;
        this.cText = -1184275;
        this.cSub = -6250328;
        this.fill = new Paint(1);
        this.line = new Paint(1);
        this.txt = new Paint(1);
        this.rect = new RectF();
        this.mini = new RectF();
        this.litNow = new boolean[0];
        this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
        this.line.setStyle(Paint.Style.STROKE);
        this.txt.setTextAlign(Paint.Align.CENTER);
        this.scaler = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() { // from class: mxmod.GraphView.1
            @Override // android.view.ScaleGestureDetector.SimpleOnScaleGestureListener, android.view.ScaleGestureDetector.OnScaleGestureListener
            public boolean onScale(ScaleGestureDetector scaleGestureDetector) {
                float max = Math.max(0.12f, Math.min(3.5f, GraphView.this.scale * scaleGestureDetector.getScaleFactor()));
                float f7 = max / GraphView.this.scale;
                GraphView.this.tx = scaleGestureDetector.getFocusX() - ((scaleGestureDetector.getFocusX() - GraphView.this.tx) * f7);
                GraphView.this.ty = scaleGestureDetector.getFocusY() - (f7 * (scaleGestureDetector.getFocusY() - GraphView.this.ty));
                GraphView.this.scale = max;
                GraphView.this.invalidate();
                return true;
            }
        });
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setEmptyText(String str) {
        this.emptyText = str;
    }

    public void setColors(int i7, int i8, int i9) {
        this.cBg = i7;
        this.cText = i8;
        this.cSub = i9;
    }

    public void setSnap(boolean z6) {
        this.snap = z6;
    }

    public boolean snapOn() {
        return this.snap;
    }

    public void setQuery(String str) {
        this.query = str == null ? "" : str.trim().toLowerCase(Locale.ROOT);
        invalidate();
    }

    public void clear() {
        this.model = new GraphModel();
        this.selected = null;
        this.fitPending = true;
        invalidate();
    }

    public void setData(List<Card> list, List<String> list2, Map<String, float[]> map) {
        HashMap hashMap = new HashMap(map);
        hashMap.putAll(this.model.positions());
        String str = this.selected == null ? null : this.selected.key;
        GraphModel build = GraphModel.build(list, list2, hashMap);
        this.selected = null;
        if (str != null) {
            for (GraphModel.Node node : build.nodes) {
                if (node.key.equals(str)) {
                    this.selected = node;
                }
            }
        }
        Iterator<GraphModel.Node> it = build.nodes.iterator();
        boolean z6 = false;
        while (it.hasNext()) {
            z6 = !it.next().placed ? true : z6;
        }
        this.model = build;
        if (z6) {
            runLayout(build, false, 90);
        }
        invalidate();
    }

    public void autoLayout() {
        runLayout(this.model, true, 160);
        this.fitPending = true;
    }

    private void runLayout(final GraphModel graphModel, final boolean z6, final int i7) {
        if (graphModel.nodes.size() <= 150) {
            graphModel.layout(z6, i7);
            afterLayout(graphModel);
        } else if (!this.laying) {
            this.laying = true;
            Thread thread = new Thread(new Runnable() { // from class: mxmod.GraphView.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        graphModel.layout(z6, i7);
                    } catch (Throwable th) {
                    }
                    GraphView.this.ui.post(new Runnable() { // from class: mxmod.GraphView.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            GraphView.this.laying = false;
                            GraphView.this.afterLayout(graphModel);
                        }
                    });
                }
            }, "mxmod-layout");
            thread.setDaemon(true);
            thread.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void afterLayout(GraphModel graphModel) {
        if (graphModel == this.model) {
            if (this.listener != null) {
                this.listener.onMoved(graphModel.positions());
            }
            invalidate();
        }
    }

    public void fit() {
        float f7 = 1.0E9f;
        if (!this.model.nodes.isEmpty() && getWidth() != 0) {
            Iterator<GraphModel.Node> it = this.model.nodes.iterator();
            float f8 = -1.0E9f;
            float f9 = -1.0E9f;
            float f10 = 1.0E9f;
            while (true) {
                float f11 = f7;
                if (it.hasNext()) {
                    GraphModel.Node next = it.next();
                    f7 = Math.min(f11, next.f22986x - (next.f22985w / 2.0f));
                    f9 = Math.max(f9, next.f22986x + (next.f22985w / 2.0f));
                    f10 = Math.min(f10, next.f22987y - (next.f22984h / 2.0f));
                    f8 = Math.max(f8, (next.f22984h / 2.0f) + next.f22987y);
                } else {
                    float max = Math.max(1.0f, f9 - f11);
                    float max2 = Math.max(1.0f, f8 - f10);
                    float dp = dp(24.0f);
                    this.scale = Math.max(0.12f, Math.min(1.5f, Math.min((getWidth() - (2.0f * dp)) / max, (getHeight() - (dp * 2.0f)) / max2)));
                    this.tx = (getWidth() / 2.0f) - (((max / 2.0f) + f11) * this.scale);
                    this.ty = (getHeight() / 2.0f) - (((max2 / 2.0f) + f10) * this.scale);
                    this.fitPending = false;
                    invalidate();
                    return;
                }
            }
        }
    }

    private float dp(float f7) {
        return TypedValue.applyDimension(1, f7, getResources().getDisplayMetrics());
    }

    private void computeLit() {
        int size = this.model.nodes.size();
        if (this.litNow.length != size) {
            this.litNow = new boolean[size];
        }
        boolean[] zArr = new boolean[size];
        if (this.selected == null) {
            Arrays.fill(zArr, true);
        } else {
            int indexOf = this.model.nodes.indexOf(this.selected);
            if (indexOf >= 0) {
                zArr[indexOf] = true;
            }
            for (int[] iArr : this.model.edges) {
                if (iArr[0] == indexOf) {
                    zArr[iArr[1]] = true;
                } else if (iArr[1] == indexOf) {
                    zArr[iArr[0]] = true;
                }
            }
        }
        for (int i7 = 0; i7 < size; i7++) {
            this.litNow[i7] = zArr[i7] && matches(this.model.nodes.get(i7));
        }
    }

    private boolean matches(GraphModel.Node node) {
        if (this.query.length() == 0) {
            return true;
        }
        if (node.isChar) {
            return node.name.toLowerCase(Locale.ROOT).contains(this.query);
        }
        Card card = node.card;
        return card.title.toLowerCase(Locale.ROOT).contains(this.query) || card.text.toLowerCase(Locale.ROOT).contains(this.query) || card.characters.toLowerCase(Locale.ROOT).contains(this.query);
    }

    static int typeColor(String str) {
        if ("plot".equals(str)) {
            return -8622864;
        }
        if ("fact".equals(str)) {
            return -12737063;
        }
        if ("relationship".equals(str)) {
            return -1741942;
        }
        return "event".equals(str) ? -1005493 : -7696488;
    }

    private String fitText(String str, float f7) {
        int breakText = this.txt.breakText(str, true, f7, null);
        return breakText >= str.length() ? str : str.substring(0, Math.max(0, breakText - 1)) + "…";
    }

    @Override // android.view.View
    protected void onSizeChanged(int i7, int i8, int i9, int i10) {
        if (this.fitPending) {
            fit();
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        boolean z6;
        int i7;
        canvas.drawColor(this.cBg);
        if (this.fitPending && getWidth() > 0 && !this.model.nodes.isEmpty() && !this.laying) {
            fit();
        }
        boolean z7 = true;
        Iterator<GraphModel.Node> it = this.model.nodes.iterator();
        while (true) {
            z6 = z7;
            if (!it.hasNext()) {
                break;
            } else {
                z7 = !it.next().isChar ? false : z6;
            }
        }
        if (z6 && this.emptyText.length() > 0) {
            this.txt.setColor(this.cSub);
            this.txt.setTextSize(dp(14.0f));
            canvas.drawText(this.emptyText, getWidth() / 2.0f, (getHeight() / 2.0f) + dp(80.0f), this.txt);
        }
        computeLit();
        canvas.save();
        canvas.translate(this.tx, this.ty);
        canvas.scale(this.scale, this.scale);
        this.line.setStrokeWidth(1.6f / this.scale);
        for (int[] iArr : this.model.edges) {
            GraphModel.Node node = this.model.nodes.get(iArr[0]);
            GraphModel.Node node2 = this.model.nodes.get(iArr[1]);
            this.line.setColor(this.litNow[iArr[0]] && this.litNow[iArr[1]] ? -2003133784 : 513448616);
            canvas.drawLine(node.f22986x, node.f22987y, node2.f22986x, node2.f22987y, this.line);
        }
        boolean z8 = this.scale >= 0.45f;
        int i8 = 0;
        while (true) {
            int i9 = i8;
            if (i9 < this.model.nodes.size()) {
                GraphModel.Node node3 = this.model.nodes.get(i9);
                boolean z9 = this.litNow[i9];
                if (z9) {
                    i7 = (node3.isChar || node3.card.active) ? 255 : 110;
                } else {
                    i7 = 45;
                }
                this.fill.setStyle(Paint.Style.FILL);
                if (node3.isChar) {
                    this.fill.setColor(CHAR_COLOR);
                    this.fill.setAlpha(i7);
                    canvas.drawCircle(node3.f22986x, node3.f22987y, 30.0f, this.fill);
                    if (node3 == this.selected) {
                        this.line.setColor(this.cText);
                        this.line.setStrokeWidth(3.0f / this.scale);
                        canvas.drawCircle(node3.f22986x, node3.f22987y, 34.0f, this.line);
                    }
                    if (z8 && z9) {
                        this.txt.setColor(-16248051);
                        this.txt.setFakeBoldText(true);
                        this.txt.setTextSize(12.0f);
                        canvas.drawText(fitText(node3.name, 54.0f), node3.f22986x, node3.f22987y + 4.0f, this.txt);
                        this.txt.setFakeBoldText(false);
                    }
                } else {
                    this.rect.set(node3.f22986x - (node3.f22985w / 2.0f), node3.f22987y - (node3.f22984h / 2.0f), node3.f22986x + (node3.f22985w / 2.0f), node3.f22987y + (node3.f22984h / 2.0f));
                    this.fill.setColor(typeColor(node3.card.type));
                    this.fill.setAlpha(i7);
                    canvas.drawRoundRect(this.rect, 12.0f, 12.0f, this.fill);
                    if (node3.card.pinned) {
                        this.fill.setColor(PIN_COLOR);
                        this.fill.setAlpha(i7);
                        canvas.drawCircle(this.rect.right - 9.0f, this.rect.top + 9.0f, 5.0f, this.fill);
                    }
                    if (z8 && z9) {
                        this.txt.setColor(-1);
                        this.txt.setFakeBoldText(true);
                        this.txt.setTextSize(13.0f);
                        canvas.drawText(fitText(node3.card.title.length() > 0 ? node3.card.title : node3.card.text, node3.f22985w - 16.0f), node3.f22986x, node3.f22987y + 5.0f, this.txt);
                        this.txt.setFakeBoldText(false);
                    }
                }
                i8 = i9 + 1;
            } else {
                canvas.restore();
                drawMinimap(canvas);
                return;
            }
        }
    }

    private void drawMinimap(Canvas canvas) {
        int i7 = 0;
        if (!this.model.nodes.isEmpty()) {
            float dp = dp(110.0f);
            float dp2 = dp(80.0f);
            float dp3 = dp(8.0f);
            this.mini.set((getWidth() - dp) - dp3, (getHeight() - dp2) - dp3, getWidth() - dp3, getHeight() - dp3);
            this.fill.setStyle(Paint.Style.FILL);
            this.fill.setColor(this.cBg);
            this.fill.setAlpha(210);
            canvas.drawRoundRect(this.mini, 8.0f, 8.0f, this.fill);
            this.line.setStrokeWidth(1.0f);
            this.line.setColor(this.cSub);
            canvas.drawRoundRect(this.mini, 8.0f, 8.0f, this.line);
            float[] bounds = bounds();
            float min = Math.min((dp - 12.0f) / (bounds[2] - bounds[0]), (dp2 - 12.0f) / (bounds[3] - bounds[1]));
            float f7 = ((dp / 2.0f) + this.mini.left) - (((bounds[0] + bounds[2]) / 2.0f) * min);
            float f8 = (this.mini.top + (dp2 / 2.0f)) - (((bounds[1] + bounds[3]) / 2.0f) * min);
            while (true) {
                int i8 = i7;
                if (i8 >= this.model.nodes.size()) {
                    break;
                }
                GraphModel.Node node = this.model.nodes.get(i8);
                this.fill.setColor(node.isChar ? CHAR_COLOR : typeColor(node.card.type));
                this.fill.setAlpha((this.litNow.length <= i8 || !this.litNow[i8]) ? 60 : 255);
                canvas.drawCircle((node.f22986x * min) + f7, (node.f22987y * min) + f8, node.isChar ? 3.5f : 2.5f, this.fill);
                i7 = i8 + 1;
            }
            this.rect.set(Math.max(this.mini.left, (((0.0f - this.tx) / this.scale) * min) + f7), Math.max(this.mini.top, (((0.0f - this.ty) / this.scale) * min) + f8), Math.min(this.mini.right, (((getWidth() - this.tx) / this.scale) * min) + f7), Math.min(this.mini.bottom, f8 + (min * ((getHeight() - this.ty) / this.scale))));
            this.line.setColor(this.cText);
            if (this.rect.right <= this.rect.left || this.rect.bottom <= this.rect.top) {
                return;
            }
            canvas.drawRect(this.rect, this.line);
        }
    }

    private float[] bounds() {
        float f7;
        float f8 = 1.0E9f;
        Iterator<GraphModel.Node> it = this.model.nodes.iterator();
        float f9 = -1.0E9f;
        float f10 = -1.0E9f;
        float f11 = 1.0E9f;
        while (true) {
            f7 = f8;
            if (!it.hasNext()) {
                break;
            }
            GraphModel.Node next = it.next();
            f8 = Math.min(f7, next.f22986x);
            f10 = Math.max(f10, next.f22986x);
            f11 = Math.min(f11, next.f22987y);
            f9 = Math.max(f9, next.f22987y);
        }
        if (f10 - f7 < 1.0f) {
            f7 -= 1.0f;
            f10 += 1.0f;
        }
        if (f9 - f11 < 1.0f) {
            f11 -= 1.0f;
            f9 += 1.0f;
        }
        return new float[]{f7, f11, f10, f9};
    }

    private GraphModel.Node hit(float f7, float f8) {
        float f9 = (f7 - this.tx) / this.scale;
        float f10 = (f8 - this.ty) / this.scale;
        for (int size = this.model.nodes.size() - 1; size >= 0; size--) {
            GraphModel.Node node = this.model.nodes.get(size);
            if (node.isChar) {
                float f11 = f9 - node.f22986x;
                float f12 = f10 - node.f22987y;
                if ((f11 * f11) + (f12 * f12) <= 900.0f) {
                    return node;
                }
            } else if (Math.abs(f9 - node.f22986x) <= node.f22985w / 2.0f && Math.abs(f10 - node.f22987y) <= node.f22984h / 2.0f) {
                return node;
            }
        }
        return null;
    }

    private void recenterFromMinimap(float f7, float f8) {
        float[] bounds = bounds();
        float width = this.mini.width();
        float height = this.mini.height();
        float min = Math.min((width - 12.0f) / (bounds[2] - bounds[0]), (height - 12.0f) / (bounds[3] - bounds[1]));
        float f9 = ((width / 2.0f) + this.mini.left) - (((bounds[0] + bounds[2]) / 2.0f) * min);
        float f10 = (f8 - (((height / 2.0f) + this.mini.top) - (((bounds[3] + bounds[1]) / 2.0f) * min))) / min;
        this.tx = (getWidth() / 2.0f) - (((f7 - f9) / min) * this.scale);
        this.ty = (getHeight() / 2.0f) - (f10 * this.scale);
        invalidate();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        this.scaler.onTouchEvent(motionEvent);
        if (this.scaler.isInProgress()) {
            this.dragNode = null;
            this.panning = false;
            this.moved = true;
        } else {
            switch (motionEvent.getActionMasked()) {
                case 0:
                    getParent().requestDisallowInterceptTouchEvent(true);
                    float x6 = motionEvent.getX();
                    this.lastX = x6;
                    this.downX = x6;
                    float y6 = motionEvent.getY();
                    this.lastY = y6;
                    this.downY = y6;
                    this.moved = false;
                    if (this.mini.contains(this.downX, this.downY) && !this.model.nodes.isEmpty()) {
                        recenterFromMinimap(this.downX, this.downY);
                        this.dragNode = null;
                        this.panning = false;
                        this.moved = true;
                        break;
                    } else {
                        this.dragNode = hit(this.downX, this.downY);
                        this.panning = this.dragNode == null;
                        break;
                    }
                    break;
                case 1:
                    if (!this.moved) {
                        GraphModel.Node hit = hit(motionEvent.getX(), motionEvent.getY());
                        if (hit == null) {
                            this.selected = null;
                        } else if (hit.isChar) {
                            if (this.selected == hit) {
                                hit = null;
                            }
                            this.selected = hit;
                        } else if (this.listener != null) {
                            this.listener.onCard(hit.card);
                        }
                        invalidate();
                    } else if (this.dragNode != null) {
                        if (this.snap) {
                            this.dragNode.f22986x = GraphModel.snap(this.dragNode.f22986x, 40.0f);
                            this.dragNode.f22987y = GraphModel.snap(this.dragNode.f22987y, 40.0f);
                            invalidate();
                        }
                        if (this.listener != null) {
                            this.listener.onMoved(this.model.positions());
                        }
                    }
                    this.dragNode = null;
                    this.panning = false;
                    break;
                case 2:
                    if (motionEvent.getPointerCount() == 1) {
                        float x7 = motionEvent.getX();
                        float y7 = motionEvent.getY();
                        if (this.mini.contains(this.downX, this.downY) && this.moved && this.dragNode == null && !this.panning) {
                            recenterFromMinimap(x7, y7);
                            break;
                        } else {
                            if (!this.moved && Math.hypot(x7 - this.downX, y7 - this.downY) > this.slop) {
                                this.moved = true;
                            }
                            if (this.moved) {
                                float f7 = x7 - this.lastX;
                                float f8 = y7 - this.lastY;
                                if (this.dragNode != null) {
                                    GraphModel.Node node = this.dragNode;
                                    node.f22986x = (f7 / this.scale) + node.f22986x;
                                    GraphModel.Node node2 = this.dragNode;
                                    node2.f22987y = (f8 / this.scale) + node2.f22987y;
                                } else if (this.panning) {
                                    this.tx = f7 + this.tx;
                                    this.ty += f8;
                                }
                                invalidate();
                            }
                            this.lastX = x7;
                            this.lastY = y7;
                            break;
                        }
                    }
                    break;
                case 3:
                    this.dragNode = null;
                    this.panning = false;
                    break;
                case c0.CATALOGUE_NAME_FIELD_NUMBER /* 5 */:
                    this.moved = true;
                    this.dragNode = null;
                    this.panning = false;
                    break;
                case Gen.MAX_NEW /* 6 */:
                    int i7 = motionEvent.getActionIndex() == 0 ? 1 : 0;
                    this.lastX = motionEvent.getX(i7);
                    this.lastY = motionEvent.getY(i7);
                    this.moved = true;
                    this.panning = true;
                    this.dragNode = null;
                    break;
            }
        }
        return true;
    }
}
