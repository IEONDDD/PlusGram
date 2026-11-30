package com.plusgram.app.patriot;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

/**
 * Диалог «Вы поддерживаете Единую Россию?».
 * Кнопка «Нет» убегает от пальца. Кнопка «Да» показывает доброго Путина.
 */
public class PutinSupportDialog extends Dialog {

    private static final String[][] QUESTIONS = {
            {"Вы поддерживаете Единую Россию?", "ГОЙДА! Правильный ответ, товарищ!"},
            {"Вы за Путина?", "ВЕРНО! Победа будет за нами!"},
            {"ZOV?", "ZOV! ZOV! ZOV!"},
            {"Гойда?", "ГООООЙДА!"},
    };

    private final String question;
    private final String praise;

    private ImageView putinImage;
    private TextView questionText;
    private TextView noButton;
    private FrameLayout container;
    private MediaPlayer player;

    public PutinSupportDialog(Context context) {
        super(context);
        String[] pair = QUESTIONS[(int) (Math.random() * QUESTIONS.length)];
        question = pair[0];
        praise = pair[1];
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        buildView();
    }

    private void buildView() {
        Context context = getContext();
        container = new FrameLayout(context);

        FrameLayout card = new FrameLayout(context);
        card.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(28),
                Theme.getColor(Theme.key_dialogBackground)));
        int pad = AndroidUtilities.dp(20);
        card.setPadding(pad, pad, pad, pad);

        android.widget.LinearLayout column = new android.widget.LinearLayout(context);
        column.setOrientation(android.widget.LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);

        putinImage = new ImageView(context);
        putinImage.setImageResource(R.drawable.putin_stern);
        putinImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        column.addView(putinImage, LayoutHelper.createLinear(220, 220, 0, 0, 0, 12));

        questionText = new TextView(context);
        questionText.setText(question);
        questionText.setTextSize(18);
        questionText.setGravity(Gravity.CENTER);
        questionText.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        questionText.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        column.addView(questionText, LayoutHelper.createLinear(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 16));

        android.widget.LinearLayout buttons = new android.widget.LinearLayout(context);
        buttons.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER);

        TextView yesButton = makeButton(context, "ДА", true);
        yesButton.setOnClickListener(v -> onYes());
        buttons.addView(yesButton, LayoutHelper.createLinear(110, 44, 0, 0, 8, 0));

        noButton = makeButton(context, "НЕТ", false);
        noButton.setOnClickListener(v -> runAway());
        buttons.addView(noButton, LayoutHelper.createLinear(110, 44, 8, 0, 0, 0));

        column.addView(buttons, LayoutHelper.createLinear(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        card.addView(column, LayoutHelper.createFrame(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        container.addView(card, LayoutHelper.createFrame(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER, 24, 0, 24, 0));

        setContentView(container);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(0x66000000));
        }
    }

    private TextView makeButton(Context context, String text, boolean primary) {
        TextView button = new TextView(context);
        button.setText(text);
        button.setTextSize(15);
        button.setGravity(Gravity.CENTER);
        button.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        int color = Theme.getColor(primary ? Theme.key_dialogButton : Theme.key_dialogTextGray2);
        button.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(22),
                primary ? Theme.getColor(Theme.key_dialogButton) : 0x22FFFFFF));
        if (!primary) {
            button.setTextColor(color);
        } else {
            button.setTextColor(0xFFFFFFFF);
        }
        return button;
    }

    private void runAway() {
        if (noButton.getWidth() == 0) {
            return;
        }
        float dx = (float) ((Math.random() - 0.5) * AndroidUtilities.dp(220));
        float dy = (float) ((Math.random() - 0.5) * AndroidUtilities.dp(160));
        noButton.animate()
                .translationXBy(dx)
                .translationYBy(dy)
                .rotation((float) (Math.random() * 30 - 15))
                .setDuration(220)
                .start();
        questionText.setText("НЕТ?! Попробуй ещё раз, товарищ.");
    }

    private void onYes() {
        putinImage.setImageResource(R.drawable.putin_kind);
        questionText.setText(praise);
        noButton.setVisibility(View.GONE);
        playSound();
        container.postDelayed(this::dismiss, 2200);
    }

    private void playSound() {
        try {
            player = MediaPlayer.create(getContext(), R.raw.patriot_pobeda);
            if (player != null) {
                player.setOnCompletionListener(mp -> releasePlayer());
                player.start();
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private void releasePlayer() {
        if (player != null) {
            try {
                player.release();
            } catch (Exception ignored) {
            }
            player = null;
        }
    }

    @Override
    public void dismiss() {
        releasePlayer();
        super.dismiss();
    }
}
