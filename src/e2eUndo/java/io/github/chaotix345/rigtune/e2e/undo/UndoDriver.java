package io.github.chaotix345.rigtune.e2e.undo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.chaotix345.rigtune.client.RigTuneClient;
import io.github.chaotix345.rigtune.client.probe.SettingsBridge;
import io.github.chaotix345.rigtune.client.ui.RigTuneController;
import io.github.chaotix345.rigtune.client.ui.HistoryScreen;
import io.github.chaotix345.rigtune.client.ui.Texts;
import io.github.chaotix345.rigtune.client.ui.UndoScreen;
import io.github.chaotix345.rigtune.core.history.UndoPlan;
import io.github.chaotix345.rigtune.core.profile.ProfileView;
import io.github.chaotix345.rigtune.core.model.Action;
import io.github.chaotix345.rigtune.core.model.Category;
import io.github.chaotix345.rigtune.core.model.Impact;
import io.github.chaotix345.rigtune.core.model.Recommendation;
import io.github.chaotix345.rigtune.core.notice.Notice;
import io.github.chaotix345.rigtune.core.notice.NoticeAction;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Drives RigTune (0.2 and later) for the end-to-end undo after a restart (plan review M14; tools/e2e/README.md). Compiled against
 * this repository's sources, unlike the self-update driver. Inert unless -Drigtune.e2e.phase is one of:
 * <ul>
 * <li>{@code mod-apply}: applies, in one Apply, "add" of the Modrinth project -Drigtune.e2e.addProject (slug
 * -Drigtune.e2e.addSlug) and "disable" of the loaded mod -Drigtune.e2e.disable; waits until both are staged; quits.</li>
 * <li>{@code mod-undo}: Undo last apply: records the plan, screenshots the confirmation screen, presses its Undo button,
 * waits until the reversals are staged, quits.</li>
 * <li>{@code mod-check}: records the loaded mods and what is left to undo, screenshots the undo screen, quits.</li>
 * <li>{@code upgrade-undo}, {@code upgrade-check} (tools/e2e/README.md, --undo-after-update): mod-undo and mod-check on an
 * instance a released RigTune updated, whose last Apply updated RigTune and disabled the mod -Drigtune.e2e.disable; the
 * undo waits until that mod's enable is staged (RigTune's own jars are never undone).</li>
 * <li>{@code entry-apply} (plan review B-M3): one Apply per slug:project pair of -Drigtune.e2e.entryMods, each staged
 * before the next; quits.</li>
 * <li>{@code entry-undo}: Undo this on the entry -Drigtune.e2e.entryId (the older Apply): records undoPlanFor's plan,
 * screenshots UndoScreen for that entry, presses its Undo button, waits until the disable of -Drigtune.e2e.entryMod is
 * staged; quits.</li>
 * <li>{@code entry-check}: records the loaded mods and what is left to undo on that entry, quits.</li>
 * <li>{@code profile-apply} (v0.4, plan review P-H1; tools/e2e/README.md "v0.4 runs"): the switches of the JSON file
 * -Drigtune.e2e.profilePlan, one Apply each in this start: mode settings applies each switch's settings (vanilla and
 * config keys) through the controller's Apply, as a profile switch does (the stand-in); mode profile switches to each
 * named profile through {@link #switchProfile}. Records every setting before the first switch; screenshots History.</li>
 * <li>{@code profile-undo}: Undo last twice (UndoScreen and its Undo button each time, waiting for the undo entry);
 * {@code profile-undo-all}: Undo all once. Both record each plan; quit (the helper writes the staged reverts).</li>
 * <li>{@code profile-check}, {@code profile-check-all}: records every setting and what is left to undo on each entry of
 * -Drigtune.e2e.entryIds; screenshots History; quits.</li>
 * <li>{@code kill-first}, {@code kill-second}, {@code kill-check} (v0.5 helper-kill, docs/v0.5/SPEC.md AC3f.5): screenshots
 * History with the harness's staged group; quits (the helper, if any, runs at the exit).</li>
 * <li>{@code guard-apply} (v0.5, AC3f.7): three Applies in one start, each after the one before has its outcome: the
 * report's update of -Drigtune.e2e.pinTarget (an installed mod pins it), the addition -Drigtune.e2e.reverseAdd (slug:project),
 * then the report's update of -Drigtune.e2e.reverseTarget (the staged addition's version declares that update incompatible).
 * Records each outcome (the status line); quits.</li>
 * <li>{@code stale-check} (v0.5, AC2H.6): the new version's first start on a seeded state whose staged group can never run;
 * waits 5 s after the report, screenshots History, quits. Every phase records each status line RigTune shows (statuses:
 * the text and every translation key in it).</li>
 * <li>{@code brand-apply} (v0.5, AC4j.3; the harness sets -Dminecraft.launcher.brand=theseus): Apply everything (every row
 * the report selects by default), records what it applied and the Apply's message, screenshots RigTune, quits.</li>
 * <li>{@code brand-cancel}: waits for the "held-mod-changes" notice, records it, screenshots RigTune, takes its Cancel them,
 * waits until pending.json holds no mod-file op, quits.</li>
 * </ul>
 * Results go to -Drigtune.e2e.out as driver-&lt;phase&gt;.json; screenshots to the instance's screenshots folder.
 */
