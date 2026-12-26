package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.playerglue.tweaks;

import android.content.Context;
import androidx.leanback.widget.Action;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.ObjectAdapter;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.smartyoutubetv2.tv.ui.playback.actions.MoreAction;

import java.util.ArrayList;
import java.util.List;

/**
 * UI Revamped: presentation-only grouping of the player buttons.<br/>
 * The primary and secondary adapters stay authoritative (key lookup, state, invalidation).
 * The groups hold the same action objects and follow every change of the sources.
 */
class PlayerButtonGroups {
    private static final int[] LEFT = {R.id.action_channel, R.id.action_info, R.id.action_subscribe};
    private static final int[] CENTER = {R.id.lb_control_skip_previous, R.id.lb_control_play_pause, R.id.lb_control_skip_next};
    private static final int[] RIGHT = {R.id.action_thumbs_up, R.id.action_thumbs_down, R.id.action_chat,
            R.id.action_playlist_add};
    private static final int[] TOOLS = {R.id.lb_control_closed_captioning, R.id.lb_control_high_quality};

    final ArrayObjectAdapter mLeft;
    final ArrayObjectAdapter mCenter;
    final ArrayObjectAdapter mRight;
    final ArrayObjectAdapter mTools;
    private final ObjectAdapter mPrimary;
    private final ObjectAdapter mSecondary;
    private final Action mMore;
    private final List<Action> mOverflow = new ArrayList<>();
    private final ObjectAdapter.DataObserver mPrimaryObserver;
    private final ObjectAdapter.DataObserver mSecondaryObserver;

    PlayerButtonGroups(Context context, ObjectAdapter primary, ObjectAdapter secondary) {
        mPrimary = primary;
        mSecondary = secondary;
        mLeft = new ArrayObjectAdapter(primary.getPresenterSelector());
        mCenter = new ArrayObjectAdapter(primary.getPresenterSelector());
        mRight = new ArrayObjectAdapter(primary.getPresenterSelector());
        mTools = new ArrayObjectAdapter(primary.getPresenterSelector());
        mMore = new MoreAction(context);
        mPrimaryObserver = createObserver(primary);
        mSecondaryObserver = createObserver(secondary);
        primary.registerObserver(mPrimaryObserver);
        secondary.registerObserver(mSecondaryObserver);
        regroup();
    }

    boolean isBoundTo(ObjectAdapter primary, ObjectAdapter secondary) {
        return mPrimary == primary && mSecondary == secondary;
    }

    /**
     * Enabled buttons that don't belong to the main row
     */
    List<Action> getOverflow() {
        return new ArrayList<>(mOverflow);
    }

    void release() {
        mPrimary.unregisterObserver(mPrimaryObserver);
        mSecondary.unregisterObserver(mSecondaryObserver);
    }

    private ObjectAdapter.DataObserver createObserver(ObjectAdapter source) {
        return new ObjectAdapter.DataObserver() {
            @Override
            public void onChanged() {
                regroup();
            }

            @Override
            public void onItemRangeChanged(int positionStart, int itemCount) {
                for (int i = positionStart; i < positionStart + itemCount && i < source.size(); i++) {
                    Object item = source.get(i);
                    notifyChanged(mLeft, item);
                    notifyChanged(mCenter, item);
                    notifyChanged(mRight, item);
                    notifyChanged(mTools, item);
                }
            }
        };
    }

    private void notifyChanged(ArrayObjectAdapter group, Object item) {
        int index = group.indexOf(item);

        if (index >= 0) {
            group.notifyArrayItemRangeChanged(index, 1);
        }
    }

    private void regroup() {
        List<Action> all = new ArrayList<>();
        addAll(all, mPrimary);
        addAll(all, mSecondary);

        List<Action> left = pick(all, LEFT);
        List<Action> center = pick(all, CENTER);
        List<Action> right = pick(all, RIGHT);
        List<Action> tools = pick(all, TOOLS);

        // Whatever wasn't picked goes into the side menu
        mOverflow.clear();
        mOverflow.addAll(all);

        if (!mOverflow.isEmpty()) {
            tools.add(mMore);
        }

        sync(mLeft, left);
        sync(mCenter, center);
        sync(mRight, right);
        sync(mTools, tools);
    }

    private static void addAll(List<Action> target, ObjectAdapter source) {
        for (int i = 0; i < source.size(); i++) {
            target.add((Action) source.get(i));
        }
    }

    /**
     * Moves the matching actions out of the list, in the order of the ids
     */
    private static List<Action> pick(List<Action> from, int[] ids) {
        List<Action> result = new ArrayList<>();

        for (int id : ids) {
            for (int i = 0; i < from.size(); i++) {
                if (from.get(i).getId() == id) {
                    result.add(from.remove(i));
                    break;
                }
            }
        }

        return result;
    }

    /**
     * Incremental update, so the focused button survives
     */
    private static void sync(ArrayObjectAdapter adapter, List<Action> items) {
        for (int i = adapter.size() - 1; i >= 0; i--) {
            if (!items.contains(adapter.get(i))) {
                adapter.removeItems(i, 1);
            }
        }

        for (int i = 0; i < items.size(); i++) {
            if (i >= adapter.size() || adapter.get(i) != items.get(i)) {
                adapter.add(i, items.get(i));
            }
        }
    }
}
