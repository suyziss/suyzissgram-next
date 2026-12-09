package org.telegram.ui;

import android.content.Context;
import android.view.View;

import org.telegram.messenger.R;
import org.telegram.messenger.LocaleController;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/**
 * SuyzissGram settings hub.
 *
 * Native Telegram settings are reused for features that already have a
 * complete implementation. Suyziss-specific pages are added independently
 * when their functionality is ready.
 */
public class SuyzissSettingsActivity extends UniversalFragment {
    private static final int CATEGORY_MAIN = 1;
    private static final int CATEGORY_APPEARANCE = 2;
    private static final int CATEGORY_CHATS = 3;
    private static final int CATEGORY_PLUGINS = 4;
    private static final int CATEGORY_OTHER = 5;

    private static final int OPEN_LANGUAGE = 10;
    private static final int OPEN_NOTIFICATIONS = 11;
    private static final int OPEN_DATA = 12;
    private static final int OPEN_PRIVACY = 13;

    private static final int OPEN_THEMES = 20;
    private static final int OPEN_NIGHT_MODE = 21;

    private static final int OPEN_CHAT_APPEARANCE = 30;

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
        if (category == CATEGORY_MAIN) return LocaleController.getString("SuyzissCategoryMain", R.string.SuyzissCategoryMain);
        if (category == CATEGORY_APPEARANCE) return LocaleController.getString("SuyzissCategoryAppearance", R.string.SuyzissCategoryAppearance);
        if (category == CATEGORY_CHATS) return LocaleController.getString("SuyzissCategoryChats", R.string.SuyzissCategoryChats);
        if (category == CATEGORY_PLUGINS) return LocaleController.getString("SuyzissCategoryPlugins", R.string.SuyzissCategoryPlugins);
        if (category == CATEGORY_OTHER) return LocaleController.getString("SuyzissCategoryOther", R.string.SuyzissCategoryOther);
        return LocaleController.getString("SuyzissGramSettings", R.string.SuyzissGramSettings);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (category == 0) {
            items.add(UItem.asHeader(LocaleController.getString("SuyzissGramSettings", R.string.SuyzissGramSettings)));
            items.add(UItem.asButton(CATEGORY_MAIN, R.drawable.settings_account, LocaleController.getString("SuyzissCategoryMain", R.string.SuyzissCategoryMain)));
            items.add(UItem.asButton(CATEGORY_APPEARANCE, R.drawable.settings_language, LocaleController.getString("SuyzissCategoryAppearance", R.string.SuyzissCategoryAppearance)));
            items.add(UItem.asButton(CATEGORY_CHATS, R.drawable.settings_chat, LocaleController.getString("SuyzissCategoryChats", R.string.SuyzissCategoryChats)));
            items.add(UItem.asButton(CATEGORY_PLUGINS, R.drawable.settings_data, LocaleController.getString("SuyzissCategoryPlugins", R.string.SuyzissCategoryPlugins)));
            items.add(UItem.asButton(CATEGORY_OTHER, R.drawable.settings_data, LocaleController.getString("SuyzissCategoryOther", R.string.SuyzissCategoryOther)));
            return;
        }

        if (category == CATEGORY_MAIN) {
            items.add(UItem.asHeader(getTitle()));
            items.add(UItem.asButton(OPEN_LANGUAGE, R.drawable.settings_language, LocaleController.getString("Language", R.string.Language)));
            items.add(UItem.asButton(OPEN_NOTIFICATIONS, R.drawable.settings_data, LocaleController.getString("NotificationsAndSounds", R.string.NotificationsAndSounds)));
            items.add(UItem.asButton(OPEN_DATA, R.drawable.settings_data, LocaleController.getString("DataSettings", R.string.DataSettings)));
            items.add(UItem.asButton(OPEN_PRIVACY, R.drawable.settings_account, LocaleController.getString("PrivacySettings", R.string.PrivacySettings)));
            return;
        }

        if (category == CATEGORY_APPEARANCE) {
            items.add(UItem.asHeader(getTitle()));
            items.add(UItem.asButton(OPEN_THEMES, R.drawable.settings_language, LocaleController.getString("SuyzissOpenThemes", R.string.SuyzissOpenThemes)));
            items.add(UItem.asButton(OPEN_NIGHT_MODE, R.drawable.settings_data, LocaleController.getString("SuyzissOpenNightMode", R.string.SuyzissOpenNightMode)));
            return;
        }

        if (category == CATEGORY_CHATS) {
            items.add(UItem.asHeader(getTitle()));
            items.add(UItem.asButton(OPEN_CHAT_APPEARANCE, R.drawable.settings_chat, LocaleController.getString("SuyzissOpenChatAppearance", R.string.SuyzissOpenChatAppearance)));
            return;
        }

        if (category == CATEGORY_PLUGINS) {
            items.add(UItem.asHeader(getTitle()));
            items.add(UItem.asHeader(LocaleController.getString("SuyzissPluginEmpty", R.string.SuyzissPluginEmpty)));
            items.add(UItem.asShadow(LocaleController.getString("SuyzissPluginSdkStatus", R.string.SuyzissPluginSdkStatus)));
            return;
        }

        items.add(UItem.asHeader(getTitle()));
        items.add(UItem.asShadow(LocaleController.getString("SuyzissComingSoon", R.string.SuyzissComingSoon)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (category == 0 && item.id >= CATEGORY_MAIN && item.id <= CATEGORY_OTHER) {
            presentFragment(new SuyzissSettingsActivity(item.id));
            return;
        }

        switch (item.id) {
            case OPEN_LANGUAGE:
                presentFragment(new LanguageSelectActivity());
                break;
            case OPEN_NOTIFICATIONS:
                presentFragment(new NotificationsSettingsActivity());
                break;
            case OPEN_DATA:
                presentFragment(new DataSettingsActivity());
                break;
            case OPEN_PRIVACY:
                presentFragment(new PrivacySettingsActivity());
                break;
            case OPEN_THEMES:
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_THEMES_BROWSER));
                break;
            case OPEN_NIGHT_MODE:
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_NIGHT));
                break;
            case OPEN_CHAT_APPEARANCE:
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                break;
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
