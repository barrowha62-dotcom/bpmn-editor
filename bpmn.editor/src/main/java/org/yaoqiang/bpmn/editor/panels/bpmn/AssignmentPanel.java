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

import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.fife.rsta.ac.LanguageSupportFactory;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLMultiLineTextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.bpmn.editor.panels.ls.XMLCompletionProvider;
import org.yaoqiang.bpmn.editor.panels.ls.XMLLanguageSupport;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.events.CatchEvent;
import org.yaoqiang.model.bpmn.elements.events.ThrowEvent;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.data.Assignment;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataInputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;
import org.yaoqiang.model.util.XMLModelUtils;

/**
 * AssignmentPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class AssignmentPanel extends XMLPanel {

	private static final long serialVersionUID = 5749813031095862122L;

	private XMLCompletionProvider provider;

	private XMLMultiLineTextPanel fromPanel;

	private XMLMultiLineTextPanel toPanel;

	private XMLComplexElement fromStructure;

	private XMLComplexElement toStructure;

	private String[] fromVars = new String[] {};

	private String[] toVars = new String[] {};

	public AssignmentPanel(PanelContainer pc, Assignment owner) {
		super(pc, owner);
		setLayout(new BorderLayout());
		fromPanel = new XMLMultiLineTextPanel(pc, owner.get("from"), "from", 380, 80);
		fromPanel.addValidation(this);
		toPanel = new XMLMultiLineTextPanel(pc, owner.get("to"), "to", 380, 80);
		toPanel.addValidation(this);

		XMLLanguageSupport support = (XMLLanguageSupport) LanguageSupportFactory.get().getSupportFor(SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT);
		provider = support.getProvider();
		if (fromPanel.getText().length() == 0) {
			ItemAwareElement dataElement = getSourceDataElement(owner);
			if (dataElement != null) {
				fromPanel.setText(dataElement.getName());
			}
		}

		if (toPanel.getText().length() == 0) {
			ItemAwareElement dataElement = getTargetDataElement(owner);
			if (dataElement != null) {
				toPanel.setText(dataElement.getName());
			}
		}

		add(new XMLTextPanel(pc, owner.get("id"), false), BorderLayout.NORTH);
		JPanel fromToPanel = new JPanel();
		fromToPanel.setLayout(new BoxLayout(fromToPanel, BoxLayout.Y_AXIS));
		fromToPanel.add(fromPanel);
		fromToPanel.add(toPanel);
		add(fromToPanel);

		validateInput();
	}

	private ItemAwareElement getSourceDataElement(Assignment assignment) {
		ItemAwareElement dataElement = null;

		DataAssociation da = assignment.getParent().getParent();
		XMLElement actOrEvt = BPMNModelUtils.getParentActivityOrEvent(da);

		String sourceRef = da.getSourceRef();
		if (sourceRef.length() == 0) {
			DataAssociationPanel daPanel = (DataAssociationPanel) getParentPanel().getParent().getParent();
			Object sel = daPanel.getSourceRefPanel().getSelectedItem();
			if (sel instanceof ItemAwareElement) {
				sourceRef = ((ItemAwareElement) sel).getId();
			}
		}

		if (da instanceof DataInputAssociation) {
			dataElement = ((DataInputAssociation) da).getSourceDataElement(sourceRef);
		} else if (da instanceof DataOutputAssociation) {
			if (actOrEvt instanceof Activity) {
				dataElement = ((Activity) actOrEvt).getDataOutput(sourceRef);
			} else if (actOrEvt instanceof CatchEvent) {
				dataElement = ((CatchEvent) actOrEvt).getDataOutput(sourceRef);
			}
		}

		return dataElement;
	}

	private ItemAwareElement getTargetDataElement(Assignment assignment) {
		ItemAwareElement dataElement = null;

		DataAssociation da = assignment.getParent().getParent();
		XMLElement actOrEvt = BPMNModelUtils.getParentActivityOrEvent(da);

		String targetRef = da.getTargetRef();
		if (targetRef.length() == 0) {
			DataAssociationPanel daPanel = (DataAssociationPanel) getParentPanel().getParent().getParent();
			Object sel = daPanel.getTargetRefPanel().getSelectedItem();
			if (sel instanceof ItemAwareElement) {
				targetRef = ((ItemAwareElement) sel).getId();
			}
		}

		if (da instanceof DataOutputAssociation) {
			dataElement = ((DataOutputAssociation) da).getTargetDataElement(targetRef);
		} else if (da instanceof DataInputAssociation) {
			if (actOrEvt instanceof Activity) {
				dataElement = ((Activity) actOrEvt).getDataInput(targetRef);
			} else if (actOrEvt instanceof ThrowEvent) {
				dataElement = ((ThrowEvent) actOrEvt).getDataInput(targetRef);
			}
		}
		return dataElement;
	}

	public void validateInput() {
		if (fromPanel.getText().isEmpty() || toPanel.getText().isEmpty()) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("expressionCanNotBeEmpty.text"));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return;
		}

		if (validateExpression(fromPanel) || validateExpression(toPanel)) {
			return;
		}

		getPanelContainer().clearMessage();
		getPanelContainer().getParentDialog().setHasValidationError(false);
	}

	private boolean validateExpression(XMLMultiLineTextPanel expressionPanel) {
		String text = expressionPanel.getText();
		if (text.startsWith(".") || text.endsWith(".")) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("expressionIsNotDataElement.text", text));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return true;
		}

		String[] vars = text.split("\\.");
		if (vars[0].startsWith("new ")) {// Case: new java.util.Date().toString();
			return false;
		}
		if (vars.length == 1) {
			expressionPanel.setData(null);
		}

		XMLElement dataElement = provider.getDataElement(expressionPanel.getOwner(), vars[0]);
		if (dataElement == null) {
			getPanelContainer().setErrorMessage(ResourceMap.getString("expressionIsNotDataElement.text", vars[0]));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return true;
		}

		XMLComplexElement structure = ((ItemAwareElement) dataElement).getStructure();

		if (vars.length > 1) {
			if (structure != null) {
				XMLComplexElement xml = XMLModelUtils.generateXmlFromSchema(structure, true, "m");
				if (validateMethods(vars, 1, xml, expressionPanel)) {
					return true;
				}
			}
		}

		if (expressionPanel.getOwner().toName().equals("from")) {
			fromVars = vars;
			fromStructure = structure;
			toVars = new String[] {};
			toStructure = null;
		} else {
			toVars = vars;
			toStructure = structure;
		}

		if (fromVars.length == 1 && toVars.length == 1) {
			if (fromStructure != null && (!fromStructure.equals(toStructure) || !fromStructure.get("name").equals(toStructure.get("name")))) {
				getPanelContainer().setErrorMessage(ResourceMap.getString("expressionsNotCompatible.text"));
				getPanelContainer().getParentDialog().setHasValidationError(true);
				return true;
			}
		}

		if (toVars.length > 0 && (fromVars.length > 1 || toVars.length > 1)) {
			if (!compatibleElement()) {
				getPanelContainer().setErrorMessage(ResourceMap.getString("expressionsNotCompatible.text"));
				getPanelContainer().getParentDialog().setHasValidationError(true);
				return true;
			}
		}

		return false;
	}

	private boolean validateMethods(String[] vars, int i, XMLComplexElement xml, XMLMultiLineTextPanel expressionPanel) {
		boolean isValid = xml.isEmpty();
		XMLElement next = null;
		for (XMLElement el : xml.getXMLElements()) {
			String method = "get(\"" + el.toName() + "\")";
			if (i < vars.length) {
				if (vars[i].equals(method)) {
					i++;
					next = el;
					expressionPanel.setData(next);
					isValid = true;
					break;
				}
			} else {
				isValid = true;
			}
		}
		if (isValid) {
			if (next instanceof XMLComplexElement) {
				return validateMethods(vars, i, (XMLComplexElement) next, expressionPanel);
			}
		} else {
			getPanelContainer().setErrorMessage(ResourceMap.getString("expressionIsNotDataElement.text", buildExpression(vars, i)));
			getPanelContainer().getParentDialog().setHasValidationError(true);
			return true;
		}
		return false;
	}

	private boolean compatibleElement() {
		Object fromData = fromPanel.getData();
		Object toData = toPanel.getData();
		if (fromData == null && fromStructure != null) {
			fromData = XMLModelUtils.generateXmlFromSchema(fromStructure, true, "m");
		}
		if (toData == null && toStructure != null) {
			toData = XMLModelUtils.generateXmlFromSchema(toStructure, true, "m");
		}

		if (fromData instanceof XMLComplexElement && toData instanceof XMLComplexElement) {
			if (!((XMLComplexElement) fromData).getXMLElements().isEmpty() && !((XMLComplexElement) toData).getXMLElements().isEmpty()) {
				for (XMLElement child : ((XMLComplexElement) fromData).getXMLElements()) {
					if (((XMLComplexElement) toData).get(child.toName()) == null) {
						return false;
					}
				}
			} else if (((XMLComplexElement) fromData).getXMLElements().isEmpty() && ((XMLComplexElement) toData).getXMLElements().isEmpty()) {

			} else {
				return false;
			}
		} else if (fromData instanceof XMLComplexElement || toData instanceof XMLComplexElement) {
			if (toData == null && !fromVars[fromVars.length - 1].equals("toValue()")) {
				return false;
			}
		}

		return true;
	}

	private String buildExpression(String[] vars, int index) {
		String expr = vars[0];
		for (int i = 1; i <= index && i < vars.length; i++) {
			expr += "." + vars[i];
		}
		return expr;
	}

	public void saveObjects() {
		fromPanel.saveObjects();
		toPanel.saveObjects();
		super.saveObjects();
	}

}
