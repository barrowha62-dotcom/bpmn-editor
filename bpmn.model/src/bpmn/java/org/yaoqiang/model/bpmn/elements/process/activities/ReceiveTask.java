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
package org.yaoqiang.model.bpmn.elements.process.activities;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.core.service.Operation;
import org.yaoqiang.model.bpmn.elements.gateways.EventBasedGateway;

/**
 * ReceiveTask
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ReceiveTask extends Task {

	private static final long serialVersionUID = 3633548660657037563L;

	public ReceiveTask(String name) {
		this((FlowElements) null);
		setName(name);
	}

	public ReceiveTask(FlowElements parent) {
		super(parent, "receiveTask");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "implementation", "##WebService"));
		add(new XMLAttribute(this, "instantiate", Boolean.FALSE.toString()));
		add(new XMLAttribute(this, "messageRef"));
		add(new XMLAttribute(this, "operationRef"));
	}

	public final boolean isInstantiate() {
		return Boolean.parseBoolean(get("instantiate").toValue());
	}

	public final void setInstantiate(boolean instantiate) {
		set("instantiate", String.valueOf(instantiate));
	}

	public final String getMessageRef() {
		return get("messageRef").toValue();
	}

	public final String getOperationRef() {
		return get("operationRef").toValue();
	}

	public final Operation getOperation() {
		if (parent != null) {
			return BPMNModelUtils.getDefinitions(parent).getOperation(getOperationRef());
		}
		return null;
	}

	public EventBasedGateway isUsedInExclusiveEventGateway() {
		for (SequenceFlow sf : getIncomingSequenceFlows()) {
			if (sf.getSourceFlowNode() instanceof EventBasedGateway) {
				EventBasedGateway gw = (EventBasedGateway) sf.getSourceFlowNode();
				if (EventBasedGateway.Type.EXCLUSIVE.equals(gw.getEventGatewayType())) {
					return gw;
				}
			}
		}
		return null;
	}

}
