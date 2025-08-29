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

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Association;
import org.yaoqiang.model.bpmn.elements.collaboration.MessageFlow;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.MessageEventDefinition;
import org.yaoqiang.model.bpmn.elements.process.activities.ReceiveTask;
import org.yaoqiang.model.bpmn.elements.process.activities.SendTask;

/**
 * FlowNode
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class FlowNode extends FlowElement {

	private static final long serialVersionUID = -9007696150677054978L;

	public FlowNode(FlowElements parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLTextElements(this, "incoming"));
		add(new XMLTextElements(this, "outgoing"));
	}

	public final List<SequenceFlow> getIncomingSequenceFlows() {
		List<SequenceFlow> sfList = new ArrayList<SequenceFlow>();
		for (XMLElement incoming : getIncomings().getXMLElements()) {
			SequenceFlow sf = (SequenceFlow) getParent().getFlowElement(incoming.toValue());
			if (sf != null) {
				sfList.add(sf);
			}
		}
		return sfList;
	}

	public final List<SequenceFlow> getOutgoingSequenceFlows() {
		List<SequenceFlow> sfList = new ArrayList<SequenceFlow>();
		for (XMLElement outgoing : getOutgoings().getXMLElements()) {
			SequenceFlow sf = (SequenceFlow) getParent().getFlowElement(outgoing.toValue());
			if (sf != null) {
				sfList.add(sf);
			}
		}
		return sfList;
	}

	public final List<MessageFlow> getIncomingMessageFlows() {
		List<MessageFlow> mfList = new ArrayList<MessageFlow>();
		if (parent != null) {
			for (XMLElement mf : BPMNModelUtils.getDefinitions(parent).getMessageFlows()) {
				MessageFlow messageFlow = (MessageFlow) mf;
				if (messageFlow.getTargetRef().equals(getId())) {
					mfList.add(messageFlow);
				}
			}
		}
		return mfList;
	}

	public final List<MessageFlow> getOutgoingMessageFlows() {
		List<MessageFlow> mfList = new ArrayList<MessageFlow>();
		if (parent != null) {
			for (XMLElement mf : BPMNModelUtils.getDefinitions(parent).getMessageFlows()) {
				MessageFlow messageFlow = (MessageFlow) mf;
				if (messageFlow.getSourceRef().equals(getId())) {
					mfList.add(messageFlow);
				}
			}
		}
		return mfList;
	}

	public final Association getIncomingAssociation() {
		if (parent != null) {
			for (XMLElement a : BPMNModelUtils.getParentFlowElementsContainer(parent).getArtifacts().getXMLElements()) {
				if (a instanceof Association) {
					Association association = (Association) a;
					if (association.getTargetRef().equals(getId())) {
						return association;
					}
				}
			}
		}
		return null;
	}

	public final Association getOutgoingAssociation() {
		if (parent != null) {
			for (XMLElement a : BPMNModelUtils.getParentFlowElementsContainer(parent).getArtifacts().getXMLElements()) {
				Association association = (Association) a;
				if (association.getSourceRef().equals(getId())) {
					return association;
				}
			}
		}
		return null;
	}

	public final XMLTextElements getIncomings() {
		return (XMLTextElements) get("incoming");
	}

	public final XMLTextElements getOutgoings() {
		return (XMLTextElements) get("outgoing");
	}

	public final Message getMessage() {
		String messageRef = null;
		if (this instanceof ReceiveTask) {
			messageRef = ((ReceiveTask) this).getMessageRef();
		} else if (this instanceof SendTask) {
			messageRef = ((SendTask) this).getMessageRef();
		} else if (this instanceof Event) {
			MessageEventDefinition ed = ((Event) this).getEventDefinition(MessageEventDefinition.class);
			if (ed != null) {
				messageRef = ed.getMessageRef();
			}
		}
		if (parent != null) {
			return BPMNModelUtils.getDefinitions(parent).getMessage(messageRef);
		}
		return null;
	}

	public final XMLTextElements setIncomings(XMLTextElements incomings) {
		getIncomings().clear();
		if (incomings != null) {
			getIncomings().addAll(incomings.getXMLElements());
		}
		return incomings;
	}

	public final XMLTextElements setOutgoings(XMLTextElements outgoings) {
		getOutgoings().clear();
		if (outgoings != null) {
			getOutgoings().addAll(outgoings.getXMLElements());
		}
		return outgoings;
	}

	public final void addIncoming(String incomingValue) {
		XMLElement incoming = getIncomings().generateNewElement();
		incoming.setValue(incomingValue);
		getIncomings().add(incoming);
	}

	public final void addOutgoing(String outgoingValue) {
		XMLElement outgoing = getOutgoings().generateNewElement();
		outgoing.setValue(outgoingValue);
		getOutgoings().add(outgoing);
	}

	public void removeOutgoing(String value) {
		getOutgoings().remove(value);
	}

	public void removeIncoming(String value) {
		getIncomings().remove(value);
	}

	public void removeIncomingOutgoings() {
		getIncomings().clear();
		getOutgoings().clear();
	}

}
