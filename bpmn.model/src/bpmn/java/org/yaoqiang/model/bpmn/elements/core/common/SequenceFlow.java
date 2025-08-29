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

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;

/**
 * SequenceFlow
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class SequenceFlow extends FlowElement {

	private static final long serialVersionUID = -5376896158928448255L;

	public SequenceFlow(FlowElements parent) {
		super(parent, "sequenceFlow");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "sourceRef"));
		add(new XMLAttribute(this, "targetRef"));
		add(new XMLAttribute(this, "isImmediate"));
		add(new Expression(this, "conditionExpression"));
	}

	public List<XMLElement> getAccessibleDataElements() {
		List<XMLElement> dataElements = new ArrayList<XMLElement>();
		dataElements.addAll(getProcessProperties());
		dataElements.addAll(getProcessDataInputs());
		dataElements.addAll(getProcessDataObjects());
		return dataElements;
	}

	public List<XMLElement> getProcessProperties() {
		List<XMLElement> properties = new ArrayList<XMLElement>();
		if (getParent().getParent() instanceof SubProcess) {
			properties.addAll(((SubProcess) getParent().getParent()).getAccessibleProperties());
		} else if (getParent().getParent() instanceof BPMNProcess) {
			properties.addAll(((BPMNProcess) getParent().getParent()).getPropertyList());
		}
		return properties;
	}

	public List<XMLElement> getProcessDataInputs() {
		List<XMLElement> dataInputs = new ArrayList<XMLElement>();
		if (getParent().getParent() instanceof SubProcess) {
			dataInputs.addAll(((SubProcess) getParent().getParent()).getProcessDataInputs());
		} else if (getParent().getParent() instanceof BPMNProcess) {
			dataInputs.addAll(((BPMNProcess) getParent().getParent()).getDataInputs());
		}
		return dataInputs;
	}

	public List<XMLElement> getProcessDataObjects() {
		List<XMLElement> dataInputs = new ArrayList<XMLElement>();
		if (getParent().getParent() instanceof SubProcess) {
			dataInputs.addAll(((SubProcess) getParent().getParent()).getProcessDataObjects());
		} else if (getParent().getParent() instanceof BPMNProcess) {
			dataInputs.addAll(((BPMNProcess) getParent().getParent()).getDataObjects());
		}
		return dataInputs;
	}

	public final FlowNode getSourceFlowNode() {
		if (parent != null) {
			return (FlowNode) getParent().getFlowElement(get("sourceRef").toValue());
		}
		return null;
	}

	public final FlowNode getTargetFlowNode() {
		if (parent != null) {
			return (FlowNode) getParent().getFlowElement(get("targetRef").toValue());
		}
		return null;
	}

	public final String getSourceRef() {
		return get("sourceRef").toValue();
	}

	public final String getTargetRef() {
		return get("targetRef").toValue();
	}

	public final void setSourceRef(String sourceRef) {
		set("sourceRef", sourceRef);
	}

	public final void setTargetRef(String targetRef) {
		set("targetRef", targetRef);
	}

	public final Expression getConditionExpression() {
		return (Expression) get("conditionExpression");
	}

	public final void setConditionExpression(String expression) {
		getConditionExpression().setValue(expression);
	}

	public final String getConditionString() {
		return getConditionExpression().toValue();
	}

	public String toString() {
		return "[" + getSourceFlowNode() + " --> " + getTargetFlowNode() + "]";
	}
}
