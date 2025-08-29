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

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.common.Resource;
import org.yaoqiang.model.bpmn.elements.core.common.ResourceParameter;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceParameterBinding;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceParameterBindings;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceRole;

/**
 * ResourceParameterBindingPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ResourceParameterBindingPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	protected XMLComboPanel parameterPanel;

	protected XMLPanel expressionPanel;

	public ResourceParameterBindingPanel(PanelContainer pc, ResourceParameterBinding owner, Resource resource) {
		super(pc, owner);
		this.setLayout(new BorderLayout());

		XMLElement resourceName = resource.get("name");
		XMLElement resourceId = resource.get("id");
		JPanel sourceParameterPanel = new JPanel();
		sourceParameterPanel.setLayout(new BoxLayout(sourceParameterPanel, BoxLayout.X_AXIS));
		sourceParameterPanel.add(new XMLTextPanel(pc, resourceName.toValue().length() == 0 ? resourceId : resourceName, "resource", false));
		sourceParameterPanel.add(Box.createHorizontalGlue());
		parameterPanel = new XMLComboPanel(pc, owner, "parameterRef", resource.getResourceParameterList(), false, false, true);
		sourceParameterPanel.add(parameterPanel);
		this.add(sourceParameterPanel, BorderLayout.NORTH);
		expressionPanel = new ExpressionPanel(pc, owner.getExpressionElement(), "expression", 360, 100);
		this.add(expressionPanel, BorderLayout.CENTER);
		
	}

	public void saveObjects() {
		ResourceParameterBinding rpb = (ResourceParameterBinding) owner;
		Object obj = parameterPanel.getSelectedItem();
		if (obj instanceof ResourceParameter) {
			rpb.setParameterRef(((ResourceParameter) obj).getId());
		}
		expressionPanel.saveObjects();
		ResourceParameterBindings rpbs = ((ResourceParameterBindings) getOwner().getParent());
		TablePanel parentPanel = (TablePanel) getParentPanel();
		XMLComboPanel resourceRefPanel = ((ResourceRolePanel)parentPanel.getParent().getParent()).getResourceRefPanel();
		if (rpbs.size() == 0) {
			resourceRefPanel.setEnabled(false);
		}
		Resource resource = (Resource) resourceRefPanel.getSelectedItem();
		if (rpb.getId().length() == 0) {
			rpb.setId(rpbs.createId(((ResourceRole)rpbs.getParent().getParent().getParent()).getId() + "_" + resource.getId() + "_B"));
		}
		rpbs.add(rpb);
		parentPanel.addRow(rpb);
	}

}
