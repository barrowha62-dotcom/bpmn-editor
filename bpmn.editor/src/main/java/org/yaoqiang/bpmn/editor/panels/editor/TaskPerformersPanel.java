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
package org.yaoqiang.bpmn.editor.panels.editor;

import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileInputStream;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.filechooser.FileFilter;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.Utils;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.DBTableGenerator;
import org.yaoqiang.bpmn.editor.utils.BPMNEditorUtils;

public class TaskPerformersPanel extends Panel {

	private static final long serialVersionUID = 8147613362885066804L;

	public TaskPerformersPanel(PanelContainer pc, final Connection owner) {
		super(pc, owner);
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		add(Box.createHorizontalStrut(5));

		final JPanel tablePanel = new JPanel(new CardLayout());
		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("userCode");
		columnsToShow.add("userName");
		final TablePanel userTable = new TablePanel(panelContainer, null, DBTableGenerator.getInstance(), "", null, columnsToShow,
				BPMNEditorUtils.getUserPerformers(owner), 280, 250, false, true);
		tablePanel.add(userTable, "user");
		columnsToShow = new ArrayList<String>();
		columnsToShow.add("groupCode");
		columnsToShow.add("groupName");
		final TablePanel groupTable = new TablePanel(panelContainer, null, DBTableGenerator.getInstance(), "", null, columnsToShow,
				BPMNEditorUtils.getGroupPerformers(owner), 280, 250, false, true);
		tablePanel.add(groupTable, "group");

		JPanel buttonPanel = new JPanel();
		buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
		buttonPanel.add(Box.createHorizontalStrut(5));

		ButtonGroup group = new ButtonGroup();
		JRadioButton userPerformer = new JRadioButton(ResourceMap.getString("userPerformer.Item.text"));
		userPerformer.setSelected(true);
		userPerformer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				CardLayout cl = (CardLayout) (tablePanel.getLayout());
				cl.show(tablePanel, "user");
			}
		});
		group.add(userPerformer);
		buttonPanel.add(userPerformer);

		JRadioButton groupPerformer = new JRadioButton(ResourceMap.getString("groupPerformer.Item.text"));
		groupPerformer.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent evt) {
				CardLayout cl = (CardLayout) (tablePanel.getLayout());
				cl.show(tablePanel, "group");
			}
		});
		group.add(groupPerformer);
		buttonPanel.add(groupPerformer);

		JButton importData = new JButton(ResourceMap.getString("ImportPerformers.Button.text"));
		importData.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent ae) {
				JFileChooser fc = new JFileChooser(ASAF.getLastOpenDir());
				fc.setAcceptAllFileFilterUsed(false);
				fc.setFileFilter(new DefaultFileFilter(".sql", "SQL " + ResourceMap.getString("file.Label.text") + " (.sql)"));
				int rc = fc.showDialog(null, ResourceMap.getString("importPerformers.Button.text"));
				if (rc == JFileChooser.APPROVE_OPTION) {
					File file = fc.getSelectedFile();
					ASAF.setLastOpenDir(file.getParent());
					try {
						Utils.executeSQL(owner, new FileInputStream(file));
						userTable.fillTableContent(BPMNEditorUtils.getUserPerformers(owner));
						groupTable.fillTableContent(BPMNEditorUtils.getGroupPerformers(owner));
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
			}
		});
		buttonPanel.add(Box.createHorizontalGlue());
		buttonPanel.add(importData);
		buttonPanel.add(Box.createHorizontalStrut(5));
		add(buttonPanel);

		add(tablePanel);
	}

	protected class DefaultFileFilter extends FileFilter {

		private String extension;

		private String description;

		public DefaultFileFilter(String extension, String description) {
			this.extension = extension.toLowerCase();
			this.description = description;
		}

		public boolean accept(File f) {
			String filename = f.getName().toLowerCase();
			return f.isDirectory() || filename.toLowerCase().endsWith(extension);
		}

		public String getDescription() {
			return description;
		}

		public String getExtension() {
			return extension;
		}
	}
}
