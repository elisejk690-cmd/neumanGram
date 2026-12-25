package org.telegram.ui;

import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.view.View;
import android.widget.Toast;

import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/** User-selectable launcher icons bundled with neumanGram for Business. */
public class NeumanGramIconActivity extends UniversalFragment {
    private static final String[] LABELS = {"Graphite N", "Nox", "Blue Star", "Purple NG", "Emerald", "Crystal"};
    private static final String[] ALIASES = {"DefaultIcon", "NoxIcon", "AquaIcon", "PremiumIcon", "TurboIcon", "VintageIcon"};
    @Override protected CharSequence getTitle() { return "Иконка приложения"; }
    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Значок neumanGram for Business"));
        for (int i = 0; i < LABELS.length; i++) items.add(UItem.asButton(i + 1, LABELS[i]));
        items.add(UItem.asShadow("Новый значок может появиться на рабочем столе не сразу: это зависит от лаунчера Android."));
    }
    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        int index = item.id - 1;
        if (index < 0 || index >= ALIASES.length || getParentActivity() == null) return;
        try {
            PackageManager pm = getParentActivity().getPackageManager();
            String pkg = getParentActivity().getPackageName();
            for (String alias : ALIASES) {
                ComponentName component = new ComponentName(pkg, pkg + "." + alias);
                pm.setComponentEnabledSetting(component, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
            }
            ComponentName selected = new ComponentName(pkg, pkg + "." + ALIASES[index]);
            pm.setComponentEnabledSetting(selected, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
            Toast.makeText(getParentActivity(), "Выбрана иконка: " + LABELS[index], Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(getParentActivity(), "Не удалось изменить иконку.", Toast.LENGTH_LONG).show();
        }
    }
    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
}