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

import java.awt.Color;
import java.awt.Component;

import javax.swing.ImageIcon;
import javax.swing.JTree;
import javax.swing.UIManager;
import javax.swing.tree.DefaultTreeCellRenderer;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.model.bpmn.elements.artifacts.Association;
import org.yaoqiang.model.bpmn.elements.collaboration.MessageFlow;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.events.EndEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.StartEvent;
import org.yaoqiang.model.bpmn.elements.gateways.Gateway;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;

/**
 * BPMNTreeCellRenderer
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNTreeCellRenderer extends DefaultTreeCellRenderer {

	private static final long serialVersionUID = -7078257457779457492L;

	private static final ImageIcon NODE_ICON_PROCESS = new ImageIcon(BPMNTreeCellRenderer.class.getResource("/org/yaoqiang/bpmn/editor/resources/icons/nodes/process.png"));
	private static final ImageIcon NODE_ICON_PARTICIPANT = new ImageIcon(BPMNTreeCellRenderer.class.getResource("/org/yaoqiang/bpmn/editor/resources/icons/nodes/participant.png"));
	private static final ImageIcon NODE_ICON_GATEWAY = new ImageIcon(BPMNTreeCellRenderer.class.getResource("/org/yaoqiang/bpmn/editor/resources/icons/nodes/gateway.png"));
	private static final ImageIcon NODE_ICON_START_EVENT = new ImageIcon(BPMNTreeCellRenderer.class.getResource("/org/yaoqiang/bpmn/editor/resources/icons/nodes/start_event.png"));
	private static final ImageIcon NODE_ICON_END_EVENT = new ImageIcon(BPMNTreeCellRenderer.class.getResource("/org/yaoqiang/bpmn/editor/resources/icons/nodes/end_event.png"));
	private static final ImageIcon NODE_ICON_INTERMEDIATE_EVENT = new ImageIcon(
			BPMNTreeCellRenderer.class.getResource("/org/yaoqiang/bpmn/editor/resources/icons/nodes/intermediate_event.png"));
	private static final ImageIcon NODE_ICON_SUBPROCESS = new ImageIcon(BPMNTreeCellRenderer.class.getResource("/org/yaoqiang/bpmn/editor/resources/icons/nodes/subprocess.png"));
	private static final ImageIcon NODE_ICON_CALL_ACTIVITY = new ImageIcon(
			BPMNTreeCellRenderer.class.getResource("/org/yaoqiang/bpmn/editor/resources/icons/nodes/call_activity.png"));
	private static final ImageIcon NODE_ICON_ACTIVITY = new ImageIcon(BPMNTreeCellRenderer.class.getResource("/org/yaoqiang/bpmn/editor/resources/icons/nodes/activity.png"));
	private static final ImageIcon NODE_ICON_EDGE = new ImageIcon(BPMNTreeCellRenderer.class.getResource("/org/yaoqiang/bpmn/editor/resources/icons/nodes/edge.png"));

	static {
		UIManager.put("Tree.drawsFocusBorderAroundIcon", false);
		UIManager.put("Tree.drawDashedFocusIndicator", false);
	}

	public Color getBorderSelectionColor() {
		return getBackgroundSelectionColor();
	}

	public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded, boolean leaf, int row, boolean hasFocus) {
		super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);

		BPMNTreeNode node = (BPMNTreeNode) value;
		Object o = node.getUserObject();
		ImageIcon icon = null;
		if (o instanceof BPMNProcess) {
			icon = NODE_ICON_PROCESS;
		} else if (o instanceof Participant) {
			icon = NODE_ICON_PARTICIPANT;
		} else if (o instanceof Gateway) {
			icon = NODE_ICON_GATEWAY;
		} else if (o instanceof Event) {
			if (o instanceof StartEvent) {
				icon = NODE_ICON_START_EVENT;
			} else if (o instanceof EndEvent) {
				icon = NODE_ICON_END_EVENT;
			} else {
				icon = NODE_ICON_INTERMEDIATE_EVENT;
			}
		} else if (o instanceof SubProcess) {
			icon = NODE_ICON_SUBPROCESS;
		} else if (o instanceof CallActivity) {
			icon = NODE_ICON_CALL_ACTIVITY;
			setText(ResourceMap.getString("callActivity.Label.text"));
		} else if (o instanceof Activity) {
			icon = NODE_ICON_ACTIVITY;
		} else if (o instanceof SequenceFlow || o instanceof MessageFlow || o instanceof Association || o instanceof DataAssociation) {
			icon = NODE_ICON_EDGE;
		}
		setIcon(icon);
		return this;
	}
}
