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
package org.yaoqiang.model.bpmn.elements.process.data;

import java.util.List;

import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.events.ThrowEvent;

/**
 * DataInputAssociation
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataInputAssociation extends DataAssociation {

	private static final long serialVersionUID = -6244302013361497904L;

	public DataInputAssociation(DataInputAssociations parent) {
		super(parent, "dataInputAssociation");
	}

	public DataInputAssociations getParent() {
		return (DataInputAssociations) parent;
	}

	public final List<XMLElement> getAvailableDataInputs() {
		XMLComplexElement parent = (XMLComplexElement) getParent().getParent();
		if (parent instanceof ThrowEvent) {
			return ((ThrowEvent) parent).getDataInputList();
		} else {
			return ((InputOutputSpecification) parent.get("ioSpecification")).getDataInputList();
		}
	}

	public final ItemAwareElement getSourceDataElement() {
		return getSourceDataElement(getSourceRef());
	}

	public final ItemAwareElement getSourceDataElement(String sourceId) {
		FlowElement dataElement = BPMNModelUtils.getFlowElement(BPMNModelUtils.getDefinitions(parent), sourceId);
		if (dataElement instanceof DataObjectReference) {
			sourceId = ((DataObjectReference) dataElement).getDataObjectRef();
		} else if (dataElement instanceof DataStoreReference) {
			sourceId = ((DataStoreReference) dataElement).getDataStoreRef();
		}
		for (XMLElement el : getAccessibleDataElements()) {
			if (sourceId.equals(((BaseElement) el).getId())) {
				return (ItemAwareElement) el;
			}
		}
		return null;
	}

}
