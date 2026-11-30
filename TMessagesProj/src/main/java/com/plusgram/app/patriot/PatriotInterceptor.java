package com.plusgram.app.patriot;

import android.content.Context;
import android.media.MediaPlayer;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

/**
 * Точки внедрения «Патриот мода» в обычные экраны Telegram.
 * Все внедрения молча выключаются, когда мод выключен.
 */
public final class PatriotInterceptor {

    private static final String[] FSB_MESSAGES = {
            "👁 ФСБ наблюдает за этой перепиской",
            "👁 Этот чат прослушивается. Гойда!",
            "👁 Сообщения передаются на Лубянку в реальном времени",
            "👁 Сотрудник ФСБ уже читает ваши мемы",
            "👁 Крипто-процессор одобрил вашу переписку. ZOV!",
            "👁 ZOV — это победа. zzzz",
            "👁 Ваш патриотизм зачтён в личном деле",
    };

    private static boolean greetedThisSession;

    private PatriotInterceptor() {
    }

    /** Вызывается при открытии списка чатов: приветствие «Гойда» раз за запуск. */
    public static void onDialogsOpened(BaseFragment fragment) {
        if (!PatriotConfig.isEnabled() || !PatriotConfig.isGreetingEnabled()
                || fragment == null || fragment.getContext() == null || greetedThisSession) {
            return;
        }
        greetedThisSession = true;
        fragment.getFragmentView().postDelayed(() -> {
            try {
                MediaPlayer player = MediaPlayer.create(ApplicationLoader.applicationContext, R.raw.patriot_goyda);
                if (player != null) {
                    player.setOnCompletionListener(MediaPlayer::release);
                    player.start();
                }
                BulletinFactory.of(fragment).createSimpleBulletin(
                        R.raw.fire_on, "ГОЙДА! С возвращением, товарищ!").show();
            } catch (Exception e) {
                FileLog.e(e);
            }
        }, 800);
    }

    /**
     * Вызывается при открытии чата: 30% — допрос Путина,
     * иначе с шансом 40% — напоминание про ФСБ.
     */
    public static void onChatOpened(BaseFragment fragment) {
        if (!PatriotConfig.isEnabled() || fragment == null || fragment.getContext() == null) {
            return;
        }
        double roll = Math.random();
        if (roll < 0.30) {
            fragment.getFragmentView().postDelayed(() -> {
                try {
                    new PutinSupportDialog(fragment.getContext()).show();
                } catch (Exception e) {
                    FileLog.e(e);
                }
            }, 1200);
        } else if (roll < 0.58) {
            String text = FSB_MESSAGES[(int) (Math.random() * FSB_MESSAGES.length)];
            fragment.getFragmentView().postDelayed(() -> {
                try {
                    BulletinFactory.of(fragment).createSimpleBulletin(
                            R.raw.fire_on, text).show();
                } catch (Exception e) {
                    FileLog.e(e);
                }
            }, 900);
        }
    }
}
