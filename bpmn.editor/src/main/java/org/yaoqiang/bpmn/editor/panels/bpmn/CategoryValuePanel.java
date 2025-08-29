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
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.BPMNEditorDialog;
import org.yaoqiang.bpmn.editor.panels.BPMNTableGenerator;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.artifacts.CategoryValue;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElement;

/**
 * CategoryValuePanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class CategoryValuePanel extends XMLPanel {

	private static final long serialVersionUID = 435630738846672604L;

	protected XMLTextPanel valuePanel;

	protected TablePanel flowElementsPanel;

	public CategoryValuePanel(PanelContainer pc, CategoryValue owner) {
		super(pc, owner);
		setLayout(new BorderLayout());

		JPanel northPanel = new JPanel();
		northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));

		valuePanel = new XMLTextPanel(pc, owner.get("value"), 50);
		valuePanel.addValidation(this);
		JPanel idValuePanel = new JPanel();
		idValuePanel.setLayout(new BoxLayout(idValuePanel, BoxLayout.X_AXIS));
		idValuePanel.add(new XMLTextPanel(pc, owner.get("id"), 50, false));
		idValuePanel.add(Box.createHorizontalGlue());
		idValuePanel.add(valuePanel);
		northPanel.add(idValuePanel);

		JPanel buttonPanel = new JPanel();
		buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
		buttonPanel.add(Box.createHorizontalStrut(5));
		buttonPanel.add(createToolbarButton(selectAction));
		buttonPanel.add(Box.createHorizontalGlue());
		northPanel.add(buttonPanel);

		add(northPanel, BorderLayout.NORTH);

		List<String> columnsToShow = new ArrayList<String>();
		columnsToShow.add("id");
		columnsToShow.add("type");
		columnsToShow.add("name");
		flowElementsPanel = new TablePanel(getPanelContainer(), owner, new BPMNTableGenerator(), "", "categorizedFlowElements", columnsToShow, owner.getCategorizedFlowElements(),
				350, 300, false, false);
		add(flowElementsPanel, BorderLayout.CENTER);
		validateInput();
	}

	public void validateInput() {
		if (valuePanel.getText().isEmpty()) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("valueCanNotBeEmpty.text"));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return;
		}
		getPanelContainer().clearMessage();
		getPanelContainer().getParentDialog().setHasValidationError(false);
	}

	public void saveObjects() {
		valuePanel.saveObjects();
		super.saveObjects();

		List<XMLElement> oldList = ((CategoryValue) owner).getCategorizedFlowElements(false);
		for (XMLElement el : oldList) {
			((FlowElement) el).removeCategoryValueRef(((CategoryValue) owner).getId());
		}
		List<XMLElement> newElList = new ArrayList<XMLElement>();
		List<Object> newList = flowElementsPanel.getAllElements();
		for (Object el : newList) {
			newElList.add((XMLElement) el);
			((FlowElement) el).addCategoryValueRef(((CategoryValue) owner).getId());
		}
		((CategoryValue) owner).setCategorizedFlowElements(newElList);
	}

	public JButton createToolbarButton(Action a) {
		String actionName = (String) a.getValue(Action.NAME);
		JButton b = new JButton(ResourceMap.getString(actionName + ".Action.text"));
		b.setName(actionName);
		b.addActionListener(a);
		b.setToolTipText(ResourceMap.getString(actionName + ".Action.text"));
		return b;
	}

	protected Action selectAction = new AbstractAction("selectFlowElements") {
		private static final long serialVersionUID = 1L;

		public void actionPerformed(ActionEvent ae) {
			BPMNEditorDialog.createDialog().show(flowElementsPanel, owner, "selectFlowElements");
		}
	};
}
