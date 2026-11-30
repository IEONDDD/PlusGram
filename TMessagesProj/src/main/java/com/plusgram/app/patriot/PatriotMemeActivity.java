package com.plusgram.app.patriot;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.ui.Cells.TextCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Components.RecyclerListView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import tw.nekomimi.nekogram.settings.BaseNekoSettingsActivity;
import tw.nekomimi.nekogram.ui.cells.HeaderCell;

/**
 * Мем-плеер ZOV: список видео из assets/zov-pack, по тапу открывается плеер.
 */
public class PatriotMemeActivity extends BaseNekoSettingsActivity {

    public static final String ASSET_DIR = "zov-pack";

    private String[] videos = new String[0];

    private int headerRow;
    private int[] videoRows = new int[0];
    private int dividerRow;
    private int infoRow;

    public PatriotMemeActivity() {
        super();
        try {
            String[] list = ApplicationLoader.applicationContext.getAssets().list(ASSET_DIR);
            if (list != null) {
                videos = list;
            }
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    @Override
    protected void updateRows() {
        super.updateRows();

        headerRow = addRow("patriotMemesHeader");
        videoRows = new int[videos.length];
        for (int i = 0; i < videos.length; i++) {
            videoRows[i] = addRow("patriotMeme" + i);
        }
        dividerRow = addRow();
        infoRow = addRow("patriotMemesInfo");
    }

    @Override
    protected String getActionBarTitle() {
        return "Мем-плеер ZOV";
    }

    @Override
    protected String getKey() {
        return "patriot_memes";
    }

    @Override
    public int getSearchGuid() {
        return 25100;
    }

    @Override
    public int getSearchIcon() {
        return R.drawable.msg_media;
    }

    @Override
    public String getSearchPrefix() {
        return "PatriotMemes";
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        for (int i = 0; i < videoRows.length; i++) {
            if (position == videoRows[i]) {
                openVideo(videos[i]);
                return;
            }
        }
    }

    private void openVideo(String assetName) {
        try {
            File outDir = new File(ApplicationLoader.applicationContext.getCacheDir(), ASSET_DIR);
            //noinspection ResultOfMethodCallIgnored
            outDir.mkdirs();
            File outFile = new File(outDir, assetName);
            if (!outFile.exists() || outFile.length() == 0) {
                try (InputStream in = ApplicationLoader.applicationContext.getAssets().open(ASSET_DIR + "/" + assetName);
                     OutputStream out = new FileOutputStream(outFile)) {
                    byte[] buffer = new byte[64 * 1024];
                    int read;
                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }
                }
            }
            presentFragment(new PatriotVideoActivity(outFile, prettyName(assetName)));
        } catch (Exception e) {
            FileLog.e(e);
        }
    }

    static String prettyName(String assetName) {
        String name = assetName;
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            name = name.substring(0, dot);
        }
        return name.replace('_', ' ');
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
                    if (position == headerRow) {
                        cell.setText("Патриотическая видеотека");
                    }
                    break;
                }
                case TYPE_TEXT: {
                    TextCell cell = (TextCell) holder.itemView;
                    for (int i = 0; i < videoRows.length; i++) {
                        if (position == videoRows[i]) {
                            cell.setTextAndIcon(prettyName(videos[i]), R.drawable.msg_media, i != videoRows.length - 1);
                            break;
                        }
                    }
                    cell.setImageLeft(21);
                    cell.setOffsetFromImage(71);
                    break;
                }
                case TYPE_INFO_PRIVACY: {
                    TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                    if (position == infoRow) {
                        cell.setText("Видео встроены в сборку Plusgram Россия Победа. Данный мод никого не пытался оскорбить, автор сделал для развлечения.");
                    }
                    break;
                }
            }
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() == TYPE_TEXT;
        }

        @Override
        public int getItemViewType(int position) {
            if (position == headerRow) {
                return TYPE_HEADER;
            } else if (position == infoRow) {
                return TYPE_INFO_PRIVACY;
            } else if (position == dividerRow) {
                return TYPE_SHADOW;
            }
            return TYPE_TEXT;
        }
    }
}
