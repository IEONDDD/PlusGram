package com.plusgram.app.patriot;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.BulletinFactory;

/**
 * Точки внедрения «Патриот мода» в обычные экраны Telegram.
 * Все внедрения молча выключаются, когда мод выключен.
 */
public final class PatriotInterceptor {

    private static final String PREFS = "patriot_config";
    private static final String KEY_LAST_DIALOG = "last_putin_dialog";
    private static final long DIALOG_COOLDOWN = 6 * 60 * 60 * 1000L; // раз в 6 часов

    private static final String[] FSB_MESSAGES = {
            "👁 ФСБ наблюдает за этой перепиской",
            "👁 Этот чат прослушивается. Гойда!",
            "👁 Сообщения передаются на Лубянку в реальном времени",
            "👁 Сотрудник ФСБ уже читает ваши мемы",
            "👁 Крипто-процессор одобрил вашу переписку. ZOV!",
    };

    private PatriotInterceptor() {
    }

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Вызывается при открытии списка чатов: допрос с убегающей кнопкой. */
    public static void onDialogsOpened(BaseFragment fragment) {
        if (!PatriotConfig.isEnabled() || fragment == null || fragment.getContext() == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - prefs().getLong(KEY_LAST_DIALOG, 0) < DIALOG_COOLDOWN) {
            return;
        }
        prefs().edit().putLong(KEY_LAST_DIALOG, now).apply();
        fragment.getFragmentView().postDelayed(() -> {
            try {
                new PutinSupportDialog(fragment.getContext()).show();
            } catch (Exception e) {
                FileLog.e(e);
            }
        }, 1200);
    }

    /** Вызывается при открытии чата: напоминание про ФСБ. */
    public static void onChatOpened(BaseFragment fragment) {
        if (!PatriotConfig.isEnabled() || fragment == null) {
            return;
        }
        if (Math.random() > 0.35) {
            return;
        }
        String text = FSB_MESSAGES[(int) (Math.random() * FSB_MESSAGES.length)];
        fragment.getFragmentView().postDelayed(() -> {
            try {
                BulletinFactory.of(fragment).createSimpleBulletin(
                        org.telegram.messenger.R.raw.fire_on, text).show();
            } catch (Exception e) {
                FileLog.e(e);
            }
        }, 900);
    }
}
