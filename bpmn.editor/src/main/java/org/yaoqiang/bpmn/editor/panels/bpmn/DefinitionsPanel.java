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

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLMultiLineTextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.bpmn.BPMNModelConstants;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;

/**
 * DefinitionsPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DefinitionsPanel extends XMLPanel {

	private static final long serialVersionUID = 3414188079813426576L;
	protected XMLPanel namePanel;
	protected XMLComboPanel typeLanguagePanel;
	protected XMLComboPanel expressionLanguagePanel;

	private XMLMultiLineTextPanel descriptionPanel;

	public DefinitionsPanel(PanelContainer pc, final Definitions owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		namePanel = new XMLTextPanel(pc, owner.get("name"));

		JPanel rowPanel = new JPanel();
		rowPanel.setLayout(new BoxLayout(rowPanel, BoxLayout.X_AXIS));
		final XMLTextPanel idPanel = new XMLTextPanel(pc, owner.get("id"), false);
		rowPanel.add(idPanel);
		JButton genId = new JButton("Gen-Id");
		genId.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				owner.getNamespaces().remove(owner.getTargetNamespace());
				owner.setId("_" + System.currentTimeMillis());
				owner.setTargetNamespace(BPMNModelConstants.BPMN_TARGET_MODEL_NS + owner.getId());
				owner.getNamespaces().put(owner.getTargetNamespace(), "tns");
				idPanel.setText(owner.getId());
			}
		});
		rowPanel.add(genId);
		rowPanel.add(Box.createHorizontalStrut(5));
		List<String> choices = new ArrayList<String>();
		choices.add("http://www.w3.org/2001/XMLSchema");
		choices.add("http://www.java.com/javaTypes");
		choices.add("http://java.sun.com/");
		choices.add("http://jcp.org/en/jsr/detail?id=270");
		typeLanguagePanel = new XMLComboPanel(pc, owner.get("typeLanguage"), null, choices, 150, false, true, true);
		typeLanguagePanel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				Object sel = typeLanguagePanel.getSelectedItem();
				if (sel.equals("http://www.w3.org/2001/XMLSchema")) {
					expressionLanguagePanel.setSelectedItem("http://www.w3.org/1999/XPath");
				} else if (sel.equals("http://www.java.com/javaTypes")) {
					expressionLanguagePanel.setSelectedItem("http://www.mvel.org/2.0");
				} else if (sel.equals("http://java.sun.com/")) {
					expressionLanguagePanel.setSelectedItem("http://java.sun.com/products/jsp/");
				} else if (sel.equals("http://jcp.org/en/jsr/detail?id=270")) {
					expressionLanguagePanel.setSelectedItem("http://www.jcp.org/en/jsr/detail?id=245");
				}
			}
		});
		choices = new ArrayList<String>();
		choices.add("http://www.w3.org/1999/XPath");
		choices.add("http://www.mvel.org/2.0");
		choices.add("http://groovy.codehaus.org/");
		choices.add("http://java.sun.com/products/jsp/");
		choices.add("http://www.jcp.org/en/jsr/detail?id=245");
		expressionLanguagePanel = new XMLComboPanel(pc, owner.get("expressionLanguage"), null, choices, 150, false, true, true);

		JPanel northPanel = new JPanel();
		northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

		northPanel.add(rowPanel);
		northPanel.add(namePanel);
		northPanel.add(typeLanguagePanel);
		northPanel.add(expressionLanguagePanel);

		JPanel generalPanel = new JPanel();
		generalPanel.setLayout(new BorderLayout());
		generalPanel.add(northPanel, BorderLayout.NORTH);

		owner.setValue(owner.getDescription());
		descriptionPanel = new XMLMultiLineTextPanel(getPanelContainer(), owner, null, "text/plain", 350, 100);
		owner.setValue(null);

		JPanel extPanel = new JPanel();
		extPanel.setLayout(new BorderLayout());

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("id");
		columnsToShow.add("name");
		columnsToShow.add("type");
		extPanel.add(new TablePanel(panelContainer, owner.getExtensionElements(), new BPMNTableGenerator(), "extensionElement", null, columnsToShow,
				owner.getExtensionElements().toElements(), 300, 100, true, false), BorderLayout.CENTER);

		JTabbedPane contentPanel = new JTabbedPane();
		add(contentPanel, BorderLayout.CENTER);
		contentPanel.add(ResourceMap.getString("general.Tab.title"), generalPanel);
		contentPanel.add(ResourceMap.getString("description.Tab.title"), descriptionPanel);
		contentPanel.add(ResourceMap.getString("extensionElements.Tab.title"), extPanel);

	}

	public void saveObjects() {
		namePanel.saveObjects();
		expressionLanguagePanel.saveObjects();
		String oldType = ((Definitions) owner).getTypeLanguage();
		String newType = typeLanguagePanel.getSelectedItem().toString();
		typeLanguagePanel.saveObjects();
		if (!oldType.equals(newType)) {
			BPMNModelUtils.refreshTypes((Definitions) owner);
		}
		((Definitions) owner).setDescription(descriptionPanel.getText());
	}

}
