package lekanich.messages;

import java.util.ResourceBundle;

/**
 * @author Lekanich
 */
public final class MagicBallBundle {
    private static final ResourceBundle BUNDLE = ResourceBundle.getBundle("messages.MagicBallBundle");
    private static final int COUNT = BUNDLE.keySet().size();

    private MagicBallBundle() {
    }

    public static int getMagicBallAdvicesCount() {
        return COUNT;
    }

    /**
     * @param index from 0 (inclusive) to {@link #getMagicBallAdvicesCount()} (exclusive)
     */
    public static String getMagicBallAdviceByIndex(final int index) {
        return BUNDLE.getString("wisdom.magic.ball." + (index + 1));
    }
}
