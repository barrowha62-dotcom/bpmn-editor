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
package org.yaoqiang.bpmn.editor.views.navigator;

import java.util.Enumeration;
import java.util.List;

import javax.swing.tree.DefaultTreeModel;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.choreography.Choreography;
import org.yaoqiang.model.bpmn.elements.collaboration.Collaboration;
import org.yaoqiang.model.bpmn.elements.collaboration.MessageFlow;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElement;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElementsContainer;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;

/**
 * DefinitionsNavigatorTreeModel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DefinitionsNavigatorTreeModel extends DefaultTreeModel {

	private static final long serialVersionUID = -2998651346750902181L;

	private Definitions definitions;

	public DefinitionsNavigatorTreeModel(Definitions definitions) {
		super(new BPMNTreeNode(), true);
		this.definitions = definitions;
	}

	protected BPMNTreeNode createNode(XMLElement el) {
		return new BPMNTreeNode(el);
	}

	public BPMNTreeNode getRootNode() {
		return (BPMNTreeNode) super.getRoot();
	}

	public void clearTree() {
		getRootNode().removeAllChildren();
		reload();
	}

	public boolean isLeaf(Object node) {
		Object o = ((BPMNTreeNode) node).getUserObject();
		if (o instanceof XMLElement) {
			if (o instanceof FlowElementsContainer) {
				return ((FlowElementsContainer) o).getFlowElements().size() == 0;
			} else if (o instanceof FlowElement || o instanceof Participant || o instanceof MessageFlow) {
				return true;
			}
		}
		return false;
	}

	public BPMNTreeNode findNode(Object el) {
		return findNode(getRootNode(), el);
	}

	protected BPMNTreeNode findNode(BPMNTreeNode start, Object el) {
		if (start.getUserObject() == el) {
			return start;
		}
		Enumeration<?> nodes = start.children();
		while (nodes.hasMoreElements()) {
			BPMNTreeNode child = (BPMNTreeNode) nodes.nextElement();
			BPMNTreeNode node = findNode(child, el);
			if (node != null) {
				return node;
			}
		}
		return null;
	}

	protected BPMNTreeNode insertNode(BPMNTreeNode parent, XMLElement el) {
		if (el == null) {
			return null;
		}
		BPMNTreeNode node = createNode(el);
		insertNodeInto(node, parent, parent.getChildCount());
		if (el instanceof SubProcess) {
			for (XMLElement flowEl : ((SubProcess) el).getFlowElementList()) {
				insertNode(node, flowEl);
			}
		}
		return node;
	}

	public void createTree() {
		BPMNTreeNode rootNode = insertNode(getRootNode(), definitions);
		Choreography choreography = BPMNModelUtils.getChoreography(definitions);
		BPMNTreeNode node = insertNode(rootNode, choreography);
		if (choreography != null) {
			for (XMLElement part : choreography.getParticipantList()) {
				insertNode(node, part);
			}
		} else {
			List<Collaboration> collaborations = BPMNModelUtils.getCollaborations(definitions);
			for (Collaboration c : collaborations) {
				node = insertNode(rootNode, c);
				for (XMLElement part : c.getParticipantList()) {
					insertNode(node, part);
				}
				for (XMLElement mf : c.getMessageFlowList()) {
					insertNode(node, mf);
				}
			}
		}

		for (BPMNProcess process : definitions.getProcesses()) {
			node = insertNode(rootNode, process);
			for (XMLElement flowEl : process.getFlowElementList()) {
				if (flowEl instanceof DataObject) {
					continue;
				}
				insertNode(node, flowEl);
			}
		}
	}

}
