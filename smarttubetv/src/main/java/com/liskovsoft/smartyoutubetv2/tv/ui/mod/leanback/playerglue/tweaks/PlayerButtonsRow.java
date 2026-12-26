package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tweaks;

import android.content.Context;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RelativeLayout;

/**
 * UI Revamped: holds the button groups and returns focus to the last used button.
 */
public class PlayerButtonsRow extends RelativeLayout {
    private View mLastFocused;

    public PlayerButtonsRow(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void requestChildFocus(View child, View focused) {
        super.requestChildFocus(child, focused);
        mLastFocused = focused;
    }

    @Override
    protected boolean onRequestFocusInDescendants(int direction, Rect previouslyFocusedRect) {
        if (mLastFocused != null && mLastFocused.getParent() != null && mLastFocused.isShown()
                && mLastFocused.requestFocus(direction, previouslyFocusedRect)) {
            return true;
        }

        return super.onRequestFocusInDescendants(direction, previouslyFocusedRect);
    }
}