public final class UndoDriver implements ClientModInitializer {
	private static final Logger LOGGER = LoggerFactory.getLogger("RigTune E2E undo");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().serializeNulls().create();
	private static final int SECOND = 20;
	private static final int READY_TIMEOUT = 180 * SECOND;
	private static final int STAGE_TIMEOUT = 120 * SECOND;
	private static final int WATCHDOG = 360 * SECOND;
	// LauncherRepairService.HELD_KEY (the held mod changes' notice).
	private static final String HELD_KEY = "held-mod-changes";

	private enum Step {
		WAIT_TITLE, WAIT_READY, ACT, WAIT_STAGED, WAIT_UNDONE, SHOT, QUIT, DONE
	}

	private final String phase = System.getProperty("rigtune.e2e.phase");
	private final String addSlug = System.getProperty("rigtune.e2e.addSlug");
	private final String addProject = System.getProperty("rigtune.e2e.addProject");
	private final String disable = System.getProperty("rigtune.e2e.disable");
	// B-M3: slug:project pairs, one Apply each (entry-apply); the older Apply's entry id and mod (entry-undo, entry-check).
	private final String entryMods = System.getProperty("rigtune.e2e.entryMods", "");
	private final String entryId = System.getProperty("rigtune.e2e.entryId");
	private final String entryMod = System.getProperty("rigtune.e2e.entryMod");
	// The profile part (profile-*): the plan file ({mode, switches: [{name, settings}]}) and the switch entries.
	private final String profilePlan = System.getProperty("rigtune.e2e.profilePlan");
	private final String entryIds = System.getProperty("rigtune.e2e.entryIds", "");
	// guard-apply (AC3f.7): the mod ids whose report updates are applied, and the slug:project added in between.
	private final String pinTarget = System.getProperty("rigtune.e2e.pinTarget", "");
	private final String reverseTarget = System.getProperty("rigtune.e2e.reverseTarget", "");
	private final String reverseAdd = System.getProperty("rigtune.e2e.reverseAdd", "");
	private int guardStep;
	// brand-cancel: the step tick Cancel them was taken at.
	private int cancelTick;
	private Component statusBefore;
	private final List<Map<String, Object>> statuses = new ArrayList<>();
	private String lastStatus;
	private final List<Map<String, Object>> undoPlans = new ArrayList<>();
	private JsonObject plan;
	private int undone;
	private int undosBefore;
	private final List<String> applyMessages = new ArrayList<>();
	private int applied;
	private final Map<String, Object> result = new LinkedHashMap<>();
	private final List<String> events = new ArrayList<>();
	private Path out;
	private Step step = Step.WAIT_TITLE;
	private int ticks;
	private int stepTicks;
	// mod-apply: the jar being disabled.
	private String disableFile;

	@Override
	public void onInitializeClient() {
		if (phase == null || !List.of("mod-apply", "mod-undo", "mod-check", "upgrade-undo", "upgrade-check", "entry-apply", "entry-undo", "entry-check",
				"profile-apply", "profile-undo", "profile-check", "profile-undo-all", "profile-check-all", "kill-first", "kill-second",
				"kill-check", "guard-apply", "stale-check", "brand-apply", "brand-cancel").contains(phase)) {
			return;
		}
		out = Path.of(System.getProperty("rigtune.e2e.out", "e2e-out")).toAbsolutePath();
		result.put("phase", phase);
		result.put("ok", false);
		result.put("error", null);
		result.put("events", events);
		result.put("statuses", statuses);
		event("undo driver loaded, phase " + phase + ", output " + out);
		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
	}

