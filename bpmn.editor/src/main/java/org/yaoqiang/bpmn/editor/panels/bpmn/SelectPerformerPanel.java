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
package org.yaoqiang.bpmn.editor.panels.bpmn;

import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.editor.PerformerListItem;
import org.yaoqiang.bpmn.editor.utils.BPMNEditorUtils;

public class SelectPerformerPanel extends Panel {

	private static final long serialVersionUID = -626988781880640740L;

	private String performerType = "user";

	private JList userlist;

	private JList grouplist;

	public SelectPerformerPanel(PanelContainer pc, Connection owner, String type) {
		super(pc, null);
		this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

		final JPanel listPanel = new JPanel(new CardLayout());

		List<PerformerListItem> userPerformers = new ArrayList<PerformerListItem>();
		for (Map<String, Object> p : BPMNEditorUtils.getUserPerformers(owner)) {
			userPerformers.add(new PerformerListItem(p));
		}
		userlist = new JList(userPerformers.toArray());
		listPanel.add(userlist, "user");

		List<PerformerListItem> groupPerformers = new ArrayList<PerformerListItem>();
		for (Map<String, Object> p : BPMNEditorUtils.getGroupPerformers(owner)) {
			groupPerformers.add(new PerformerListItem(p));
		}
		grouplist = new JList(groupPerformers.toArray());
		listPanel.add(grouplist, "group");

		JPanel buttonPanel = new JPanel();
		buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
		buttonPanel.add(Box.createHorizontalStrut(5));

		ButtonGroup group = new ButtonGroup();
		JRadioButton userPerformer = new JRadioButton(ResourceMap.getString("userPerformer.Item.text"));
		userPerformer.setSelected(true);
		userPerformer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				CardLayout cl = (CardLayout) (listPanel.getLayout());
				cl.show(listPanel, "user");
				performerType = "user";
			}
		});
		group.add(userPerformer);
		buttonPanel.add(userPerformer);

		JRadioButton groupPerformer = new JRadioButton(ResourceMap.getString("groupPerformer.Item.text"));
		groupPerformer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				CardLayout cl = (CardLayout) (listPanel.getLayout());
				cl.show(listPanel, "group");
				performerType = "group";
			}
		});
		group.add(groupPerformer);
		buttonPanel.add(groupPerformer);

		add(buttonPanel);
		add(listPanel);
	}

	public void saveObjects() {
		Panel parent = getParentPanel();
		if (parent instanceof ResourceAssignmentPanel) {
			String performer = "";
			if ("user".equals(performerType)) {
				Object[] users = userlist.getSelectedValues();
				for (Object u : users) {
					Map<?, ?> user = (Map<?, ?>) ((PerformerListItem) u).getObject();
					performer += user.get("userCode") + ";";
				}
			} else {
				Object[] groups = grouplist.getSelectedValues();
				for (Object g : groups) {
					Map<?, ?> group = (Map<?, ?>) ((PerformerListItem) g).getObject();
					performer += group.get("groupCode") + ";";
				}
			}
			((ResourceAssignmentPanel) parent).insertPerformer(performer);
		}
	}

}
