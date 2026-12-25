package org.telegram.ui;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.Utilities;
import org.telegram.ui.Stars.StarsController;
import org.telegram.tgnet.tl.TL_stars;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Read-only bridge to Telegram's live Star Gifts catalogue.
 *
 * The returned objects are the actual catalogue entries from Telegram,
 * including their original sticker documents and Telegram-defined prices.
 * This class does not invent gift entries or trigger purchase/send operations.
 */
public final class NeumanGramTelegramGifts {

    private NeumanGramTelegramGifts() {
    }

    /**
     * Loads the current Telegram catalogue and returns its StarGift entries.
     * The callback is always delivered on the UI thread and exactly once.
     * A null result means that the catalogue could not be loaded.
     */
    public static void load(int account, Utilities.Callback<ArrayList<TL_stars.StarGift>> callback) {
        if (callback == null) {
            return;
        }
        if (account < 0 || account >= org.telegram.messenger.UserConfig.MAX_ACCOUNT_COUNT
                || !org.telegram.messenger.UserConfig.getInstance(account).isClientActivated()) {
            AndroidUtilities.runOnUIThread(() -> callback.run(null));
            return;
        }

        final StarsController controller = StarsController.getInstance(account);
        final NotificationCenter center = NotificationCenter.getInstance(account);

        if (controller.giftsLoaded) {
            ArrayList<TL_stars.StarGift> gifts = new ArrayList<>(controller.gifts);
            AndroidUtilities.runOnUIThread(() -> callback.run(gifts));
            return;
        }

        final AtomicBoolean completed = new AtomicBoolean(false);
        final NotificationCenter.NotificationCenterDelegate[] observer =
                new NotificationCenter.NotificationCenterDelegate[1];

        Runnable deliver = () -> {
            if (!completed.compareAndSet(false, true)) {
                return;
            }
            center.removeObserver(observer[0], NotificationCenter.starGiftsLoaded);
            ArrayList<TL_stars.StarGift> gifts = controller.giftsLoaded
                    ? new ArrayList<>(controller.gifts) : null;
            AndroidUtilities.runOnUIThread(() -> callback.run(gifts));
        };

        observer[0] = (id, currentAccount, args) -> {
            if (id == NotificationCenter.starGiftsLoaded
                    && currentAccount == account && controller.giftsLoaded) {
                deliver.run();
            }
        };

        center.addObserver(observer[0], NotificationCenter.starGiftsLoaded);
        controller.loadStarGifts();

        // Close the race where Telegram finishes loading while the observer is registered.
        if (controller.giftsLoaded) {
            deliver.run();
        }
    }
}