	private void tick(Minecraft minecraft) {
		if (step == Step.DONE) {
			return;
		}
		ticks++;
		stepTicks++;
		try {
			if (ticks > WATCHDOG) {
				fail(minecraft, "watchdog: still in step " + step + " after " + WATCHDOG / SECOND + " s");
				return;
			}
			RigTuneController controller = RigTuneClient.controller();
			recordStatus(controller);
			switch (step) {
				case WAIT_TITLE -> {
					if (minecraft.gui.screen() instanceof TitleScreen && minecraft.gui.overlay() == null) {
						ModContainer rigtune = FabricLoader.getInstance().getModContainer("rigtune").orElseThrow();
						result.put("rigtuneVersion", rigtune.getMetadata().getVersion().getFriendlyString());
						result.put("loadedMods", FabricLoader.getInstance().getAllMods().stream().map(m -> m.getMetadata().getId()).sorted().toList());
						Map<String, String> versions = new TreeMap<>();
						FabricLoader.getInstance().getAllMods().forEach(m -> versions.put(m.getMetadata().getId(),
								m.getMetadata().getVersion().getFriendlyString()));
						result.put("modVersions", versions);
						event("title screen");
						next(Step.WAIT_READY);
					}
				}
				// The report means the scan is done (the downloads need it) and no download is running.
				case WAIT_READY -> {
					if (stepTicks % SECOND == 0 && controller.report() != null) {
						event("report ready (online=" + controller.report().online() + ")");
						next(Step.ACT);
					} else if (stepTicks > READY_TIMEOUT) {
						fail(minecraft, "no report within " + READY_TIMEOUT / SECOND + " s");
					}
				}
				case ACT -> act(minecraft, controller);
				case WAIT_STAGED -> {
					if (stepTicks % 10 != 0) {
						return;
					}
					List<Map<String, Object>> ops = pendingOps();
					if (staged(ops) && phase.equals("entry-apply") && applied < entryMods().size()) {
						event("apply " + applied + " staged");
						next(Step.ACT);
					} else if (staged(ops)) {
						Files.createDirectories(out);
						Files.copy(pendingFile(), out.resolve("pending-" + phase + ".json"), StandardCopyOption.REPLACE_EXISTING);
						result.put("pendingOps", ops);
						Component status = controller.status();
						result.put("status", status == null ? null : status.getString());
						event("staged: " + ops.size() + " op(s) in pending.json");
						next(Step.SHOT);
					} else if (stepTicks > STAGE_TIMEOUT) {
						result.put("pendingOps", ops);
						fail(minecraft, "the changes were not staged within " + STAGE_TIMEOUT / SECOND + " s");
					}
				}
				// profile-undo(-all): an undo is carried out when its journal entry is there (staged keys wait for the helper).
				case WAIT_UNDONE -> {
					if (stepTicks % 10 != 0) {
						return;
					}
					int count = undoCount();
					if (count >= 0 && count > undosBefore + undone) {
						undone++;
						event("undo " + undone + " recorded");
						if (undone < (phase.equals("profile-undo") ? 2 : 1)) {
							next(Step.ACT);
						} else {
							result.put("undoPlans", undoPlans);
							result.put("settingsAfter", settings());
							next(Step.SHOT);
						}
					} else if (stepTicks > STAGE_TIMEOUT) {
						result.put("undoPlans", undoPlans);
						fail(minecraft, "undo " + (undone + 1) + " wasn't recorded in history.json within " + STAGE_TIMEOUT / SECOND + " s");
					}
				}
				case SHOT -> {
					if (stepTicks == SECOND) {
						screenshot(minecraft, "e2e-" + phase + "-2-after.png");
					} else if (stepTicks == 3 * SECOND) {
						next(Step.QUIT);
					}
				}
				case QUIT -> finish(minecraft);
				default -> {
				}
			}
		} catch (Throwable t) {
			LOGGER.error("E2E undo driver failed", t);
			fail(minecraft, t.toString());
		}
	}

