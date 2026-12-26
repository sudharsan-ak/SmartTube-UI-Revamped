package com.liskovsoft.smartyoutubetv2.tv.ui.playback.other;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.text.style.ScaleXSpan;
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
    private static final int ICON_SIZE_DP = 24;

    static void show(Context context, List<Action> actions, VideoPlayerGlue glue) {
        AppDialogPresenter dialog = AppDialogPresenter.instance(context);

        for (Action action : actions) {
            dialog.appendSingleButton(UiOptionItem.from(getTitle(context, action), item -> select(context, action, glue)));
        }

        dialog.showDialog(context.getString(R.string.player_more));
    }

    /**
     * The button's own icon (with its current on/off color) in front of the label
     */
    private static CharSequence getTitle(Context context, Action action) {
        boolean isOn = action instanceof TwoStateAction && ((TwoStateAction) action).getIndex() == TwoStateAction.INDEX_ON;
        CharSequence label = isOn ? action.getLabel1() + "  ✓" : action.getLabel1();
        Drawable source = action.getIcon();

        if (source == null || source.getConstantState() == null) {
            return label;
        }

        // A copy, so the bounds of the button's own icon stay as they are
        Drawable icon = source.getConstantState().newDrawable(context.getResources()).mutate();
        int size = Math.round(ICON_SIZE_DP * context.getResources().getDisplayMetrics().density);
        icon.setBounds(0, 0, size, size);

        SpannableStringBuilder title = new SpannableStringBuilder("  ");
        title.setSpan(new CenteredImageSpan(icon), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        title.setSpan(new ScaleXSpan(2), 1, 2, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE); // gap after the icon
        return title.append(label);
    }

    /**
     * Centers the icon on the text line
     */
    private static class CenteredImageSpan extends ImageSpan {
        CenteredImageSpan(Drawable drawable) {
            super(drawable);
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
            return getDrawable().getBounds().right; // don't change the line height
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
            Paint.FontMetricsInt fm = paint.getFontMetricsInt();
            Drawable drawable = getDrawable();

            canvas.save();
            canvas.translate(x, y + (fm.ascent + fm.descent) / 2f - drawable.getBounds().height() / 2f);
            drawable.draw(canvas);
            canvas.restore();
        }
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
