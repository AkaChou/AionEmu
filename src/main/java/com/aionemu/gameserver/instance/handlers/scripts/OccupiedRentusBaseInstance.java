package com.aionemu.gameserver.instance.handlers.scripts;

import java.util.List;
import java.util.Set;

import com.aionemu.gameserver.instance.handlers.InstanceID;
import com.aionemu.gameserver.model.drop.DropItem;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.services.drop.DropRegistrationService;

/**
 * 被占领的伦图斯基地副本事件处理器。
 * Instance event handler for Occupied Rentus Base.
 * @author Encom
 */
@InstanceID(300620000)
public class OccupiedRentusBaseInstance extends AbstractRentusBaseInstance {
	private static final int VASHARTI_NPC_ID = 236300;
	private static final int SUPPLIES_BOX_NPC_ID = 833048;
	private static final List<DropChoice> VASHARTI_BUNDLES = List.of(
		dropChoice(188053702, 1),
		dropChoice(188053703, 1),
		dropChoice(188053704, 1),
		dropChoice(188053705, 1));

	@Override
	protected int vashartiNpcId() {
		return VASHARTI_NPC_ID;
	}

	@Override
	protected LieutenantPair lieutenants() {
		return new LieutenantPair(236299, 236301);
	}

	@Override
	protected int upadiNpcId() {
		return 236302;
	}

	@Override
	protected int suppliesBoxNpcId() {
		return SUPPLIES_BOX_NPC_ID;
	}

	@Override
	protected int exhaustedCombatantNpcId() {
		return 236267;
	}

	@Override
	protected int combatantReplacementNpcId() {
		return 236268;
	}

	@Override
	protected void playVashartiExitScene(Player player) {
		sendMovieOnce(player, 481);
		reianSecureBridge();
	}

	@Override
	protected void registerVashartiDrops(Set<DropItem> dropItems, int npcId, int index) {
		for (Player player : instance.getPlayersInside()) {
			if (player.isOnline()) {
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188053789, 1));
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 170170033, 1));
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 170030052, 1));
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 188053083, 1));
				dropItems.add(DropRegistrationService.getInstance().regDropItem(1, 0, npcId, 185000229, 1));
				addRandomDrop(dropItems, player.getObjectId(), npcId, VASHARTI_BUNDLES);
			}
		}
	}
}
