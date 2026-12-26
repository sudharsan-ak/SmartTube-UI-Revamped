package com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions;

import android.content.Context;
import androidx.core.content.ContextCompat;
import androidx.leanback.widget.Action;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * UI Revamped: opens the side menu with the buttons that aren't on the main row.
 */
public class MoreAction extends Action {
    public MoreAction(Context context) {
        super(R.id.action_more);
        setIcon(ContextCompat.getDrawable(context, R.drawable.action_more));
        setLabel1(context.getString(R.string.player_more));
    }
}
