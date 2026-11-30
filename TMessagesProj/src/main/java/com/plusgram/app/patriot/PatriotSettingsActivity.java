package com.plusgram.app.patriot;

import android.content.Context;
import android.media.MediaPlayer;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.ThemePreviewActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import tw.nekomimi.nekogram.settings.BaseNekoSettingsActivity;
import tw.nekomimi.nekogram.ui.cells.HeaderCell;

/**
 * Экран «Патриот мод» — шуточная редакция Plusgram Россия Победа.
 * Весь экран работает на стандартных ячейках Telegram, поэтому автоматически
 * следует активной теме, включая Material You.
 */
public class PatriotSettingsActivity extends BaseNekoSettingsActivity {

    private int modeHeaderRow;
    private int enabledRow;
    private int modeDividerRow;

    private int actionsHeaderRow;
    private int goydaRow;
    private int pobedaRow;
    private int golRow;
    private int actionsDividerRow;

    private int extrasHeaderRow;
    private int themeRow;
    private int memePlayerRow;
    private int extrasDividerRow;

    private int disclaimerRow;

    private int headerTapCount;
    private long lastHeaderTapTime;

    private MediaPlayer mediaPlayer;

    @Override
    protected void updateRows() {
        super.updateRows();

        modeHeaderRow = addRow("patriotHeader");
        enabledRow = addRow("patriotEnabled");
        modeDividerRow = addRow();

        actionsHeaderRow = addRow("patriotActionsHeader");
        goydaRow = addRow("patriotGoyda");
        pobedaRow = addRow("patriotPobeda");
        golRow = addRow("patriotGol");
        actionsDividerRow = addRow();

        extrasHeaderRow = addRow("patriotExtrasHeader");
        themeRow = addRow("patriotTheme");
        memePlayerRow = addRow("patriotMemes");
        extrasDividerRow = addRow();

        disclaimerRow = addRow("patriotDisclaimer");
    }

    @Override
    public void onFragmentDestroy() {
        releasePlayer();
        super.onFragmentDestroy();
    }

    @Override
    protected String getActionBarTitle() {
        return "Патриот мод";
    }

    @Override
    protected String getKey() {
        return "patriot";
    }

    @Override
    public int getSearchGuid() {
        return 25000;
    }

    @Override
    public int getSearchIcon() {
        return R.drawable.msg_fave;
    }

    @Override
    public String getSearchPrefix() {
        return "PatriotMode";
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        if (position == enabledRow) {
            onToggleClicked(view);
        } else if (position == goydaRow) {
            playSound(R.raw.patriot_goyda);
            showBulletin("ГОЙДА! ZOV!");
        } else if (position == pobedaRow) {
            playSound(R.raw.patriot_pobeda);
            showBulletin("Победа будет за нами!");
        } else if (position == golRow) {
            playSound(R.raw.patriot_gol);
            showBulletin("ГОООООЛ!");
        } else if (position == themeRow) {
            applyTricolorTheme();
        } else if (position == memePlayerRow) {
            presentFragment(new PatriotMemeActivity());
        }
    }

    private void onToggleClicked(View view) {
        boolean target = !PatriotConfig.isEnabled();
        if (target && !PatriotConfig.isDisclaimerAccepted()) {
            showDisclaimerDialog();
            return;
        }
        applyEnabled(target, view);
    }

