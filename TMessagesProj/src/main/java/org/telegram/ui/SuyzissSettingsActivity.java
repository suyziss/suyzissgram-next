package org.telegram.ui;

import android.content.Context;
import android.view.View;

import org.telegram.messenger.R;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/**
 * SuyzissGram's own settings hub.
 *
 * Feature pages are intentionally introduced incrementally; this screen does not
 * advertise unfinished controls as working settings.
 */
public class SuyzissSettingsActivity extends UniversalFragment {
    private static final int CATEGORY_MAIN = 1;
    private static final int CATEGORY_APPEARANCE = 2;
    private static final int CATEGORY_CHATS = 3;
    private static final int CATEGORY_PLUGINS = 4;
    private static final int CATEGORY_OTHER = 5;

    private final int category;

    public SuyzissSettingsActivity() {
        this(0);
    }

    private SuyzissSettingsActivity(int category) {
        this.category = category;
    }

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        fragmentView = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        return fragmentView;
    }

    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    protected CharSequence getTitle() {
        if (category == CATEGORY_MAIN) return getString(R.string.SuyzissCategoryMain);
        if (category == CATEGORY_APPEARANCE) return getString(R.string.SuyzissCategoryAppearance);
        if (category == CATEGORY_CHATS) return getString(R.string.SuyzissCategoryChats);
        if (category == CATEGORY_PLUGINS) return getString(R.string.SuyzissCategoryPlugins);
        if (category == CATEGORY_OTHER) return getString(R.string.SuyzissCategoryOther);
        return getString(R.string.SuyzissGramSettings);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (category == 0) {
            items.add(UItem.asHeader(getString(R.string.SuyzissGramSettings)));
            items.add(UItem.asButton(CATEGORY_MAIN, R.drawable.settings_account, getString(R.string.SuyzissCategoryMain)));
            items.add(UItem.asButton(CATEGORY_APPEARANCE, R.drawable.settings_language, getString(R.string.SuyzissCategoryAppearance)));
            items.add(UItem.asButton(CATEGORY_CHATS, R.drawable.settings_chat, getString(R.string.SuyzissCategoryChats)));
            items.add(UItem.asButton(CATEGORY_PLUGINS, R.drawable.settings_data, getString(R.string.SuyzissCategoryPlugins)));
            items.add(UItem.asButton(CATEGORY_OTHER, R.drawable.settings_data, getString(R.string.SuyzissCategoryOther)));
            items.add(UItem.asShadow(getString(R.string.SuyzissComingSoon)));
            return;
        }

        if (category == CATEGORY_PLUGINS) {
            items.add(UItem.asHeader(getString(R.string.SuyzissCategoryPlugins)));
            items.add(UItem.asHeader(getString(R.string.SuyzissPluginEmpty)));
            items.add(UItem.asShadow(getString(R.string.SuyzissPluginSdkStatus)));
            return;
        }

        items.add(UItem.asHeader(getTitle()));
        items.add(UItem.asShadow(getString(R.string.SuyzissComingSoon)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (category == 0 && item.id >= CATEGORY_MAIN && item.id <= CATEGORY_OTHER) {
            presentFragment(new SuyzissSettingsActivity(item.id));
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
