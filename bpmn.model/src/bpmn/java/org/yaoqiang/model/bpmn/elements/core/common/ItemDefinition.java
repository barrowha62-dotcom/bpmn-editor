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
package org.yaoqiang.model.bpmn.elements.core.common;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;
import org.yaoqiang.model.elements.Import;
import org.yaoqiang.model.wsdl.elements.Definitions;
import org.yaoqiang.model.xsd.elements.ComplexType;
import org.yaoqiang.model.xsd.elements.Element;
import org.yaoqiang.model.xsd.elements.Schema;
import org.yaoqiang.model.xsd.elements.SimpleType;

/**
 * ItemDefinition
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ItemDefinition extends BaseElement implements RootElement {

	private static final long serialVersionUID = -977950098425335861L;

	public class ItemKind {
		public static final String INFORMATION = "Information";
		public static final String PHYSICAL = "Physical";
	}

	public ItemDefinition(RootElements parent) {
		super(parent, "itemDefinition");
	}

	public ItemDefinition(FormalExpression parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "structureRef"));
		add(new XMLAttribute(this, "isCollection", Boolean.FALSE.toString()));
		add(new XMLAttribute(this, "itemKind", ItemKind.INFORMATION));
		add(new Import(this));
	}

	public final String getStructureRef() {
		return get("structureRef").toValue();
	}

	public final boolean isCollection() {
		return Boolean.parseBoolean(get("isCollection").toValue());
	}

	public final void setIsCollection(boolean isCollection) {
		set("isCollection", String.valueOf(isCollection));
	}

	public final void setStructureRef(String structureRef) {
		set("structureRef", structureRef);
	}

	public final XMLComplexElement getRefStructure() {
		if (parent != null) {
			String ref = getStructureRef();
			int index = ref.indexOf(":");
			if (index != -1) {
				String prefix = ref.substring(0, index);
				String type = ref.substring(index + 1);
				org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions definitions = BPMNModelUtils.getDefinitions(parent);
				for (XMLElement el : definitions.getImportedElement(prefix)) {
					if (el instanceof Definitions) {
						Element structure = ((Definitions) el).getSchemaElement(type);
						if (structure != null) {
							return structure;
						}
						org.yaoqiang.model.wsdl.elements.Message message = ((Definitions) el).getMessage(type);
						if (message != null) {
							return message.getStructure();
						}
					} else if (el instanceof Schema) {
						ComplexType structure = ((Schema) el).getComplexType(type);
						if (structure != null) {
							structure.setNamespace(((Schema) el).getTargetNamespace());
							return structure;
						}
					}
				}
			}
		}
		return null;
	}

	public final SimpleType getSimpleType() {
		if (parent != null) {
			String ref = getStructureRef();
			int index = ref.indexOf(":");
			if (index != -1) {
				String prefix = ref.substring(0, index);
				String type = ref.substring(index + 1);
				org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions definitions = BPMNModelUtils.getDefinitions(parent);
				for (XMLElement el : definitions.getImportedElement(prefix)) {
					if (el instanceof Schema) {
						SimpleType structure = ((Schema) el).getSimpleType(type);
						if (structure != null) {
							return structure;
						}
					}
				}
			}
		}
		return null;
	}

}