	private void act(Minecraft minecraft, RigTuneController controller) {
		switch (phase) {
			case "mod-apply" -> {
				if (stepTicks == 1) {
					RigTuneClient.open(minecraft.gui.screen());
				} else if (stepTicks == SECOND) {
					screenshot(minecraft, "e2e-mod-apply-1-report.png");
				} else if (stepTicks == 2 * SECOND) {
					Path jar = modJar(disable);
					if (jar == null) {
						fail(minecraft, "mod " + disable + " isn't loaded from a jar in mods/");
						return;
					}
					disableFile = jar.getFileName().toString();
					// What the RigTune screen's Apply does with these two rows ticked.
					List<Recommendation> chosen = List.of(
							new Recommendation("add:" + addSlug, Category.ADD_MOD, Impact.LOW, "Install " + addSlug, "E2E test mod",
									new Action.AddMod(addSlug, addProject, addSlug), true),
							new Recommendation("disable:" + disable, Category.REMOVE_MOD, Impact.LOW, "Disable " + disable, "E2E test mod",
									new Action.DisableMod(disable, jar), true));
					Component message = controller.apply(chosen);
					result.put("applyMessage", message.getString());
					event("apply " + chosen.stream().map(Recommendation::id).toList() + ": " + message.getString());
					next(Step.WAIT_STAGED);
				}
			}
			case "mod-undo", "upgrade-undo" -> {
				if (stepTicks == 1) {
					UndoPlan plan = controller.undoPlan(false);
					recordPlan("undoPlan", plan);
					if (plan == null || plan.problem() != null || plan.isEmpty()) {
						fail(minecraft, "no undo plan: " + (plan == null ? "null" : plan.problem()));
						return;
					}
					result.put("undoOf", plan.undoOf());
					minecraft.gui.setScreen(new UndoScreen(minecraft.gui.screen(), controller, false));
				} else if (stepTicks == 2 * SECOND) {
					screenshot(minecraft, "e2e-" + phase + "-1-plan.png");
				} else if (stepTicks == 3 * SECOND && pressConfirm(minecraft)) {
					next(Step.WAIT_STAGED);
				}
			}
			case "entry-apply" -> {
				if (stepTicks == SECOND) {
					// One Apply per mod, as a player who ticks one Install row, applies, then comes back for another.
					String[] mod = entryMods().get(applied);
					List<Recommendation> chosen = List.of(new Recommendation("add:" + mod[0], Category.ADD_MOD, Impact.LOW,
							"Install " + mod[0], "E2E test mod", new Action.AddMod(mod[0], mod[1], mod[0]), true));
					Component message = controller.apply(chosen);
					applyMessages.add(message.getString());
					result.put("applyMessages", applyMessages);
					applied++;
					event("apply " + applied + " (add " + mod[0] + "): " + message.getString());
					next(Step.WAIT_STAGED);
				}
			}
			case "entry-undo" -> {
				if (stepTicks == 1) {
					// Undo this (SPEC item 6): the History screen's button opens this screen for the entry.
					UndoPlan plan = entryPlan(controller);
					recordPlan("entryPlan", plan);
					if (plan == null || plan.problem() != null || plan.isEmpty()) {
						fail(minecraft, "no plan for entry " + entryId + ": " + (plan == null ? "null" : plan.problem()));
						return;
					}
					result.put("undoOf", plan.undoOf());
					result.put("viaScreen", true);
					minecraft.gui.setScreen(new UndoScreen(minecraft.gui.screen(), controller, entryId));
				} else if (stepTicks == 2 * SECOND) {
					screenshot(minecraft, "e2e-entry-undo-1-plan.png");
				} else if (stepTicks == 3 * SECOND && pressConfirm(minecraft)) {
					next(Step.WAIT_STAGED);
				}
			}
			case "entry-check" -> {
				if (stepTicks == 1) {
					UndoPlan plan = entryPlan(controller);
					recordPlan("entryPlanAfter", plan);
					result.put("entryUndoableAfter", plan == null ? -1
							: (int) plan.items().stream().filter(i -> i.action() != UndoPlan.Action.SKIP).count());
					minecraft.gui.setScreen(new UndoScreen(minecraft.gui.screen(), controller, entryId));
				} else if (stepTicks == 2 * SECOND) {
					screenshot(minecraft, "e2e-entry-check-1-undo.png");
				} else if (stepTicks == 3 * SECOND) {
					next(Step.QUIT);
				}
			}
			case "mod-check", "upgrade-check" -> {
				if (stepTicks == 1) {
					UndoPlan plan = controller.undoPlan(false);
					recordPlan("undoPlanAfter", plan);
					result.put("undoableItems", plan == null ? -1
							: (int) plan.items().stream().filter(i -> i.action() != UndoPlan.Action.SKIP).count());
					minecraft.gui.setScreen(new UndoScreen(minecraft.gui.screen(), controller, false));
				} else if (stepTicks == 2 * SECOND) {
					screenshot(minecraft, "e2e-" + phase + "-1-undo.png");
				} else if (stepTicks == 3 * SECOND) {
					next(Step.QUIT);
				}
			}
			case "profile-apply" -> {
				JsonObject plan = plan();
				List<JsonElement> switches = new ArrayList<>();
				plan.getAsJsonArray("switches").forEach(switches::add);
				if (stepTicks == 1) {
					result.put("profileMode", plan.get("mode").getAsString());
					result.put("settingsBefore", settings());
				}
				int index = (stepTicks - 1) / SECOND;
				if ((stepTicks - 1) % SECOND == 0 && index < switches.size()) {
					// One switch per second, as a player who switches, then switches again before restarting.
					JsonObject sw = switches.get(index).getAsJsonObject();
					String name = sw.get("name").getAsString();
					Component message = "profile".equals(plan.get("mode").getAsString()) ? switchProfile(controller, name)
							: controller.apply(settingRecommendations(sw.getAsJsonObject("settings"), settings()));
					applyMessages.add(message.getString());
					result.put("applyMessages", applyMessages);
					event("switch " + (index + 1) + " (" + name + "): " + message.getString());
				} else if (stepTicks == switches.size() * SECOND + 1) {
					result.put("settingsAfter", settings());
					minecraft.gui.setScreen(new HistoryScreen(minecraft.gui.screen(), controller));
				} else if (stepTicks == (switches.size() + 2) * SECOND) {
					screenshot(minecraft, "e2e-profile-apply-1-history.png");
					next(Step.SHOT);
				}
			}
			case "profile-undo", "profile-undo-all" -> {
				boolean all = phase.equals("profile-undo-all");
				if (stepTicks == 1) {
					if (undone == 0) {
						undosBefore = undoCount();
						if (undosBefore < 0) {
							fail(minecraft, "couldn't read history.json before the undo");
							return;
						}
					}
					UndoPlan plan = controller.undoPlan(all);
					Map<String, Object> summary = new LinkedHashMap<>();
					summary.put("undoOf", plan == null ? null : plan.undoOf());
					summary.put("problem", plan == null ? "null plan" : plan.problem());
					summary.put("items", plan == null ? 0 : (int) plan.items().stream().filter(i -> i.action() != UndoPlan.Action.SKIP).count());
					summary.put("detail", plan == null ? List.of() : plan.items().stream()
							.map(i -> i.action() + " " + i.description() + (i.needsRestart() ? " (after a restart)" : "")
									+ (i.reason() == null ? "" : " (" + i.reason() + ")")).toList());
					undoPlans.add(summary);
					event("undo " + (undone + 1) + " plan: " + summary);
					if (plan == null || plan.problem() != null || plan.isEmpty()) {
						result.put("undoPlans", undoPlans);
						fail(minecraft, "no " + (all ? "Undo all" : "Undo last") + " plan: " + (plan == null ? "null" : plan.problem()));
						return;
					}
					minecraft.gui.setScreen(new UndoScreen(minecraft.gui.screen(), controller, all));
				} else if (stepTicks == 2 * SECOND) {
					screenshot(minecraft, "e2e-" + phase + "-" + (undone + 1) + "-plan.png");
				} else if (stepTicks == 3 * SECOND && pressConfirm(minecraft)) {
					next(Step.WAIT_UNDONE);
				}
			}
			case "profile-check", "profile-check-all" -> {
				if (stepTicks == 1) {
					result.put("settingsNow", settings());
					Map<String, Object> undoable = new LinkedHashMap<>();
					Map<String, Object> problems = new LinkedHashMap<>();
					for (String id : entryIds.isBlank() ? new String[0] : entryIds.split(",")) {
						UndoPlan plan = controller.undoPlanFor(id);
						undoable.put(id, plan == null ? -1 : (int) plan.items().stream().filter(i -> i.action() != UndoPlan.Action.SKIP).count());
						problems.put(id, plan == null ? "null plan" : plan.problem());
					}
					result.put("entryUndoable", undoable);
					result.put("entryProblems", problems);
					minecraft.gui.setScreen(new HistoryScreen(minecraft.gui.screen(), controller));
				} else if (stepTicks == 2 * SECOND) {
					screenshot(minecraft, "e2e-" + phase + "-1-history.png");
				} else if (stepTicks == 3 * SECOND) {
					next(Step.QUIT);
				}
			}
			case "kill-first", "kill-second", "kill-check" -> {
				if (stepTicks == 1) {
					minecraft.gui.setScreen(new HistoryScreen(minecraft.gui.screen(), controller));
				} else if (stepTicks == 2 * SECOND) {
					screenshot(minecraft, "e2e-" + phase + "-1-history.png");
				} else if (stepTicks == 3 * SECOND) {
					next(Step.QUIT);
				}
			}
			case "guard-apply" -> guard(minecraft, controller);
			case "brand-apply" -> {
				if (stepTicks == 1) {
					List<Recommendation> chosen = controller.report().recommendations().stream().filter(Recommendation::selectedByDefault).toList();
					result.put("applied", chosen.stream().map(Recommendation::id).toList());
					Component message = controller.apply(chosen);
					result.put("applyMessage", message.getString());
					event("apply everything (" + chosen.size() + " rows): " + message.getString());
					RigTuneClient.open(minecraft.gui.screen());
				} else if (stepTicks == 5 * SECOND) {
					screenshot(minecraft, "e2e-brand-apply-1-rigtune.png");
				} else if (stepTicks == 6 * SECOND) {
					next(Step.QUIT);
				}
			}
			case "brand-cancel" -> {
				if (stepTicks % 10 != 0) {
					return;
				}
				Notice held = controller.notices().stream().filter(n -> n.key().equals(HELD_KEY)).findFirst().orElse(null);
				if (!result.containsKey("heldNotice")) {
					if (held != null) {
						result.put("heldNotice", held.message().english());
						result.put("heldActions", held.actions().stream().map(NoticeAction::id).toList());
						RigTuneClient.open(minecraft.gui.screen());
						event("held notice: " + held.message().english());
					} else if (stepTicks > READY_TIMEOUT) {
						fail(minecraft, "no " + HELD_KEY + " notice within " + READY_TIMEOUT / SECOND + " s: "
								+ controller.notices().stream().map(Notice::key).toList());
					}
				} else if (!result.containsKey("cancelled")) {
					screenshot(minecraft, "e2e-brand-cancel-1-notice.png");
					controller.noticeAction(HELD_KEY, "cancel");
					result.put("cancelled", true);
					cancelTick = stepTicks;
					event("took Cancel them");
				} else if (ops().stream().noneMatch(op -> "ENABLE_FILE".equals(op.get("type")) || "DISABLE_FILE".equals(op.get("type")))) {
					result.put("pendingOps", ops());
					event("no mod-file op left in pending.json");
					next(Step.SHOT);
				} else if (stepTicks - cancelTick > STAGE_TIMEOUT) {
					fail(minecraft, "mod-file ops still in pending.json " + STAGE_TIMEOUT / SECOND + " s after Cancel them: " + ops());
				}
			}
			case "stale-check" -> {
				if (stepTicks == 5 * SECOND) {
					minecraft.gui.setScreen(new HistoryScreen(minecraft.gui.screen(), controller));
				} else if (stepTicks == 7 * SECOND) {
					screenshot(minecraft, "e2e-stale-check-1-history.png");
				} else if (stepTicks == 8 * SECOND) {
					next(Step.QUIT);
				}
			}
			default -> fail(minecraft, "unknown phase " + phase);
		}
	}

