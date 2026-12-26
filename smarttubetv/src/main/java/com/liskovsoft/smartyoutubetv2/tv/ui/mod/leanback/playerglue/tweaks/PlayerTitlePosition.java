package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tweaks;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import androidx.leanback.widget.BaseGridView;
import androidx.recyclerview.widget.RecyclerView;

/**
 * UI Revamped: draws the title block at the top of the screen without changing the row layout,
 * so the row alignment and focus stay as they are. Once the rows scroll, the title scrolls with them.
 */
class PlayerTitlePosition implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
    private static final int TOP_MARGIN_DP = 24;
    private final View mTitleBlock;
    private final Rect mRect = new Rect();

    private PlayerTitlePosition(View titleBlock) {
        mTitleBlock = titleBlock;
    }

    static void attach(View row, View titleBlock) {
        row.addOnAttachStateChangeListener(new PlayerTitlePosition(titleBlock));
    }

    @Override
    public void onViewAttachedToWindow(View row) {
        for (ViewParent parent = mTitleBlock.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
            ((ViewGroup) parent).setClipChildren(false);
        }

        row.getViewTreeObserver().addOnPreDrawListener(this);
    }

    @Override
    public void onViewDetachedFromWindow(View row) {
        row.getViewTreeObserver().removeOnPreDrawListener(this);
    }

    @Override
    public boolean onPreDraw() {
        BaseGridView grid = findGrid();

        // Measure only at rest, with the player row selected
        if (grid != null && grid.getScrollState() == RecyclerView.SCROLL_STATE_IDLE && grid.getSelectedPosition() == 0
                && mTitleBlock.getHeight() > 0) {
            mRect.set(0, 0, mTitleBlock.getWidth(), mTitleBlock.getHeight());
            ((ViewGroup) mTitleBlock.getRootView()).offsetDescendantRectToMyCoords(mTitleBlock, mRect);
            float target = TOP_MARGIN_DP * mTitleBlock.getResources().getDisplayMetrics().density;
            float translation = target - mRect.top;

            if (mTitleBlock.getTranslationY() != translation) {
                mTitleBlock.setTranslationY(translation);
            }
        }

        return true;
    }

    private BaseGridView findGrid() {
        for (ViewParent parent = mTitleBlock.getParent(); parent != null; parent = parent.getParent()) {
            if (parent instanceof BaseGridView) {
                return (BaseGridView) parent;
            }
        }

        return null;
    }
}
