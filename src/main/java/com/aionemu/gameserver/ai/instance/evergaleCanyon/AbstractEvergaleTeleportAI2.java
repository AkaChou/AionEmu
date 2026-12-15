package com.aionemu.gameserver.ai.instance.evergaleCanyon;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.model.Race;
import com.aionemu.gameserver.model.gameobjects.Creature;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.network.aion.serverpackets.SM_SYSTEM_MESSAGE;
import com.aionemu.gameserver.services.teleport.TeleportService2;
import com.aionemu.gameserver.utils.MathUtil;
import com.aionemu.gameserver.utils.PacketSendUtility;

/**
 * 常青峡谷传送节点共用的接近检测、阵营切换、公告和传送流程。
 * Shared proximity detection, faction switching, notices and teleport flow for Evergale Canyon teleport nodes.
 */
public abstract class AbstractEvergaleTeleportAI2 extends ActionItemNpcAI2 {

	private static final float ACTIVATION_RANGE = 10;
	private static final byte SPAWN_HEADING = 0;
	private static final TeleportDestination ELYOS_DESTINATION =
		new TeleportDestination(302350000, 428.87717f, 752.3248f, 336.36725f, (byte) 114);
	private static final TeleportDestination ASMODIAN_DESTINATION =
		new TeleportDestination(302350000, 1067.8562f, 752.53455f, 336.36725f, (byte) 60);

	/**
	 * 返回该节点当前激活的阵营状态。
	 * Returns the faction state currently active for this node.
	 */
	protected abstract NodeState nodeState();

	/**
	 * 返回该节点的 NPC、标记物、坐标和公告配置。
	 * Returns the NPC, marker, coordinate and notice configuration for this node.
	 */
	protected abstract TeleportSite teleportSite();

	@Override
	protected void handleCreatureSee(Creature creature) {
		handleNearbyCreature(creature);
	}

	@Override
	protected void handleCreatureMoved(Creature creature) {
		handleNearbyCreature(creature);
	}

	private void handleNearbyCreature(Creature creature) {
		if (!(creature instanceof Player player) || creature.getLifeStats().isAlreadyDead()) {
			return;
		}
		if (!MathUtil.isIn3dRange(getOwner(), creature, ACTIVATION_RANGE)) {
			return;
		}
		handleNearbyPlayer(player.getCommonData().getRace());
	}

	private void handleNearbyPlayer(Race race) {
		NodeState state = nodeState();
		TeleportSite site = teleportSite();
		if (state == NodeState.NEUTRAL) {
			if (race == Race.ELYOS) {
				switchNode(NodeState.ELYOS);
				announce(site.elyosActivationMessage());
			} else if (race == Race.ASMODIANS) {
				switchNode(NodeState.ASMODIANS);
				announce(site.asmodianActivationMessage());
			}
		} else if (state == NodeState.ELYOS && race == Race.ASMODIANS) {
			switchNode(NodeState.ASMODIANS);
		} else if (state == NodeState.ASMODIANS && race == Race.ELYOS) {
			switchNode(NodeState.ELYOS);
		}
	}

	private void switchNode(NodeState targetState) {
		TeleportSite site = teleportSite();
		TeleportNode target = nodeFor(site, targetState);
		NodeState replacedState = targetState == NodeState.ELYOS ? NodeState.ASMODIANS : NodeState.ELYOS;
		TeleportNode current = nodeFor(site, replacedState);
		despawnNpc(current.npcId());
		despawnNpc(current.markerNpcId());
		AI2Actions.deleteOwner(this);
		spawn(target.npcId(), site.x(), site.y(), site.z(), SPAWN_HEADING, site.npcEntityId());
		spawn(target.markerNpcId(), site.x(), site.y(), site.z(), SPAWN_HEADING, target.markerEntityId());
	}

	static TeleportNode nodeFor(TeleportSite site, NodeState state) {
		return state == NodeState.ELYOS ? site.elyos() : site.asmodian();
	}

	@Override
	protected void handleSpawned() {
		super.handleSpawned();
		if (nodeState() == NodeState.NEUTRAL) {
			announce(teleportSite().spawnMessage());
		}
	}

	@Override
	protected void handleDialogStart(Player player) {
		if (nodeState() != NodeState.NEUTRAL) {
			handleUseItemStart(player);
		}
	}

	@Override
	protected void handleUseItemFinish(Player player) {
		if (nodeState() == NodeState.NEUTRAL) {
			return;
		}
		TeleportNode activeNode = nodeFor(teleportSite(), nodeState());
		if (getNpcId() != activeNode.npcId()) {
			return;
		}
		TeleportDestination destination =
			nodeState() == NodeState.ELYOS ? ELYOS_DESTINATION : ASMODIAN_DESTINATION;
		TeleportService2.teleportTo(player, destination.worldId(), destination.x(), destination.y(), destination.z(),
			destination.heading());
	}

	/**
	 * 只有已激活的阵营节点保留交互道具式对话框，中立节点保持原有普通 NPC 行为。
	 * Only activated faction nodes use action-item dialogs; neutral nodes retain ordinary NPC behavior.
	 */
	@Override
	public boolean usesActionItemDialog() {
		return nodeState() != NodeState.NEUTRAL;
	}

	private void announce(SM_SYSTEM_MESSAGE message) {
		getPosition().getWorldMapInstance().doOnAllPlayers(player -> {
			if (player.isOnline()) {
				PacketSendUtility.sendPacket(player, message);
			}
		});
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	/**
	 * 传送节点当前所属的激活状态。
	 * Activation state currently represented by a teleport node.
	 */
	protected enum NodeState {
		NEUTRAL,
		ELYOS,
		ASMODIANS,
	}

	/**
	 * 某一方激活时使用的节点与标记物 NPC。
	 * Node and marker NPCs used when one faction activates the teleport.
	 */
	protected record TeleportNode(int npcId, int markerNpcId, int markerEntityId) {
	}

	/**
	 * 一个常青峡谷传送节点的完整固定配置。
	 * Complete fixed configuration for one Evergale Canyon teleport node.
	 */
	protected record TeleportSite(TeleportNode elyos, TeleportNode asmodian, float x, float y, float z,
		int npcEntityId, SM_SYSTEM_MESSAGE spawnMessage, SM_SYSTEM_MESSAGE elyosActivationMessage,
		SM_SYSTEM_MESSAGE asmodianActivationMessage) {
	}

	/**
	 * 激活节点后的固定传送目的地。
	 * Fixed teleport destination after a node is activated.
	 */
	protected record TeleportDestination(int worldId, float x, float y, float z, byte heading) {
	}
}
