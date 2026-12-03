
package com.alpha.pubg;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.content.res.ColorStateList;
import java.util.Locale;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(9, 11, 17);
    private final int PANEL = Color.rgb(22, 26, 35);
    private final int GOLD = Color.rgb(220, 178, 83);
    private final int WHITE = Color.rgb(245, 243, 235);
    private final int GRAY = Color.rgb(155, 160, 170);

    private LinearLayout content;
    private SharedPreferences prefs;

    private int speed = 1;
    private int taps = 0;

    private boolean running = false;
    private long endTime;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;

    @Override
    public void onCreate(Bundle saved) {
        super.onCreate(saved);

        setRequestedOrientation(
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        );

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        prefs = getSharedPreferences(
            "alpha_settings", MODE_PRIVATE
        );

        speed = prefs.getInt("speed", 1);

        buildLayout();
        showHome();
    }

    private int dp(float v) {
        return (int)(v * getResources()
            .getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(
        String value, int size, int color, boolean bold
    ) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }

        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private Button makeButton(String value) {
        Button b = new Button(this);

        b.setText(value);
        b.setTextColor(GOLD);
        b.setTextSize(13);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackground(shape(PANEL, 12));

        return b;
    }

    private TextView heading(String value) {
        TextView t = text(value, 23, GOLD, true);
        t.setPadding(0, dp(4), 0, dp(12));
        return t;
    }

    private TextView paragraph(String value) {
        TextView t = text(value, 14, WHITE, false);

        t.setPadding(
            dp(15), dp(13), dp(15), dp(13)
        );

        t.setBackground(shape(PANEL, 12));
        return t;
    }

    private void buildLayout() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(BG);

        LinearLayout side = column();

        side.setPadding(
            dp(12), dp(15), dp(12), dp(12)
        );

        side.setBackgroundColor(PANEL);

        TextView logo = text("ALPHA", 27, GOLD, true);
        logo.setGravity(Gravity.CENTER);

        side.addView(logo, lp(-1, dp(52)));

        TextView sub = text(
            "PUBG COMPANION", 10, GRAY, true
        );

        sub.setGravity(Gravity.CENTER);
        side.addView(sub, lp(-1, dp(25)));

        side.addView(makeNav("الرئيسية", this::showHome));
        side.addView(makeNav("الأداء", this::showPerformance));
        side.addView(makeNav("الإعدادات", this::showSettings));
        side.addView(makeNav("تدريب النقر", this::showTraining));

        View spacer = new View(this);

        side.addView(
            spacer,
            new LinearLayout.LayoutParams(1, 0, 1)
        );

        TextView version = text(
            "VERSION 1.0.0", 10, GRAY, false
        );

        version.setGravity(Gravity.CENTER);
        side.addView(version, lp(-1, dp(35)));

        root.addView(side, lp(dp(165), -1));

        ScrollView scroll = new ScrollView(this);

        content = column();

        content.setPadding(
            dp(22), dp(18), dp(22), dp(20)
        );

        scroll.addView(content);

        root.addView(
            scroll,
            new LinearLayout.LayoutParams(0, -1, 1)
        );

        setContentView(root);
    }

    private View makeNav(String label, Runnable action) {

        Button b = makeButton(label);

        b.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams p = lp(-1, dp(49));
        p.topMargin = dp(7);

        b.setOnClickListener(v -> action.run());

        return b;
    }

    private void showHome() {

        stopTraining();

        content.removeAllViews();

        content.addView(heading("مرحباً بك في ALPHA"));

        content.addView(paragraph(
            "منصة ALPHA لمعلومات الجهاز وإعداداتك الشخصية وتدريب سرعة النقر."
        ));

        addSpace(15);

        content.addView(
            text("لوحة المعلومات", 18, GOLD, true)
        );

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        row.addView(
            metric("RAM المتاحة", ram()),
            new LinearLayout.LayoutParams(0, dp(100), 1)
        );

        row.addView(
            metric("الشاشة", refresh()),
            new LinearLayout.LayoutParams(0, dp(100), 1)
        );

        row.addView(
            metric("البطارية", battery()),
            new LinearLayout.LayoutParams(0, dp(100), 1)
        );

        content.addView(row);

        addSpace(15);

        content.addView(
            text("سرعة النقر الحالية", 18, GOLD, true)
        );

        content.addView(
            paragraph("المستوى المحدد: " + speed + " / 25")
        );

        addSpace(12);

        Button training = makeButton(
            "فتح تدريب سرعة النقر"
        );

        training.setOnClickListener(v -> showTraining());
        content.addView(training);

        addSpace(8);

        Button game = makeButton(
            "تشغيل PUBG Mobile"
        );

        game.setOnClickListener(v -> launchGame());
        content.addView(game);
    }

    private View metric(String title, String value) {

        LinearLayout box = column();

        box.setPadding(
            dp(13), dp(12), dp(13), dp(12)
        );

        box.setBackground(shape(PANEL, 12));

        box.addView(text(title, 12, GRAY, false));

        TextView v = text(value, 19, GOLD, true);

        v.setPadding(0, dp(8), 0, 0);

        box.addView(v);

        return box;
    }

    private void showPerformance() {

        stopTraining();

        content.removeAllViews();

        content.addView(heading("مراقبة الأداء"));

        content.addView(metric(
            "الذاكرة المتاحة", ram()
        ), lp(-1, dp(85)));

        addSpace(8);

        content.addView(metric(
            "تحديث الشاشة", refresh()
        ), lp(-1, dp(85)));

        addSpace(8);

        content.addView(metric(
            "حرارة البطارية", batteryTemp()
        ), lp(-1, dp(85)));

        addSpace(12);

        Button refreshButton = makeButton(
            "تحديث المعلومات"
        );

        refreshButton.setOnClickListener(
            v -> showPerformance()
        );

        content.addView(refreshButton);

        addSpace(10);

        content.addView(paragraph(
            "المعلومات المعروضة قراءات من نظام Android. "
            + "لا يتم تعديل ملفات اللعبة أو تجاوز حماية الجهاز."
        ));
    }

    private void showSettings() {

        stopTraining();

        content.removeAllViews();

        content.addView(heading("إعدادات ALPHA"));

        content.addView(
            text("مستوى سرعة النقر", 17, WHITE, true)
        );

        TextView value = text(
            speed + " / 25", 27, GOLD, true
        );

        value.setPadding(0, dp(10), 0, dp(10));

        content.addView(value);

        SeekBar seek = new SeekBar(this);

        seek.setMax(24);
        seek.setProgress(speed - 1);

        seek.setProgressTintList(
            ColorStateList.valueOf(GOLD)
        );

        seek.setThumbTintList(
            ColorStateList.valueOf(GOLD)
        );

        content.addView(seek, lp(-1, dp(45)));

        seek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

                public void onProgressChanged(
                    SeekBar s, int progress, boolean user
                ) {
                    speed = progress + 1;
                    value.setText(speed + " / 25");
                }

                public void onStartTrackingTouch(SeekBar s) {}

                public void onStopTrackingTouch(SeekBar s) {
                    saveSpeed();
                }
            }
        );

        addSpace(12);

        content.addView(paragraph(
            "المستوى من 1 إلى 25 خاص بإعداد اختبار سرعة النقر داخل ALPHA."
        ));

        addSpace(10);

        Button save = makeButton("حفظ الإعدادات");

        save.setOnClickListener(v -> {
            saveSpeed();

            Toast.makeText(
                this,
                "تم حفظ الإعدادات",
                Toast.LENGTH_SHORT
            ).show();
        });

        content.addView(save);
    }

    private void saveSpeed() {
        prefs.edit().putInt("speed", speed).apply();
    }

    private void showTraining() {

        stopTraining();

        content.removeAllViews();

        content.addView(heading("تدريب سرعة النقر"));

        content.addView(paragraph(
            "اختبر سرعة استجابتك بالنقر على الزر خلال 10 ثوانٍ."
        ));

        addSpace(12);

        TextView result = text(
            "جاهز للتدريب", 23, GOLD, true
        );

        result.setGravity(Gravity.CENTER);

        content.addView(result, lp(-1, dp(65)));

        TextView selected = text(
            "مستوى الإعداد: " + speed + " / 25",
            14, GRAY, false
        );

        selected.setGravity(Gravity.CENTER);

        content.addView(selected);

        addSpace(10);

        Button start = makeButton(
            "ابدأ اختبار 10 ثوانٍ"
        );

        Button tap = makeButton("اضغط هنا");

        tap.setEnabled(false);

        content.addView(start);
        content.addView(tap);

        tap.setOnClickListener(v -> {

            if (running) {
                taps++;
                result.setText("عدد النقرات: " + taps);
            }
        });

        start.setOnClickListener(v -> {

            if (running) return;

            taps = 0;
            running = true;

            endTime = System.currentTimeMillis() + 10000;

            tap.setEnabled(true);
            start.setEnabled(false);

            result.setText("ابدأ النقر!");

            timerRunnable = new Runnable() {

                @Override
                public void run() {

                    long left = endTime -
                        System.currentTimeMillis();

                    if (left > 0 && running) {

                        selected.setText(
                            "الوقت المتبقي: " +
                            (left / 1000.0) + " ثانية"
                        );

                        handler.postDelayed(this, 100);

                    } else {

                        running = false;

                        tap.setEnabled(false);
                        start.setEnabled(true);

                        result.setText(
                            "النتيجة: " + taps + " نقرة"
                        );

                        selected.setText(
                            String.format(
                                Locale.US,
                                "%.1f نقرة في الثانية",
                                taps / 10.0
                            )
                        );
                    }
                }
            };

            handler.post(timerRunnable);
        });
    }

    private void stopTraining() {

        running = false;

        if (timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
            timerRunnable = null;
        }
    }

    private void addSpace(int height) {

        View v = new View(this);

        content.addView(
            v,
            lp(1, dp(height))
        );
    }

    private String ram() {

        ActivityManager.MemoryInfo info =
            new ActivityManager.MemoryInfo();

        ActivityManager am =
            (ActivityManager)getSystemService(
                ACTIVITY_SERVICE
            );

        am.getMemoryInfo(info);

        return String.format(
            Locale.US,
            "%.1f GB",
            info.availMem / 1073741824.0
        );
    }

    private String refresh() {

        float hz = getWindowManager()
            .getDefaultDisplay()
            .getRefreshRate();

        return String.format(
            Locale.US, "%.0f Hz", hz
        );
    }

    private String battery() {

        Intent i = registerReceiver(
            null,
            new IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        );

        if (i == null) return "غير متاح";

        int level = i.getIntExtra("level", -1);
        int scale = i.getIntExtra("scale", 100);

        return level < 0 ? "غير متاح" :
            (level * 100 / scale) + "%";
    }

    private String batteryTemp() {

        Intent i = registerReceiver(
            null,
            new IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        );

        if (i == null) return "غير متاح";

        int temp = i.getIntExtra(
            "temperature", -1
        );

        return temp < 0 ? "غير متاح" :
            String.format(
                Locale.US, "%.1f °C", temp / 10.0
            );
    }

    private void launchGame() {

        String[] packages = {
            "com.tencent.ig",
            "com.pubg.imobile",
            "com.rekoo.pubgm"
        };

        for (String p : packages) {

            Intent intent = getPackageManager()
                .getLaunchIntentForPackage(p);

            if (intent != null) {

                startActivity(intent);
                return;
            }
        }

        Toast.makeText(
            this,
            "لم يتم العثور على PUBG Mobile",
            Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onDestroy() {

        stopTraining();

        super.onDestroy();
    }
}
