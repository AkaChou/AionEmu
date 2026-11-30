package com.aionemu.gameserver.persistence.dao.impl;

/**
 * 游戏服 DAO 通用列值归一化工具。
 * Shared column-value normalization helpers for game-server DAOs.
 */
final class DaoValues {

	private DaoValues() {
	}

	/**
	 * 可空整数列的空值归一化，保持原 rs.getInt 读取语义（NULL 视为 0）。
	 * Normalizes nullable integer columns on read, keeping the legacy rs.getInt semantics (NULL becomes 0).
	 *
	 * @param value 可空值 / nullable value
	 * @return 归一化后的整数 / normalized int
	 */
	static int intValue(Integer value) {
		return value == null ? 0 : value;
	}
}
