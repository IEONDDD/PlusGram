package com.plusgram.app.patriot;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

/**
 * «Проверка на преданность» — фейковое ФСБ-сканирование с прогрессом.
 */
public class FsbScanDialog extends Dialog {

    private static final String[] STEPS = {
            "Устанавливаем соединение с Лубянкой…",
            "Сканируем галерею на мемы…",
            "Проверяем подписки…",
            "Анализируем переписки…",
            "Загружаем досье на сервер ФСБ… 42%",
            "Загружаем досье на сервер ФСБ… 87%",
            "Ставим печать «Предан»…",
    };

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView statusText;
    private ProgressBar progressBar;
    private ImageView putinImage;
    private TextView button;
    private int step;

    public FsbScanDialog(Context context) {
        super(context);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        buildView();
    }

    private void buildView() {
        Context context = getContext();

        FrameLayout card = new FrameLayout(context);
        card.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(28),
                Theme.getColor(Theme.key_dialogBackground)));
        int pad = AndroidUtilities.dp(20);
        card.setPadding(pad, pad, pad, pad);

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);

        putinImage = new ImageView(context);
        putinImage.setImageResource(R.drawable.putin_stern);
        putinImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        column.addView(putinImage, LayoutHelper.createLinear(180, 180, 0, 0, 0, 12));

        TextView title = new TextView(context);
        title.setText("ПРОВЕРКА НА ПРЕДАННОСТЬ");
        title.setTextSize(16);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        title.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        column.addView(title, LayoutHelper.createLinear(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));

        statusText = new TextView(context);
        statusText.setText(STEPS[0]);
        statusText.setTextSize(14);
        statusText.setGravity(Gravity.CENTER);
        statusText.setTextColor(Theme.getColor(Theme.key_dialogTextGray2));
        column.addView(statusText, LayoutHelper.createLinear(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 12));

        progressBar = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        column.addView(progressBar, LayoutHelper.createLinear(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 14));

        button = new TextView(context);
        button.setText("ГОЙДА!");
        button.setTextSize(15);
        button.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(0xFFFFFFFF);
        button.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(22),
                Theme.getColor(Theme.key_dialogButton)));
        button.setVisibility(android.view.View.GONE);
        button.setOnClickListener(v -> dismiss());
        column.addView(button, LayoutHelper.createLinear(140, 44));

        card.addView(column, LayoutHelper.createFrame(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        FrameLayout container = new FrameLayout(context);
        container.addView(card, LayoutHelper.createFrame(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER, 24, 0, 24, 0));
        setContentView(container);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(0x66000000));
        }
    }

    @Override
    public void show() {
        super.show();
        step = 0;
        tick();
    }

    private void tick() {
        if (!isShowing()) {
            return;
        }
        int progress = Math.min(100, (step + 1) * 100 / STEPS.length);
        progressBar.setProgress(progress);
        statusText.setText(STEPS[step]);
        step++;
        if (step < STEPS.length) {
            handler.postDelayed(this::tick, 900);
        } else {
            handler.postDelayed(this::finishScan, 700);
        }
    }

    private void finishScan() {
        if (!isShowing()) {
            return;
        }
        progressBar.setProgress(100);
        statusText.setText("ПРЕДАННОСТЬ ПОДТВЕРЖДЕНА.\nДосье № ZOV-2025 заведено.");
        putinImage.setImageResource(R.drawable.putin_kind);
        button.setVisibility(android.view.View.VISIBLE);
    }

    @Override
    public void dismiss() {
        handler.removeCallbacksAndMessages(null);
        super.dismiss();
    }
}
