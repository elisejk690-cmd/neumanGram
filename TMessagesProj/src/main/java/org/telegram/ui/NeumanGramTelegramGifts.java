package org.telegram.ui;

import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.Utilities;
import org.telegram.ui.Stars.StarsController;
import org.telegram.tgnet.tl.TL_stars;

import java.util.ArrayList;

/**
 * Read-only bridge to Telegram's live Star Gifts catalogue.
 *
 * This exposes Telegram gift metadata to neumanGram UI without invoking
 * Telegram purchase/send flows. Local neumanGram gifts must keep their own
 * balance and delivery implementation.
 */
public final class NeumanGramTelegramGifts {

    private NeumanGramTelegramGifts() {
    }

    /**
     * Loads the current Telegram catalogue and returns its StarGift entries.
     * The callback receives null if no catalogue could be loaded.
     */
    public static void load(int account, Utilities.Callback<ArrayList<TL_stars.StarGift>> callback) {
        if (callback == null) {
            return;
        }

        final StarsController controller = StarsController.getInstance(account);
        final NotificationCenter center = NotificationCenter.getInstance(account);

        if (controller.giftsLoaded) {
            callback.run(new ArrayList<>(controller.gifts));
            return;
        }

        final NotificationCenter.NotificationCenterDelegate[] observer = new NotificationCenter.NotificationCenterDelegate[1];
        observer[0] = (id, currentAccount, args) -> {
            if (id != NotificationCenter.starGiftsLoaded || currentAccount != account || !controller.giftsLoaded) {
                return;
            }
            center.removeObserver(observer[0], NotificationCenter.starGiftsLoaded);
            callback.run(new ArrayList<>(controller.gifts));
        };

        center.addObserver(observer[0], NotificationCenter.starGiftsLoaded);
        controller.loadStarGifts();

        // A load may have completed between the initial check and observer registration.
        if (controller.giftsLoaded) {
            center.removeObserver(observer[0], NotificationCenter.starGiftsLoaded);
            callback.run(new ArrayList<>(controller.gifts));
        }
    }
}
