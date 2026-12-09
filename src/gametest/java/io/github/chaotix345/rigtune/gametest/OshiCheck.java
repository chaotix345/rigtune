package io.github.chaotix345.rigtune.gametest;

import io.github.chaotix345.rigtune.RigTune;
import io.github.chaotix345.rigtune.client.probe.HardwareProbe;
import io.github.chaotix345.rigtune.core.model.HardwareProfile;
//? if >=26.4 {
/*import oshi.spi.SystemInfoFactory;
import oshi.spi.SystemInfoProvider;
*///?} else
import oshi.SystemInfo;
import oshi.hardware.GraphicsCard;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.PowerSource;

import java.util.List;
import java.util.Locale;

// PR #106's review: 26.4 ships OSHI 7, which picks its implementation through SystemInfoFactory. If OSHI's FFM provider
// isn't available it can fall back to the native-free one, which reports less without failing, and HardwareProbe would
// quietly lose the card, CPU or RAM. This checks the provider in the running game and that RigTune's profile holds what
// OSHI reads; the logged lines are compared between 26.3 (OSHI 6, JNA) and 26.4 by hand.
final class OshiCheck {
	private static final long MIB = 1024L * 1024L;

	private OshiCheck() {
	}

	static void run(HardwareProfile hw) {
		//? if >=26.4 {
		/*SystemInfoProvider provider = SystemInfoFactory.create();
		String impl = provider.getClass().getName();
		check(impl.startsWith("oshi.ffm."), "OSHI's provider is the FFM one, not the native-free fallback: " + impl);
		HardwareAbstractionLayer hal = provider.getHardware();
		*///?} else {
		String impl = SystemInfo.class.getName();
		HardwareAbstractionLayer hal = new SystemInfo().getHardware();
		//?}
		String cpu = hal.getProcessor().getProcessorIdentifier().getName().trim();
		long ramMb = hal.getMemory().getTotal() / MIB;
		RigTune.LOGGER.info("OshiCheck: provider {}; CPU {} ({} cores / {} threads); RAM {} MB", impl, cpu,
				hal.getProcessor().getPhysicalProcessorCount(), hal.getProcessor().getLogicalProcessorCount(), ramMb);
		check(!cpu.isEmpty() && cpu.equals(hw.cpu().name()), "RigTune's CPU is OSHI's: " + hw.cpu().name() + " vs " + cpu);
		check(ramMb > 0 && ramMb == hw.totalRamMb(), "RigTune's RAM is OSHI's: " + hw.totalRamMb() + " vs " + ramMb);
		int cards = 0;
		for (GraphicsCard card : hal.getGraphicsCards()) {
			cards++;
			RigTune.LOGGER.info("OshiCheck: card {} ({}), VRAM {} MB", card.getName(), card.getVendor(), card.getVRam() / MIB);
		}
		List<HardwareProbe.Card> probed = HardwareProbe.slowPart().join().cards();
		check(probed.size() == cards, "RigTune's probe lists OSHI's cards: " + probed);
		RigTune.LOGGER.info("OshiCheck: RigTune's GPU {} with {} MB VRAM", hw.gpu().renderer(), hw.gpu().vramMb());
		// CI's Linux VMs may have no card OSHI can name; a Windows PC always has one.
		if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows")) {
			check(cards > 0, "OSHI lists the graphics card");
		}
		// The battery: OSHI's power sources without the placeholder Windows reports on desktops ("System Battery" with an
		// unknown device and chemistry and a capacity of 1). The rule is written out here rather than calling HardwareProbe's
		// filter: a source counts when its device or chemistry is known and its capacity is above 1.
		int sources = 0;
		int notCounted = 0;
		boolean battery = false;
		boolean discharging = false;
		for (PowerSource source : hal.getPowerSources()) {
			sources++;
			RigTune.LOGGER.info("OshiCheck: power source {} / {} / {}, capacity {} of {} (design {}), online {}, discharging {}",
					source.getName(), source.getDeviceName(), source.getChemistry(), source.getCurrentCapacity(), source.getMaxCapacity(),
					source.getDesignCapacity(), source.isPowerOnLine(), source.isDischarging());
			boolean unnamed = (source.getDeviceName() == null || "unknown".equalsIgnoreCase(source.getDeviceName()))
					&& (source.getChemistry() == null || "unknown".equalsIgnoreCase(source.getChemistry()));
			if (unnamed || Math.max(source.getMaxCapacity(), source.getDesignCapacity()) <= 1) {
				notCounted++;
			} else {
				battery = true;
				discharging |= !source.isPowerOnLine() && source.isDischarging();
			}
		}
		RigTune.LOGGER.info("OshiCheck: {} power source(s), {} not a battery; RigTune's battery {}, on battery {}", sources, notCounted,
				hw.hasBattery(), hw.onBattery());
		// On a desktop with only the placeholder, both must be false.
		check(hw.hasBattery() == battery, "RigTune's battery is OSHI's real batteries, the placeholder not counted (" + sources + " source(s), "
				+ notCounted + " not counted): " + hw.hasBattery() + " vs " + battery);
		check(hw.onBattery() == discharging, "RigTune's on-battery is OSHI's discharging batteries: " + hw.onBattery() + " vs " + discharging);
	}

	private static void check(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError("Check failed: " + message);
		}
	}
}
