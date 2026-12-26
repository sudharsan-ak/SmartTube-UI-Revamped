package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tweaks;

import android.content.Context;
import android.graphics.PorterDuff;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.leanback.widget.Action;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions.TwoStateAction;

/**
 * UI Revamped: player button in the YouTube TV style.<br/>
 * Glass when idle, solid white with a dark icon when focused. Some actions show a text pill instead of an icon.
 */
public class PlayerButtonView extends FrameLayout {
    private static final int FOCUSED_TINT = 0xFF333333;
    private Action mAction;
    private boolean mOwnGlass;

    public PlayerButtonView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    /**
     * @param ownGlass false for buttons that already sit on a shared glass pill
     */
    void bind(Action action, boolean ownGlass) {
        mAction = action;
        mOwnGlass = ownGlass;

        ImageView button = findViewById(R.id.button);
        TextView text = findViewById(R.id.player_pill_text);
        String pillText = getPillText(action);

        button.setImageDrawable(null); // the focus highlight is drawn by this view
        ViewGroup.LayoutParams params = button.getLayoutParams();
        text.setText(pillText);

        if (pillText != null) { // the focus target gets the exact width of the text pill
            text.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED);
            params.width = text.getMeasuredWidth();
        } else {
            params.width = getResources().getDimensionPixelSize(R.dimen.player_button_spacing);
        }

        button.setLayoutParams(params);
        text.setVisibility(pillText != null ? VISIBLE : GONE);
        findViewById(R.id.icon).setVisibility(pillText != null ? GONE : VISIBLE);

        float scale = action.getId() == R.id.lb_control_play_pause ? 1.15f : 1f;
        setScaleX(scale);
        setScaleY(scale);

        update();
    }

    @Override
    public void childDrawableStateChanged(View child) {
        super.childDrawableStateChanged(child);

        if (child.getId() == R.id.button) {
            update();
        }
    }

    private void update() {
        if (mAction == null) {
            return;
        }

        boolean focused = findViewById(R.id.button).isFocused();
        ImageView icon = findViewById(R.id.icon);
        TextView text = findViewById(R.id.player_pill_text);

        if (focused) {
            setBackgroundResource(R.drawable.player_button_focused);
        } else if (mOwnGlass) {
            setBackgroundResource(R.drawable.player_glass_circle);
        } else {
            setBackground(null);
        }

        setPadding(0, 0, 0, 0); // drawable insets must not resize the button
        text.setTextColor(focused ? 0xFF111111 : 0xFFFFFFFF);

        // Don't tint the channel avatar
        if (focused && mAction.getId() != R.id.action_channel) {
            icon.setColorFilter(FOCUSED_TINT, PorterDuff.Mode.MULTIPLY);
        } else {
            icon.clearColorFilter();
        }
    }

    private String getPillText(Action action) {
        if (action.getId() == R.id.action_info) {
            return getContext().getString(R.string.player_description);
        }

        if (action.getId() == R.id.action_subscribe && action instanceof TwoStateAction) {
            boolean subscribed = ((TwoStateAction) action).getIndex() == TwoStateAction.INDEX_ON;
            return getContext().getString(subscribed ? R.string.player_subscribed : R.string.player_subscribe);
        }

        return null;
    }
}