    private void showDisclaimerDialog() {
        if (getContext() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), getResourceProvider());
        builder.setTitle("Патриот мод");
        builder.setMessage("Данный мод никого не пытался оскорбить, автор сделал для развлечения");
        builder.setPositiveButton("ZOV", (dialog, which) -> {
            PatriotConfig.setDisclaimerAccepted(true);
            applyEnabled(true, null);
        });
        builder.setNegativeButton("Отмена", null);
        showDialog(builder.create());
    }

    private void applyEnabled(boolean value, View view) {
        PatriotConfig.setEnabled(value);
        if (view instanceof TextCheckCell) {
            ((TextCheckCell) view).setChecked(value);
        }
        if (listView != null) {
            RecyclerView.ViewHolder holder = listView.findViewHolderForAdapterPosition(enabledRow);
            if (holder != null && holder.itemView instanceof TextCheckCell) {
                ((TextCheckCell) holder.itemView).setChecked(value);
            }
        }
        if (value) {
            playSound(R.raw.patriot_goyda);
            showBulletin("Патриот мод включён. ГОЙДА!");
        } else {
            showBulletin("Патриот мод выключен");
        }
    }

    private void playSound(int rawRes) {
        releasePlayer();
        try {
            mediaPlayer = MediaPlayer.create(getContext(), rawRes);
            if (mediaPlayer != null) {
                mediaPlayer.setOnCompletionListener(mp -> releasePlayer());
                mediaPlayer.start();
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private void releasePlayer() {
        if (mediaPlayer != null) {
            try {
                mediaPlayer.release();
            } catch (Exception ignored) {
            }
            mediaPlayer = null;
        }
    }

    private void showBulletin(CharSequence text) {
        try {
            BulletinFactory.of(this).createSimpleBulletin(R.raw.fire_on, text).show();
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private void applyTricolorTheme() {
        try {
            // Если активен Material You (Monet), он перекрашивает всё поверх любой темы —
            // сначала возвращаем классический режим, иначе триколор не виден.
            com.plusgram.app.appearance.MaterialYouController.apply(
                    com.plusgram.app.appearance.MaterialYouController.OFF);
            File themeFile = new File(org.telegram.messenger.ApplicationLoader.getFilesDirFixed(), "plusgram_tricolor.attheme");
            StringBuilder sb = new StringBuilder();
            // Триколор: синяя шапка, белый фон, красные акценты.
            sb.append("actionBarDefault=#FF0039A6\n");
            sb.append("actionBarDefaultTitle=#FFFFFFFF\n");
            sb.append("actionBarDefaultIcon=#FFFFFFFF\n");
            sb.append("actionBarDefaultSubtitle=#FFCCD9F5\n");
            sb.append("actionBarActionModeDefault=#FFD52B1E\n");
            sb.append("windowBackgroundWhite=#FFFFFFFF\n");
            sb.append("windowBackgroundGray=#FFF2F5FC\n");
            sb.append("chats_actionBackground=#FFD52B1E\n");
            sb.append("chats_unreadCounter=#FFD52B1E\n");
            sb.append("chats_unreadCounterText=#FFFFFFFF\n");
            sb.append("chat_inBubble=#FFFFFFFF\n");
            sb.append("chat_inBubbleText=#FF0A1F44\n");
            sb.append("chat_inTimeText=#FF7A869E\n");
            sb.append("chat_outBubble=#FFDCE6FF\n");
            sb.append("chat_outBubbleText=#FF0A1F44\n");
            sb.append("chat_outTimeText=#FF5C6E96\n");
            sb.append("notificationsBadge=#FFD52B1E\n");
            sb.append("notificationsBadgeText=#FFFFFFFF\n");
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(themeFile), StandardCharsets.UTF_8)) {
                writer.write(sb.toString());
            }
            Theme.ThemeInfo themeInfo = Theme.applyThemeFile(themeFile, "Plusgram Триколор", null, false);
            if (themeInfo != null) {
                showBulletin("Тема «Триколор» применена");
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    private void onHeaderTapped() {
        long now = System.currentTimeMillis();
        if (now - lastHeaderTapTime > 2000) {
            headerTapCount = 0;
        }
        lastHeaderTapTime = now;
        headerTapCount++;
        if (headerTapCount >= 7) {
            headerTapCount = 0;
            playSound(R.raw.patriot_goyda);
            presentFragment(new PatriotMemeActivity());
            showBulletin("ZOV! Секретный мем-плеер открыт");
        }
    }

    private class ListAdapter extends BaseListAdapter {

        public ListAdapter(Context context) {
            super(context);
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position, boolean partial) {
            switch (holder.getItemViewType()) {
                case TYPE_HEADER: {
                    HeaderCell cell = (HeaderCell) holder.itemView;
                    if (position == modeHeaderRow) {
                        cell.setText("Режим");
                        cell.setOnClickListener(v -> onHeaderTapped());
                    } else if (position == actionsHeaderRow) {
                        cell.setText("Патриотические действия");
                    } else if (position == extrasHeaderRow) {
                        cell.setText("Оформление и развлечения");
                    }
                    break;
                }
                case TYPE_CHECK: {
                    TextCheckCell cell = (TextCheckCell) holder.itemView;
                    if (position == enabledRow) {
                        cell.setTextAndCheck("Патриот мод", PatriotConfig.isEnabled(), false);
                    }
                    break;
                }
                case TYPE_TEXT: {
                    TextCell cell = (TextCell) holder.itemView;
                    if (position == goydaRow) {
                        cell.setTextAndIcon("Кнопка «ГОЙДА»", R.drawable.msg_fave, true);
                    } else if (position == pobedaRow) {
                        cell.setTextAndIcon("«Победа будет за нами»", R.drawable.msg_notifications, true);
                    } else if (position == golRow) {
                        cell.setTextAndIcon("«ГОООООЛ!»", R.drawable.msg_discussion, false);
                    } else if (position == themeRow) {
                        cell.setTextAndIcon("Тема «Триколор»", R.drawable.msg_theme, true);
                    } else if (position == memePlayerRow) {
                        cell.setTextAndIcon("Мем-плеер ZOV", R.drawable.msg_media, false);
                    }
                    cell.setImageLeft(21);
                    cell.setOffsetFromImage(71);
                    break;
                }
                case TYPE_INFO_PRIVACY: {
                    TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                    if (position == disclaimerRow) {
                        cell.setText(String.format(Locale.getDefault(),
                                "Данный мод никого не пытался оскорбить, автор сделал для развлечения. ZOV."));
                    }
                    break;
                }
            }
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int type = holder.getItemViewType();
            return type == TYPE_CHECK || type == TYPE_TEXT;
        }

        @Override
        public int getItemViewType(int position) {
            if (position == modeHeaderRow || position == actionsHeaderRow || position == extrasHeaderRow) {
                return TYPE_HEADER;
            } else if (position == enabledRow) {
                return TYPE_CHECK;
            } else if (position == disclaimerRow) {
                return TYPE_INFO_PRIVACY;
            } else if (position == modeDividerRow || position == actionsDividerRow || position == extrasDividerRow) {
                return TYPE_SHADOW;
            }
            return TYPE_TEXT;
        }
    }
}
