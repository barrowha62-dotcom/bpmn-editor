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
import org.yaoqiang.model.bpmn.elements.events.CatchEvent;

/**
 * DataOutputAssociation
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataOutputAssociation extends DataAssociation {

	private static final long serialVersionUID = -5883363552041796212L;

	public DataOutputAssociation(DataOutputAssociations parent) {
		super(parent, "dataOutputAssociation");
	}

	public DataOutputAssociations getParent() {
		return (DataOutputAssociations) parent;
	}

	public final List<XMLElement> getAvailableDataOutputs() {
		XMLComplexElement parent = (XMLComplexElement) getParent().getParent();
		if (parent instanceof CatchEvent) {
			return ((CatchEvent) parent).getDataOutputList();
		} else {
			return ((InputOutputSpecification) parent.get("ioSpecification")).getDataOutputList();
		}
	}

	public final ItemAwareElement getTargetDataElement() {
		return getTargetDataElement(getTargetRef());
	}

	public final ItemAwareElement getTargetDataElement(String targetId) {
		FlowElement dataElement = BPMNModelUtils.getFlowElement(BPMNModelUtils.getDefinitions(parent), targetId);
		if (dataElement instanceof DataObjectReference) {
			targetId = ((DataObjectReference) dataElement).getDataObjectRef();
		} else if (dataElement instanceof DataStoreReference) {
			targetId = ((DataStoreReference) dataElement).getDataStoreRef();
		}
		for (XMLElement el : getAccessibleDataElements()) {
			if (targetId.equals(((BaseElement) el).getId())) {
				return (ItemAwareElement) el;
			}
		}
		return null;
	}

}
