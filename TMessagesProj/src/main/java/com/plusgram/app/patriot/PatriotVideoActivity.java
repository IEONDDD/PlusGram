package com.plusgram.app.patriot;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.VideoView;

import org.telegram.messenger.FileLog;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

import java.io.File;

/**
 * Простой полноэкранный плеер для мем-видео «Патриот мода».
 */
public class PatriotVideoActivity extends BaseFragment {

    private final File videoFile;
    private final String videoTitle;

    private VideoView videoView;

    public PatriotVideoActivity(File videoFile, String videoTitle) {
        super();
        this.videoFile = videoFile;
        this.videoTitle = videoTitle;
    }

    @Override
    public View createView(Context context) {
        actionBar = new ActionBar(context);
        actionBar.setBackButtonDrawable(Theme.getThemedDrawable(context, R.drawable.ic_ab_back, Theme.key_actionBarDefaultIcon));
        actionBar.setTitle(videoTitle);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout frameLayout = new FrameLayout(context);
        frameLayout.setBackgroundColor(0xFF000000);

        videoView = new VideoView(context);
        frameLayout.addView(videoView, LayoutHelper.createFrame(
                LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER));
        try {
            videoView.setVideoPath(videoFile.getAbsolutePath());
            videoView.setOnPreparedListener(mp -> {
                mp.setLooping(true);
                videoView.start();
            });
            videoView.setOnErrorListener((mp, what, extra) -> {
                FileLog.e("PatriotVideo: playback error " + what + "/" + extra);
                return true;
            });
        } catch (Exception e) {
            FileLog.e(e);
        }

        fragmentView = frameLayout;
        return fragmentView;
    }

    @Override
    public void onFragmentDestroy() {
        if (videoView != null) {
            try {
                videoView.stopPlayback();
            } catch (Exception ignored) {
            }
        }
        super.onFragmentDestroy();
    }
}
