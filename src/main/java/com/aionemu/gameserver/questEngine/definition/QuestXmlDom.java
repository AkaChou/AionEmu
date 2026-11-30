package com.aionemu.gameserver.questEngine.definition;

import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.validation.Schema;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务 XML 前端共享的 DOM 读取与安全解析工具。
 * Shared DOM access and secure parsing utilities for quest XML front ends.
 */
final class QuestXmlDom {
	private QuestXmlDom() {
	}

	/**
	 * 按文档顺序返回匹配的子元素；name 为 null 时返回全部元素。
	 * Returns matching child elements in document order; a null name returns every element.
	 */
	static List<Element> children(Element parent, String name) {
		List<Element> result = new ArrayList<>();
		if (parent == null) {
			return result;
		}
		NodeList childNodes = parent.getChildNodes();
		for (int index = 0; index < childNodes.getLength(); index++) {
			Node node = childNodes.item(index);
			if (node instanceof Element element && (name == null || name.equals(element.getTagName()))) {
				result.add(element);
			}
		}
		return result;
	}

	/**
	 * 返回第一个匹配的子元素，不存在时返回 null。
	 * Returns the first matching child element, or null when absent.
	 */
	static Element child(Element parent, String name) {
		for (Element element : children(parent, null)) {
			if (name.equals(element.getTagName())) {
				return element;
			}
		}
		return null;
	}

	/**
	 * 读取必填属性；缺失或空白时以指定错误码失败。
	 * Reads a required attribute and fails with the supplied code when absent or blank.
	 */
	static String requiredAttribute(Element element, String name, String missingCode) {
		if (!element.hasAttribute(name) || element.getAttribute(name).isBlank()) {
			throw new QuestCompilationException(missingCode, element.getTagName() + "." + name);
		}
		return element.getAttribute(name);
	}

	/**
	 * 读取必填整数属性；保留缺失与非法整数各自的错误码。
	 * Reads a required integer attribute, preserving distinct missing and invalid codes.
	 */
	static int requiredInt(Element element, String name, String missingCode, String invalidCode) {
		try {
			return Integer.parseInt(requiredAttribute(element, name, missingCode));
		} catch (NumberFormatException e) {
			throw new QuestCompilationException(invalidCode, element.getTagName() + "." + name);
		}
	}

	/**
	 * 以统一消息格式抛出任务编译异常。
	 * Throws a quest compilation exception with the shared message format.
	 */
	static <T> T fail(String code, String message) {
		throw new QuestCompilationException(code, message);
	}

	/**
	 * 构建禁用外部实体并绑定 Schema 的文档构建器。
	 * Builds a document builder with external entities disabled and the schema attached.
	 */
	static DocumentBuilder documentBuilder(Schema schema) throws ParserConfigurationException {
		DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
		factory.setNamespaceAware(false);
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
		factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
		factory.setSchema(schema);
		DocumentBuilder builder = factory.newDocumentBuilder();
		builder.setErrorHandler(new ThrowingErrorHandler());
		return builder;
	}

	/**
	 * 将 SAX 警告与错误直接抛回解析调用方。
	 * Rethrows SAX warnings and errors to the parsing caller.
	 */
	private static final class ThrowingErrorHandler extends DefaultHandler {
		@Override
		public void warning(SAXParseException exception) throws SAXException {
			throw exception;
		}

		@Override
		public void error(SAXParseException exception) throws SAXException {
			throw exception;
		}

		@Override
		public void fatalError(SAXParseException exception) throws SAXException {
			throw exception;
		}
	}
}