	// guard-apply: each Apply's outcome is the status line its downloads leave (the Apply itself only says they started).
	private void guard(Minecraft minecraft, RigTuneController controller) {
		if (stepTicks % 10 != 0) {
			return;
		}
		switch (guardStep) {
			case 0 -> {
				Recommendation pin = updateRow(controller, pinTarget);
				Recommendation reverse = updateRow(controller, reverseTarget);
				if (pin != null && reverse != null) {
					guardApply(controller, pin, "pin");
				} else if (stepTicks > READY_TIMEOUT) {
					fail(minecraft, "no update rows for " + pinTarget + " and " + reverseTarget + " in "
							+ controller.report().recommendations().stream().map(Recommendation::id).toList());
				}
			}
			case 1 -> {
				if (outcome(controller, "pin", "rigtune.status.download_failed")) {
					String[] add = reverseAdd.split(":", 2);
					guardApply(controller, new Recommendation("add:" + add[0], Category.ADD_MOD, Impact.LOW, "Install " + add[0], "E2E test mod",
							new Action.AddMod(add[0], add[1], add[0]), true), "add");
				}
			}
			case 2 -> {
				String[] add = reverseAdd.split(":", 2);
				if (outcome(controller, "add", "rigtune.status.restart") && ops().stream().anyMatch(op -> "ENABLE_FILE".equals(op.get("type")) && add[0].equals(op.get("modId")))) {
					guardApply(controller, updateRow(controller, reverseTarget), "reverse");
				}
			}
			case 3 -> {
				if (outcome(controller, "reverse", "rigtune.status.download_failed")) {
					result.put("pendingOps", ops());
					RigTuneClient.open(minecraft.gui.screen());
					next(Step.SHOT);
				}
			}
			default -> {
			}
		}
		int timeout = guardStep == 0 ? READY_TIMEOUT : STAGE_TIMEOUT;
		if (guardStep < 4 && step == Step.ACT && stepTicks > timeout) {
			fail(minecraft, "guard-apply step " + guardStep + " had no outcome within " + timeout / SECOND + " s");
		}
	}

