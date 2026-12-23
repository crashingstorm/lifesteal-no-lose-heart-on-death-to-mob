package keephearts;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public final class Hearts {
	// Ticks to wait after respawn (20 = 1 second) so Lifesteal can finish.
	private static final int WAIT = 20;
	private static final Map<UUID, Integer> LAST = new HashMap<>();
	private static final Map<UUID, int[]> PENDING = new HashMap<>(); // {hearts, ticks alive}

	public static void died(ServerPlayer player, DamageSource source) {
		UUID id = player.getUUID();
		if (isOtherPlayer(source.getEntity(), player) || isOtherPlayer(player.getKillCredit(), player)) {
			PENDING.remove(id); // a player kill: Lifesteal handles it normally
		} else if (LAST.containsKey(id)) {
			PENDING.putIfAbsent(id, new int[] { LAST.get(id), 0 });
		}
	}

	private static boolean isOtherPlayer(Object killer, ServerPlayer victim) {
		return killer instanceof Player && killer != victim;
	}

	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isAlive() && !PENDING.containsKey(player.getUUID())) {
				LAST.put(player.getUUID(), hearts(player));
			}
		}
		for (UUID id : PENDING.keySet().toArray(new UUID[0])) {
			ServerPlayer player = server.getPlayerList().getPlayer(id);
			int[] p = PENDING.get(id);
			if (player == null || !player.isAlive() || ++p[1] < WAIT) continue;
			PENDING.remove(id);
			if (hearts(player) < p[0]) {
				server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
						"lifesteal hearts set " + player.getScoreboardName() + " " + p[0]);
			}
		}
	}

	public static void clear() {
		LAST.clear();
		PENDING.clear();
	}

	// Lifesteal stores hearts as base max health: 2 points per heart.
	private static int hearts(ServerPlayer player) {
		return (int) (player.getAttribute(Attributes.MAX_HEALTH).getBaseValue() / 2);
	}
}
