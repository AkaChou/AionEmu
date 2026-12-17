package com.aionemu.gameserver.ai.worlds.cygnea;

import com.aionemu.gameserver.ai2.AI2Actions;
import com.aionemu.gameserver.ai2.AIName;
import com.aionemu.gameserver.ai2.NpcAI2;
import com.aionemu.gameserver.model.templates.spawns.SpawnTemplate;
import com.aionemu.gameserver.skillengine.SkillEngine;
import com.aionemu.gameserver.spawnengine.SpawnEngine;
import java.util.Map;

import com.aionemu.gameserver.utils.ThreadPoolManager;

/**
 * Cygnea 区域 NPC AI：Guard Post Generator（@AIName "vritra_power_device"），继承 NpcAI2。
 * Cygnea zone NPC AI: Guard Post Generator (@AIName "vritra_power_device"), extends NpcAI2.
 * @author Encom
 */
@AIName("vritra_power_device")
public class GuardPostGeneratorAI2 extends NpcAI2
{
	private static final int CYGNEA_WORLD_ID = 210070000;
	private static final int INSTANCE_ID = 1;
	private static final int BROKEN_GENERATOR_NPC_ID = 230417;
	private static final int RESTORE_DELAY_MILLIS = 300_000;
	private static final int[] SPAWN_SKILL_IDS = { 22776, 22781, 22783 };
	private static final Map<Integer, GeneratorSite> GENERATOR_SITES = Map.of(
		230413, new GeneratorSite(230413, 1513.6941f, 2400.3616f, 190.09221f, 951, 953),
		230416, new GeneratorSite(230416, 1755.8412f, 1714.2434f, 199.66138f, 1192, 1191));

	@Override
    protected void handleSpawned() {
        super.handleSpawned();
		ThreadPoolManager.getInstance().schedule(() -> {
			for (int skillId : SPAWN_SKILL_IDS) {
				SkillEngine.getInstance().getSkill(getOwner(), skillId, 1, getOwner()).useNoAnimationSkill();
			}
		}, 1000);
    }

	@Override
	protected void handleDied() {
		GeneratorSite site = GENERATOR_SITES.get(getNpcId());
		if (site == null) {
			return;
		}
		spawnSiteObject(site, BROKEN_GENERATOR_NPC_ID, site.brokenEntityId());
		AI2Actions.deleteOwner(this);
		ThreadPoolManager.getInstance().schedule(() -> {
			despawnNpc(BROKEN_GENERATOR_NPC_ID);
			spawnSiteObject(site, site.npcId(), site.restoredEntityId());
		}, RESTORE_DELAY_MILLIS); //5 分钟。 / 5 Minutes.
	}

	private void spawnSiteObject(GeneratorSite site, int npcId, int entityId) {
		SpawnTemplate template = SpawnEngine.addNewSingleTimeSpawn(CYGNEA_WORLD_ID, npcId, site.x(), site.y(), site.z(),
			(byte) 0);
		template.setEntityId(entityId);
		SpawnEngine.spawnObject(template, INSTANCE_ID);
	}

	@Override
	public boolean isMoveSupported() {
		return false;
	}

	private record GeneratorSite(int npcId, float x, float y, float z, int brokenEntityId, int restoredEntityId) {
	}
}
