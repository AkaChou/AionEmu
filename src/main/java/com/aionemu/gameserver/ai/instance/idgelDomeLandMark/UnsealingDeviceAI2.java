package com.aionemu.gameserver.ai.instance.idgelDomeLandMark;

import java.util.List;
import java.util.Map;

import com.aionemu.gameserver.ai.ActionItemNpcAI2;
import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.model.gameobjects.player.Player;
import com.aionemu.gameserver.model.instance.instancereward.InstanceReward;

/**
 * 伊德格尔地标两阵营解封装置共用的首次使用判定、装置生成和清理流程。
 * Shared first-use decision, device spawning and cleanup flow for the Idgel Dome Land Mark unsealing devices of
 * both factions.
 */
@AIName("Unsealing_Device_Elyos, Unsealing_Device_Asmodians")
public class UnsealingDeviceAI2 extends ActionItemNpcAI2 {

	private static final Map<Integer, List<DeviceSpawn>> DEVICE_SPAWNS = Map.of(
		806343, List.of(
			new DeviceSpawn(806327, 264.12469f, 273.46167f, 85.796768f, 77),
			new DeviceSpawn(806279, 264.74783f, 259.22983f, 88.351212f, 200)),
		806344, List.of(
			new DeviceSpawn(806279, 264.74783f, 259.22983f, 89.924179f, 201),
			new DeviceSpawn(806328, 265.26395f, 245.08080f, 85.796768f, 101)),
		806345, List.of(
			new DeviceSpawn(806279, 264.74783f, 259.22983f, 91.488808f, 202),
			new DeviceSpawn(806329, 250.50882f, 258.67883f, 85.796768f, 78)),
		806346, List.of(
			new DeviceSpawn(806330, 278.85132f, 259.72498f, 85.796768f, 103)),
		806375, List.of(
			new DeviceSpawn(806359, 264.12469f, 273.46167f, 85.796768f, 154),
			new DeviceSpawn(806280, 264.74783f, 259.22983f, 88.351212f, 194)),
		806376, List.of(
			new DeviceSpawn(806280, 264.74783f, 259.22983f, 89.924179f, 195),
			new DeviceSpawn(806360, 265.26395f, 245.08080f, 85.796768f, 106)),
		806377, List.of(
			new DeviceSpawn(806280, 264.74783f, 259.22983f, 91.488808f, 196),
			new DeviceSpawn(806361, 250.50882f, 258.67883f, 85.796768f, 153)),
		806378, List.of(
			new DeviceSpawn(806362, 278.85132f, 259.72498f, 85.796768f, 104)));

	private boolean rewarded;

	@Override
	protected void handleDialogStart(Player player) {
		handleUseItemStart(player);
		InstanceReward<?> instance = getPosition().getWorldMapInstance().getInstanceHandler().getInstanceReward();
		if (instance != null && !instance.isStartProgress()) {
			return;
		}
		super.handleDialogStart(player);
	}

	@Override
	protected void handleUseItemFinish(Player player) {
		// 仅首次使用生效：删除解封装置并生成对应阶段的周期装置。
		// Applies only on first use: deletes the device and spawns the corresponding cycle devices.
		if (!rewarded) {
			rewarded = true;
			AI2Actions.deleteOwner(this);
			AI2Actions.handleUseItemFinish(this, player);
			for (DeviceSpawn deviceSpawn : DEVICE_SPAWNS.getOrDefault(getNpcId(), List.of())) {
				spawn(deviceSpawn.npcId(), deviceSpawn.x(), deviceSpawn.y(), deviceSpawn.z(), (byte) 0,
					deviceSpawn.entityId());
			}
		}
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	/**
	 * 单个解封装置生成物的模板、坐标和实体 ID。
	 * Template, coordinates and entity ID of one spawned device object.
	 */
	private record DeviceSpawn(int npcId, float x, float y, float z, int entityId) {
	}
}