	private static List<Map<String, Object>> ops() {
		try {
			return pendingOps();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static Recommendation updateRow(RigTuneController controller, String modId) {
		return controller.report() == null ? null
				: controller.report().recommendations().stream().filter(r -> r.id().equals("update:" + modId)).findFirst().orElse(null);
	}

	private void guardApply(RigTuneController controller, Recommendation rec, String name) {
		statusBefore = controller.status();
		Component message = controller.apply(List.of(rec));
		result.put(name + "Apply", message.getString());
		event("apply " + rec.id() + ": " + message.getString());
		guardStep++;
		stepTicks = 0;
	}

	// The Apply's outcome: a new status line holding `expectedKey` (finishDownloads sets one when the downloads are done:
	// rigtune.status.download_failed for a refusal, rigtune.status.restart for a staged change). Any other new line is
	// recorded and waited past, so the step fails on its timeout with what it saw.
	private boolean outcome(RigTuneController controller, String name, String expectedKey) {
		Component status = controller.status();
		if (status == null || status == statusBefore) {
			return false;
		}
		result.put(name + "Status", status.getString());
		if (!keys(status).contains(expectedKey)) {
			return false;
		}
		event(name + " outcome: " + status.getString());
		return true;
	}

	// Every status line RigTune shows, as it changes: its text and every translation key in it.
	private void recordStatus(RigTuneController controller) {
		Component status = controller == null ? null : controller.status();
		String text = status == null ? null : status.getString();
		if (text == null || text.equals(lastStatus)) {
			return;
		}
		lastStatus = text;
		Map<String, Object> seen = new LinkedHashMap<>();
		seen.put("t", String.format(Locale.ROOT, "%.1f", ticks / (double) SECOND));
		seen.put("keys", keys(status));
		seen.put("text", text);
		statuses.add(seen);
		event("status: " + text);
	}

	private static List<String> keys(Component component) {
		List<String> out = new ArrayList<>();
		if (component.getContents() instanceof TranslatableContents t) {
			out.add(t.getKey());
		}
		component.getSiblings().forEach(c -> out.addAll(keys(c)));
		return out;
	}

	// Switches to the profile `name` (a template or saved profile, matched by its shown name or id) the way the Profiles
	// screen's Switch does (ProfilesScreen.switchSelected: controller.switchProfile(id), one Apply labelled in
	// profiles.json) and returns its status message. The harness finds the entries in history.json itself.
	private Component switchProfile(RigTuneController controller, String name) {
		List<String> seen = new ArrayList<>();
		for (ProfileView p : controller.profiles()) {
			String shown = Texts.component(p.name()).getString();
			if (shown.equalsIgnoreCase(name) || p.id().equals(name)) {
				event("profile " + name + " = " + p.id());
				return controller.switchProfile(p.id());
			}
			seen.add(shown + " (" + p.id() + ")");
		}
		throw new IllegalStateException("no profile named " + name + "; profiles: " + seen);
	}

	// What a profile switch applies: one SetSetting per key whose value differs (docs/research/v0.4/profiles.md).
	private static List<Recommendation> settingRecommendations(JsonObject targets, Map<String, String> now) {
		List<Recommendation> out = new ArrayList<>();
		for (Map.Entry<String, JsonElement> e : targets.entrySet()) {
			String key = e.getKey();
			String value = e.getValue().getAsString();
			if (!value.equals(now.get(key))) {
				out.add(new Recommendation("setting:" + key, Category.SETTING, Impact.LOW, "Set " + key, "E2E profile switch stand-in",
						new Action.SetSetting(key, now.get(key), value), true));
			}
		}
		return out;
	}

	// Every setting RigTune reads (vanilla options and the config files it manages), as the journal names them.
	private static Map<String, String> settings() {
		return new TreeMap<>(SettingsBridge.read(Minecraft.getInstance()).values());
	}

	private JsonObject plan() {
		if (plan == null) {
			if (profilePlan == null) {
				throw new IllegalStateException("-Drigtune.e2e.profilePlan isn't set (profile-apply needs the plan file)");
			}
			try {
				plan = JsonParser.parseString(Files.readString(Path.of(profilePlan), StandardCharsets.UTF_8)).getAsJsonObject();
			} catch (IOException e) {
				throw new java.io.UncheckedIOException(e);
			}
		}
		return plan;
	}

	private static int undoCount() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("rigtune").resolve("history.json");
		try {
			if (!Files.isRegularFile(file)) {
				return 0;
			}
			int count = 0;
			for (JsonElement entry : JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("entries")) {
				count += "undo".equals(entry.getAsJsonObject().get("kind").getAsString()) ? 1 : 0;
			}
			return count;
		} catch (IOException | RuntimeException e) {
			return -1;
		}
	}

	// Press the confirmation screen's Undo button, as a player would; it carries out the plan it shows.
	private boolean pressConfirm(Minecraft minecraft) {
		Button confirm = minecraft.gui.screen() == null ? null : minecraft.gui.screen().children().stream()
				.filter(Button.class::isInstance).map(Button.class::cast)
				.filter(b -> b.getMessage().getContents() instanceof TranslatableContents t && t.getKey().equals("rigtune.undo.confirm"))
				.findFirst().orElse(null);
		if (confirm == null || !confirm.active) {
			fail(minecraft, "no active Undo button on " + minecraft.gui.screen());
			return false;
		}
		result.put("undoButton", confirm.getMessage().getString());
		confirm.onPress(new MouseButtonEvent(confirm.getX() + 1, confirm.getY() + 1, new MouseButtonInfo(0, 0)));
		event("pressed " + confirm.getMessage().getString());
		return true;
	}

	private List<String[]> entryMods() {
		return entryMods.isBlank() ? List.of() : List.of(entryMods.split(",")).stream().map(pair -> pair.split(":", 2)).toList();
	}

	// The per-entry plan behind Undo this (docs/v0.3/design/ws-b.md, "API for WS-H").
	private UndoPlan entryPlan(RigTuneController controller) {
		result.put("entryPlanMethod", "RigTuneController.undoPlanFor");
		return controller.undoPlanFor(entryId);
	}

	private boolean staged(List<Map<String, Object>> ops) {
		if (phase.equals("entry-apply")) {
			return entryMods().subList(0, applied).stream().allMatch(mod -> ops.stream()
					.anyMatch(op -> "ENABLE_FILE".equals(op.get("type")) && mod[0].equals(op.get("modId"))));
		}
		if (phase.equals("entry-undo")) {
			return ops.stream().anyMatch(op -> "DISABLE_FILE".equals(op.get("type")) && fileName(op.get("path")).startsWith(entryMod));
		}
		if (phase.equals("mod-apply")) {
			return ops.stream().anyMatch(op -> "ENABLE_FILE".equals(op.get("type")) && addSlug.equals(op.get("modId")))
					&& ops.stream().anyMatch(op -> "DISABLE_FILE".equals(op.get("type")) && fileName(op.get("path")).equals(disableFile));
		}
		if (phase.equals("upgrade-undo")) {
			return ops.stream().anyMatch(op -> "ENABLE_FILE".equals(op.get("type"))
					&& (disable.equals(op.get("modId")) || fileName(op.get("to")).startsWith(disable)));
		}
		// mod-undo: one reversal per change: a disable of the added jar, an enable of the disabled one.
		return ops.stream().anyMatch(op -> "DISABLE_FILE".equals(op.get("type")) && fileName(op.get("path")).startsWith(addSlug))
				&& ops.stream().anyMatch(op -> "ENABLE_FILE".equals(op.get("type")) && disable.equals(op.get("modId")));
	}

	private static String fileName(Object path) {
		return path instanceof String p ? Path.of(p).getFileName().toString() : "";
	}

	private void recordPlan(String key, UndoPlan plan) {
		if (plan == null) {
			result.put(key, null);
			return;
		}
		List<Map<String, Object>> items = new ArrayList<>();
		for (UndoPlan.Item item : plan.items()) {
			Map<String, Object> summary = new LinkedHashMap<>();
			summary.put("description", item.description());
			summary.put("action", item.action().name());
			summary.put("reason", item.reason());
			summary.put("needsRestart", item.needsRestart());
			summary.put("changeIds", item.changeIds());
			summary.put("opIds", item.opIds());
			items.add(summary);
		}
		Map<String, Object> summary = new LinkedHashMap<>();
		summary.put("undoOf", plan.undoOf());
		summary.put("at", plan.at());
		summary.put("problem", plan.problem());
		result.put(key + "Meta", summary);
		result.put(key, items);
		event(key + ": " + items.size() + " item(s), undoOf " + plan.undoOf() + ", problem " + plan.problem());
	}

	private static Path pendingFile() {
		return FabricLoader.getInstance().getConfigDir().resolve("rigtune").resolve("pending.json");
	}

	private static List<Map<String, Object>> pendingOps() throws IOException {
		if (!Files.isRegularFile(pendingFile())) {
			return List.of();
		}
		JsonObject plan = JsonParser.parseString(Files.readString(pendingFile(), StandardCharsets.UTF_8)).getAsJsonObject();
		List<Map<String, Object>> out = new ArrayList<>();
		for (JsonElement op : plan.getAsJsonArray("ops")) {
			Map<String, Object> summary = new LinkedHashMap<>();
			for (String field : List.of("type", "from", "to", "path", "modId", "group", "id")) {
				JsonElement value = op.getAsJsonObject().get(field);
				summary.put(field, value == null || value.isJsonNull() ? null : value.getAsString());
			}
			out.add(summary);
		}
		return out;
	}

	private static Path modJar(String modId) {
		ModContainer mod = modId == null ? null : FabricLoader.getInstance().getModContainer(modId).orElse(null);
		List<Path> paths = mod == null ? List.of() : mod.getOrigin().getPaths();
		return paths.size() == 1 && paths.getFirst().getFileName().toString().endsWith(".jar") ? paths.getFirst() : null;
	}

	private void next(Step nextStep) {
		step = nextStep;
		stepTicks = 0;
	}

	private void event(String message) {
		String line = String.format(Locale.ROOT, "t+%.1fs %s", ticks / (double) SECOND, message);
		events.add(line);
		LOGGER.info("[E2E] {}", line);
	}

	private void screenshot(Minecraft minecraft, String name) {
		Screenshot.grab(minecraft.gameDirectory, name, minecraft.gameRenderer.mainRenderTarget(), 1,
				message -> event("screenshot " + name + ": " + message.getString()));
	}

	private void fail(Minecraft minecraft, String error) {
		result.put("error", error);
		event("FAILED: " + error);
		finish(minecraft);
	}

	private void finish(Minecraft minecraft) {
		if (result.get("error") == null) {
			result.put("ok", true);
		}
		step = Step.DONE;
		event("quitting");
		try {
			Files.createDirectories(out);
			Files.writeString(out.resolve("driver-" + phase + ".json"), GSON.toJson(result), StandardCharsets.UTF_8);
		} catch (IOException e) {
			LOGGER.error("Could not write the E2E result", e);
		}
		// The title screen's Quit button, so RigTune's CLIENT_STOPPING hook starts the apply helper.
		minecraft.stop();
	}
}
