package lekanich;

import org.junit.Assert;
import org.junit.Test;

public class MagicBallAdviseTest {
	@Test
	public void reusesAnswerInsideShortTimeout() {
		Assert.assertTrue(MagicBallAdvise.needToReuse(0));
		Assert.assertTrue(MagicBallAdvise.needToReuse(2));
	}

	@Test
	public void reusesAnswerByChanceInsideLongTimeout() {
		boolean reused = false;
		boolean refreshed = false;
		for (int i = 0; i < 200; i++) {
			if (MagicBallAdvise.needToReuse(3)) {
				reused = true;
			} else {
				refreshed = true;
			}
		}
		Assert.assertTrue(reused);
		Assert.assertTrue(refreshed);
	}

	@Test
	public void neverReusesAnswerAfterLongTimeout() {
		Assert.assertFalse(MagicBallAdvise.needToReuse(6));
	}
}
