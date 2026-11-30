package com.aionemu.loginserver.persistence.dao.impl;

import org.slf4j.Logger;
import org.springframework.dao.DataAccessException;

import com.aionemu.boot.i18n.I18n;

/**
 * 登录服 DAO 通用异常日志工具。
 * Shared exception-logging helpers for login-server DAOs.
 */
final class DaoErrors {

	private DaoErrors() {
	}

	/**
	 * 记录数据访问异常，保持原有日志键与异常栈语义。
	 * Logs a data-access failure while preserving the legacy message key and stack trace.
	 *
	 * @param log 调用方日志器 / caller logger
	 * @param e   数据访问异常 / data-access exception
	 */
	static void logDataAccessFailure(Logger log, DataAccessException e) {
		log.error(I18n.get("log.13feade4c9b9"), e);
	}
}
