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

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BoxLayout;

import org.w3c.dom.Document;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.bpmn.editor.panels.XMLComboPanel;
import org.yaoqiang.bpmn.editor.panels.XMLImportPanel;
import org.yaoqiang.bpmn.editor.panels.XMLLocationPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLConstants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLModelCodec;
import org.yaoqiang.model.bpmn.BPMNModelCodec;
import org.yaoqiang.model.bpmn.BPMNModelConstants;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.dmn.DMNModelCodec;
import org.yaoqiang.model.dmn.DMNModelConstants;
import org.yaoqiang.model.elements.Import;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.wsdl.WSDLModelCodec;
import org.yaoqiang.model.wsdl.WSDLModelConstants;
import org.yaoqiang.model.xsd.elements.Schema;

/**
 * ImportPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ImportPanel extends XMLImportPanel {

	private static final long serialVersionUID = -6025009187221950745L;

	public ImportPanel(PanelContainer pc, final Import owner) {
		super(pc, owner);
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		locationPanel = new XMLLocationPanel(getPanelContainer(), owner.get("location"), "location");
		locationPanel.addValidation(this);
		List<String> choices = new ArrayList<String>();
		choices.add(WSDLModelConstants.WSDL20_NS);
		choices.add(WSDLModelConstants.WSDL_NS);
		choices.add(XMLConstants.XMLNS_XSD);
		choices.add(BPMNModelConstants.BPMN_SEMANTIC_MODEL_NS);
		choices.add(DMNModelConstants.DMN_MODEL_NS);
		importTypePanel = new XMLComboPanel(pc, owner.get("importType"), null, choices, false, true, true);
		namespacePanel = new XMLTextPanel(pc, owner.get("namespace"));
		namespacePanel.addValidation(this);

		add(locationPanel);
		add(importTypePanel);
		add(namespacePanel);
		validateInput();
	}

	public void saveObjects() {
		String old_location = ((Import) owner).getLocation();
		String old_namespace = ((Import) owner).getNamespace();
		locationPanel.saveObjects();
		namespacePanel.saveObjects();
		importTypePanel.saveObjects();

		Definitions definitions = BPMNModelUtils.getDefinitions(getOwner());

		String location = locationPanel.getText();
		String namespace = namespacePanel.getText();
		if (!old_location.isEmpty() && !old_namespace.isEmpty()) {
			if (!old_location.equals(location)) {
				((XMLCollectionElement) getOwner().getParent()).remove(old_location);
			}
			definitions.getImportedElements().remove(old_location);
			if (!old_namespace.equals(namespace)) {
				definitions.changeNamespace(old_namespace, namespace);
			}
		}

		String importType = importTypePanel.getSelectedItem().toString();
		Document document = locationPanel.getDocument();
		if (document != null) {
			File importedFile = locationPanel.getSelectedFile();
			if (importedFile != null) {
				((Import) owner).setImportedFile(importedFile);
				location = importedFile.getAbsolutePath();
			}
			XMLElement importedModel = null;
			if (XMLModelUtils.isBPMNFile(importType)) {
				Definitions bpmnModel = new Definitions();
				new BPMNModelCodec().decode(document.getDocumentElement(), bpmnModel);
				String parentLocation = "";
				if (importedFile != null) {
					parentLocation = importedFile.getParent();
				}
				bpmnModel.initImportedElements(parentLocation);
				importedModel = bpmnModel;
				definitions.addImportedElement(location, bpmnModel.getTargetNamespace(), bpmnModel);
			} else if (XMLModelUtils.isDMNFile(importType)) {
				org.yaoqiang.model.dmn.elements.Definitions dmnModel = new org.yaoqiang.model.dmn.elements.Definitions();
				new DMNModelCodec().decode(document.getDocumentElement(), dmnModel);
				importedModel = dmnModel;
				definitions.addImportedElement(location, dmnModel.getNamespace(), dmnModel);
			} else if (XMLModelUtils.isWSDL11File(importType)) {
				org.yaoqiang.model.wsdl.elements.Definitions wsdlModel = new org.yaoqiang.model.wsdl.elements.Definitions();
				new WSDLModelCodec().decode(document.getDocumentElement(), wsdlModel);
				importedModel = wsdlModel;
				definitions.addImportedElement(location, wsdlModel.getTargetNamespace(), wsdlModel);
			} else if (XMLModelUtils.isXSDFile(importType)) {
				Schema schema = new Schema();
				new XMLModelCodec().decode(document.getDocumentElement(), schema);
				importedModel = schema;
				definitions.addImportedElement(location, schema.getTargetNamespace(), schema);
			} else if (XMLModelUtils.isWSDL20File(importType)) {
				// TODO:
			}
			((Import) owner).setImportedModel(importedModel);
		}

		super.saveObjects();
	}

}
