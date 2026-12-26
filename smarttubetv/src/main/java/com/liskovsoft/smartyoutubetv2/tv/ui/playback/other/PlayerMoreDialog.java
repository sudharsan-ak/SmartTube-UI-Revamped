package com.liskovsoft.smartyoutubetv2.tv.ui.playback.other;

import android.content.Context;
import androidx.leanback.widget.Action;
import com.liskovsoft.smartyoutubetv2.common.app.models.playback.ui.UiOptionItem;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.AppDialogPresenter;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions.TwoStateAction;

import java.util.List;

/**
 * UI Revamped: side menu for the player buttons that aren't on the main row.<br/>
 * Every entry is routed through the same press and long press handlers as the button.
 */
class PlayerMoreDialog {
    static void show(Context context, List<Action> actions, VideoPlayerGlue glue) {
        AppDialogPresenter dialog = AppDialogPresenter.instance(context);

        for (Action action : actions) {
            dialog.appendSingleButton(UiOptionItem.from(getTitle(action), item -> select(context, action, glue)));
        }

        dialog.showDialog(context.getString(R.string.player_more));
    }

    private static CharSequence getTitle(Action action) {
        boolean isOn = action instanceof TwoStateAction && ((TwoStateAction) action).getIndex() == TwoStateAction.INDEX_ON;

        return isOn ? action.getLabel1() + "  ✓" : action.getLabel1();
    }

    private static void select(Context context, Action action, VideoPlayerGlue glue) {
        AppDialogPresenter dialog = AppDialogPresenter.instance(context);
        int id = (int) action.getId();

        if (id == R.id.action_repeat || id == R.id.action_video_speed) {
            glue.onActionLongClicked(action); // the list of options
        } else if (id == R.id.action_screen_dimming || id == R.id.action_sound_off
                || id == R.id.action_afr || id == R.id.action_content_block) {
            // The entry is added first, then the long press handler appends its options and shows both
            int title = id == R.id.action_screen_dimming ? R.string.player_screen_off_now : R.string.player_toggle_now;
            dialog.appendSingleButton(UiOptionItem.from(context.getString(title), item -> {
                dialog.closeDialog();
                glue.onActionClicked(action);
            }));
            glue.onActionLongClicked(action);
        } else {
            if (id == R.id.action_pip || id == R.id.action_search || id == R.id.action_rotate
                    || id == R.id.action_flip || id == R.id.action_video_stats) {
                dialog.closeDialog(); // the result is on the player itself
            }

            glue.onActionClicked(action);
        }
    }
}
