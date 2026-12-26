package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tweaks;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import com.liskovsoft.smartyoutubetv2.common.prefs.PlayerData;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.misc.SeekBar;

/**
 * UI Revamped: keeps a single seek preview attached to the seek bar, above the current position.
 * A strip of previews spans the whole screen, so it keeps its original place.
 */
class PlayerSeekPreviewPosition implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
    private static final int GAP_DP = 6;
    private final ViewGroup mRow;
    private final View mWrapper;
    private final ViewGroup mThumbs;
    private final View mTitle;
    private final SeekBar mSeekBar;
    private final Rect mRect = new Rect();

    private PlayerSeekPreviewPosition(View row) {
        mRow = (ViewGroup) row;
        mWrapper = row.findViewById(R.id.thumbs_row_wrapper);
        mThumbs = row.findViewById(R.id.thumbs_row);
        mTitle = row.findViewById(R.id.thumbs_row_title);
        mSeekBar = row.findViewById(R.id.playback_progress);
    }

    static void attach(View row) {
        row.addOnAttachStateChangeListener(new PlayerSeekPreviewPosition(row));
    }

    @Override
    public void onViewAttachedToWindow(View row) {
        row.getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override
    public void onViewDetachedFromWindow(View row) {
        row.getViewTreeObserver().removeOnPreDrawListener(this);
    }

    @Override
    public boolean onPreDraw() {
        if (mWrapper.getVisibility() != View.VISIBLE) {
            return true;
        }

        int mode = PlayerData.instance(mRow.getContext()).getSeekPreviewMode();

        if (mode == PlayerData.SEEK_PREVIEW_CAROUSEL_SLOW || mode == PlayerData.SEEK_PREVIEW_CAROUSEL_FAST
                || mThumbs.getChildCount() != 1 || mSeekBar.getMax() <= 0 || mSeekBar.getWidth() == 0) {
            move(0, 0);
            return true;
        }

        float density = mRow.getResources().getDisplayMetrics().density;
        float radius = mRow.getResources().getDimensionPixelSize(
                androidx.leanback.R.dimen.lb_playback_transport_progressbar_active_radius);

        Rect bar = boundsInRow(mSeekBar);
        float position = mSeekBar.getProgress() / (float) mSeekBar.getMax();
        float target = bar.left + radius + position * (bar.width() - 2 * radius);
        float barCenterY = bar.exactCenterY();
        float barLeft = bar.left;

        // Don't cover the times on the right
        float limit = bar.right;
        for (int id : new int[] {R.id.ending_time, R.id.current_time}) {
            View time = mRow.findViewById(id);
            if (time != null && time.getVisibility() == View.VISIBLE && time.getWidth() > 0) {
                limit = Math.min(limit, boundsInRow(time).left - GAP_DP * density);
            }
        }

        float halfWidth = mThumbs.getChildAt(0).getWidth();
        if (mTitle.getVisibility() == View.VISIBLE) {
            halfWidth = Math.max(halfWidth, mTitle.getWidth());
        }
        halfWidth /= 2;

        float center = Math.max(barLeft + halfWidth, Math.min(target, limit - halfWidth));
        Rect wrapper = boundsInRow(mWrapper);
        move(center - wrapper.exactCenterX(), barCenterY - radius - GAP_DP * density - wrapper.bottom);

        return true;
    }

    /**
     * Layout bounds inside the row, translation excluded
     */
    private Rect boundsInRow(View view) {
        mRect.set(0, 0, view.getWidth(), view.getHeight());
        mRow.offsetDescendantRectToMyCoords(view, mRect);
        return new Rect(mRect);
    }

    private void move(float x, float y) {
        if (mWrapper.getTranslationX() != x) {
            mWrapper.setTranslationX(x);
        }

        if (mWrapper.getTranslationY() != y) {
            mWrapper.setTranslationY(y);
        }
    }
}
