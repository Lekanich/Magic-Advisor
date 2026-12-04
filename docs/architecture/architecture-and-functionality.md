# Magic Advisor: Architecture and Functionality

## 1. Purpose

Magic Advisor is a plugin for JetBrains IDEs. It adds two actions to the **Tools** menu. Each action shows a text in a notification balloon.

- **Get Wisdom** shows a random quote from a philosopher.
- **Magic Ball** shows a random answer, in the style of a Magic 8-Ball.

The plugin has no settings, no tool window, and no background service.

## 2. Terms

| Term | Meaning |
|------|---------|
| Quote | A text that the **Get Wisdom** action shows. |
| Answer | A text that the **Magic Ball** action shows. |
| Bundle | A `.properties` file with texts. |
| Balloon | A notification that the IDE shows and then hides. |
| EDT | The event dispatch thread of the IDE. |

## 3. Project layout

| Path | Content |
|------|---------|
| `src/main/java/lekanich` | Actions and helper classes. |
| `src/main/java/lekanich/messages` | Bundle classes. |
| `src/main/java/icons` | `WisdomIcons`. |
| `src/main/resources/META-INF/plugin.xml` | Plugin descriptor. |
| `src/main/resources/messages` | Bundle files with the texts. |
| `src/main/resources/icons` | SVG icons for light and dark themes. |
| `src/main/resources/deprecated` | Russian bundles. The plugin does not load them. |
| `src/test/java/lekanich/messages` | `WisdomBundleTest`. |
| `build.gradle.kts`, `gradle.properties` | Build configuration. |

All source code is Java. The build uses Lombok.

## 4. Plugin descriptor

The file `plugin.xml` declares these items:

- **Plugin id:** `lekanich.magic-advisor`.
- **Dependency:** `com.intellij.modules.platform`. The plugin works in all JetBrains IDEs.
- **Notification group:** id `Magic Advisor`, display type `BALLOON`.
- **Error handler:** `JetBrainsMarketplaceErrorReportSubmitter`.
- **Action group:** id `advisor`. It is in `ToolsMenu` at the first position. It holds two actions:
  - `lekanich.GetAdvise` with the text "Get Wisdom" and the icon `WisdomIcons.PHILOSOPHY`.
  - `lekanich.MagicBallAdvise` with the text "Magic Ball" and the icon `WisdomIcons.BALL`.

## 5. Components

### Actions

- `GetAdvise` extends `AnAction`. It selects a quote and shows it. The title of the balloon is the name of the author.
- `MagicBallAdvise` extends `AnAction`. It selects an answer and shows it. The title is "Magic Ball 8".
- Both actions return `true` from `isDumbAware()`. They work while the IDE builds indexes.

### Helper classes

- `NotificationCenter` returns the registered notification group `Magic Advisor`.
- `Randomizer` wraps one `java.util.Random` object. It has the method `nextInt(bound)`.

### Bundle classes

- `CommonBundle` holds titles, author names, and the fallback text `wisdom.dummy.answer`.
- `MagicBallBundle` holds 20 answers. It has a fixed list of 20 keys.
- `WisdomBundle` collects the quotes of all authors. See section 7.

### Icons

`WisdomIcons` loads the icons `PHILOSOPHY` and `BALL` with `IconLoader`.

## 6. Data flow

1. The user chooses an action in the **Tools** menu.
2. The IDE calls `actionPerformed` on the EDT.
3. The action selects a random index with `Randomizer`.
4. The action reads the text from a bundle.
5. The action creates a `Notification` of type `INFORMATION` in the group `Magic Advisor`.
6. The action sets the title.
7. `Notifications.Bus.notify` shows the balloon in the current project.

If a text is not available, the action shows the fallback text `wisdom.dummy.answer`.

## 7. Quote selection

`WisdomBundle` loads one bundle for each value of the `Author` enum. The order is:

1. `PLATO`
2. `SOCRATES`
3. `GANDHI`
4. `COMMON`

At class load time, `WisdomBundle` does these steps:

1. It reads the size of each bundle.
2. It builds one global index. The index maps a number to a bundle key.
3. It makes `getAmount()` and `getAdvice(int)` available.

`GetAdvise` selects one number from 0 to `getAmount() - 1`. Each quote has the same chance. An author with more quotes appears more often. Plato and Gandhi have the most quotes.

`getAdvice(int)` returns an `Optional<Advice>`. An `Advice` has a message and a title.

## 8. Magic Ball repeat rule

`MagicBallAdvise` keeps the last answer and the time it was shown. It stores both in the static field `LAST_VALUE`. This field is an `AtomicReference`.

On each click, the action measures the time since the last answer:

| Time since last answer | Result |
|------------------------|--------|
| 2 seconds or less | The action shows the same answer. |
| More than 2 and up to 5 seconds | The action shows the same answer with a chance of 50%. |
| More than 5 seconds | The action selects a new answer. |

When the action repeats an answer, it also sets a new time. A user who clicks fast keeps the same answer.

## 9. Threading and state

- All code runs on the EDT, inside `actionPerformed`.
- `LAST_VALUE` is the only mutable shared state.
- `Random` is thread-safe.
- `WisdomBundle` initializes on first use.

## 10. Current functionality

| Feature | Behavior |
|---------|----------|
| Get Wisdom | Shows a quote from Plato, Socrates, Gandhi, or a common author. |
| Magic Ball | Shows one of 20 answers. |
| Language | English only. |
| Error report | The IDE sends reports with the Marketplace submitter. |
| Platform | Build 243 and later. There is no upper limit. |

The user does not enter a question for the Magic Ball. The plugin does not read any input.

## 11. Tests

The project has one test: `WisdomBundleTest` (JUnit 4). It checks these items:

- The number of quotes is not zero.
- Each index gives a quote with a message and a title.
- No two quotes have the same text.

No test covers the actions, the repeat rule, or `plugin.xml`.

## 12. Known limits

- The `README.md` says the answer appears in the event log. The plugin shows a balloon.
- The actions do not override `getActionUpdateThread()`. The platform can log a warning.
- `WisdomBundle` builds the index from `keySet()`. The order is not stable between runs.
- `CHANGELOG.md` is behind `pluginVersion` in `gradle.properties`.
- The names are not consistent. The code uses "Advise" and "Advice". The user interface uses "Wisdom".
- The Russian bundles in `deprecated/` have no effect.
