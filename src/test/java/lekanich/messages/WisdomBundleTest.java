package lekanich.messages;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.Set;
import lekanich.messages.WisdomBundle.Advice;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author Lekanich
 */
public class WisdomBundleTest {
	private static final String[] BUNDLE_NAMES = {
			"messages.PlatoBundle", "messages.SocratesBundle", "messages.GandhiBundle", "messages.WisdomBundle"
	};

	@Test
	public void checkAdviceKeys() {
		Assert.assertNotEquals(0, WisdomBundle.getAmount());

		for (int i = 0; i < WisdomBundle.getAmount(); i++) {
			Optional<Advice> optional = WisdomBundle.getAdvice(i);
			Assert.assertTrue("Advice not found by index: " + i, optional.isPresent());
			Assert.assertNotNull("Advice message not found by index: " + i, optional.get().getMessage());
			Assert.assertNotNull(optional.get().getTitle());
		}
	}

	/**
	 * Checks the English (root) texts only: different English quotes can have the same translation.
	 */
	@Test
	public void checkNoDuplicatedQuotes() {
		final Map<String, List<String>> messages = new HashMap<>();
		for (String name : BUNDLE_NAMES) {
			final ResourceBundle bundle = ResourceBundle.getBundle(name, Locale.ROOT);
			for (String key : bundle.keySet()) {
				messages.computeIfAbsent(bundle.getString(key), k -> new ArrayList<>()).add(name + ":" + key);
			}
		}

		final List<Map.Entry<String, List<String>>> duplicatedValues = messages.entrySet().stream()
				.filter(e -> e.getValue().size() > 1)
				.toList();
		Assert.assertTrue("Duplicated messages: " + duplicatedValues, duplicatedValues.isEmpty());
	}

	@Test
	public void checkTranslationsHaveAllKeys() {
		for (String name : BUNDLE_NAMES) {
			final Set<String> expected = ResourceBundle.getBundle(name, Locale.ROOT).keySet();
			final Set<String> actual = ResourceBundle.getBundle(name, Locale.forLanguageTag("uk")).keySet();
			Assert.assertEquals("Ukrainian keys differ in " + name, expected, actual);
		}
	}

	@Test
	public void checkMessagesFormatCorrectly() {
		for (String name : BUNDLE_NAMES) {
			final ResourceBundle bundle = ResourceBundle.getBundle(name);
			for (String key : bundle.keySet()) {
				final String raw = bundle.getString(key);
				final String where = name + ":" + key;
				Assert.assertFalse("Backtick in " + where, raw.contains("`"));
				// only a doubled quote may change: a stray ' or { would alter the text
				Assert.assertEquals("Bad format in " + where, raw.replace("''", "'"), WisdomBundle.message(bundle, key));
			}
		}
	}

	@Test
	public void checkMagicBallMessages() {
		Assert.assertEquals(20, MagicBallBundle.getMagicBallAdvicesCount());
		for (int i = 0; i < MagicBallBundle.getMagicBallAdvicesCount(); i++) {
			Assert.assertNotNull(MagicBallBundle.getMagicBallAdviceByIndex(i));
		}
	}
}
