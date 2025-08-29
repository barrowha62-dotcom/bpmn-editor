/**
 * Yaoqiang BPMN Editor
 * Copyright (C) 2009-2017 Shi Yaoqiang(shi_yaoqiang@yahoo.com), All rights reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.yaoqiang.model.dmn;

import org.w3c.dom.Document;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.dmn.elements.BusinessKnowledgeModel;
import org.yaoqiang.model.dmn.elements.DMNElement;
import org.yaoqiang.model.dmn.elements.Decision;
import org.yaoqiang.model.dmn.elements.DecisionTable;
import org.yaoqiang.model.dmn.elements.Definitions;
import org.yaoqiang.model.util.XMLModelUtils;

/**
 * DMNModelUtils
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DMNModelUtils {

	public static Definitions parseDMN(String location) {
		Definitions dmnModel = new Definitions();
		Document document = XMLModelUtils.parseXml(location);
		if (document != null) {
			new DMNModelCodec().decode(document.getDocumentElement(), dmnModel);
		}
		return dmnModel;
	}

	public static Definitions getDefinitions(XMLElement el) {
		if (el == null)
			return null;
		while (!(el instanceof Definitions)) {
			el = el.getParent();
			if (el == null)
				break;
		}
		return (Definitions) el;
	}

	public static Decision getParentDecision(XMLElement el) {
		if (el == null)
			return null;
		while (!(el instanceof Decision)) {
			el = el.getParent();
			if (el == null)
				break;
		}
		return (Decision) el;
	}

	public static BusinessKnowledgeModel getParentBusinessKnowledgeModel(XMLElement el) {
		if (el == null)
			return null;
		while (!(el instanceof BusinessKnowledgeModel)) {
			el = el.getParent();
			if (el == null)
				break;
		}
		return (BusinessKnowledgeModel) el;
	}

	public static DecisionTable getParentDecisionTable(XMLElement el) {
		if (el == null)
			return null;
		while (!(el instanceof DecisionTable)) {
			el = el.getParent();
			if (el == null)
				break;
		}
		return (DecisionTable) el;
	}

	public static String getYaoqiangStyle(DMNElement dmnElement) {
		String style = "";
		XMLExtensionElement styleElement = dmnElement.getExtensionElements().getChildElement("yaoqiang:style");
		if (styleElement != null) {
			for (XMLElement el : styleElement.toElements()) {
				style += ";" + ((XMLAttribute) el).toName() + "=" + ((XMLAttribute) el).toValue();
			}
		}
		return style;
	}
}
