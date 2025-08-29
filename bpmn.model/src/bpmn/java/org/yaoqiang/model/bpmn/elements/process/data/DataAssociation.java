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

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.FormalExpression;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;

/**
 * DataAssociation
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataAssociation extends BaseElement {

	private static final long serialVersionUID = 3607266151803729480L;

	public DataAssociation(XMLElement parent) {
		super(parent);
	}

	public DataAssociation(XMLElement parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLTextElements(this, "sourceRef"));
		add(new XMLTextElement(this, "targetRef"));
		add(new FormalExpression(this, "transformation"));
		add(new Assignments(this));
	}

	public final XMLTextElements getSourceRefs() {
		return (XMLTextElements) get("sourceRef");
	}

	public final String getSourceRef() {
		for (XMLElement sourceRef : getSourceRefs().getXMLElements()) {
			return sourceRef.toValue();
		}
		return "";
	}

	public final String getTargetRef() {
		return get("targetRef").toValue();
	}

	public final FormalExpression getTransformationExpression() {
		return (FormalExpression) get("transformation");
	}

	public final Assignments getAssignments() {
		return (Assignments) get("assignments");
	}

	public final List<XMLElement> getAssignmentList() {
		return getAssignments().getXMLElements();
	}

	public final List<XMLElement> getAccessibleDataElements() {
		List<XMLElement> dataElements = new ArrayList<XMLElement>();
		XMLElement parent = getParent().getParent();
		if (parent instanceof Activity) {
			dataElements.addAll(((Activity) parent).getAccessibleProperties());
		} else if (parent instanceof Event) {
			dataElements.addAll(((Event) parent).getAccessibleProperties());
		}
		dataElements.addAll(((FlowElements) parent.getParent()).getAccessibleDataObjects());
		dataElements.addAll(BPMNModelUtils.getDefinitions(parent).getDataStores());
		dataElements.addAll(BPMNModelUtils.getParentProcess(parent).getDataInOuts());
		return dataElements;
	}

	public final void addSourceRef(String sourceId) {
		XMLElement sourceRef = getSourceRefs().generateNewElement();
		sourceRef.setValue(sourceId);
		getSourceRefs().add(sourceRef);
	}

	public final void removeSourceRef(String value) {
		getSourceRefs().remove(value);
	}

	public final void setTargetRef(String targetId) {
		set("targetRef", targetId);
	}

	public boolean isGraphicalElement() {
		return getId().startsWith("_");
	}

}
