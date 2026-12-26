package com.liskovsoft.smartyoutubetv2.tv.ui.mod.leanback.search;

import androidx.core.content.ContextCompat;
import androidx.leanback.widget.SearchOrbView;
import androidx.leanback.widget.SpeechOrbView;
import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * UI Revamped: glass round buttons on the search bar, solid white when selected.<br/>
 * Only colors change. Zoom, pulse and the listening color of the mic stay as they are.
 */
public final class SearchOrbGlass {
    public static void apply(SearchOrbView orb, boolean focused) {
        int color = ContextCompat.getColor(orb.getContext(), focused ? R.color.search_orb_focused : R.color.search_orb_glass);
        int icon = ContextCompat.getColor(orb.getContext(), focused ? R.color.search_orb_focused_icon : R.color.orb_icon_color);
        SearchOrbView.Colors colors = new SearchOrbView.Colors(color, color, icon);

        if (orb instanceof SpeechOrbView) {
            ((SpeechOrbView) orb).setNotListeningOrbColors(colors);
        }

        orb.setOrbColors(colors);
    }
}
