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

import java.io.File;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.FileTab;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLMultiLineTextPanel;
import org.yaoqiang.bpmn.editor.panels.XMLTextPanel;
import org.yaoqiang.bpmn.editor.utils.BPMNEditorUtils;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.elements.Import;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.xsd.elements.Schema;

/**
 * SaveToRepositoryPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class SaveToRepositoryPanel extends Panel {

	private static final long serialVersionUID = 2394524514895491637L;

	protected int revision;
	protected boolean exist;

	protected XMLTextPanel idPanel;
	protected XMLTextPanel namePanel;
	protected TextPanel createDatePanel;
	protected TextPanel modDatePanel;
	protected TextPanel authorPanel;
	protected TextPanel revisionPanel;
	protected XMLMultiLineTextPanel commentPanel;

	public SaveToRepositoryPanel(PanelContainer pc, Definitions owner) {
		super(pc, owner);
		this.setLayout(new BoxLayout(this, BoxLayout.X_AXIS));

		JPanel definitionsPanel = new JPanel();
		definitionsPanel.setLayout(new BoxLayout(definitionsPanel, BoxLayout.Y_AXIS));
		definitionsPanel.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("definitions.Dialog.title")));

		idPanel = new XMLTextPanel(pc, owner.get("id"), 100, false);
		namePanel = new XMLTextPanel(pc, owner.get("name"), 100);

		String createTime = BPMNEditorUtils.getBPMNDefinitionsCreateTime(ASAF.getDBConnection(), idPanel.getText());
		if (createTime != null) {
			exist = true;
			revision = BPMNEditorUtils.getBPMNDefinitionsRevision(ASAF.getDBConnection(), idPanel.getText());
		}
		revision++;

		modDatePanel = new TextPanel(pc, null, "modDate", ASAF.DF.format(new Date()), 100, false);
		createDatePanel = new TextPanel(pc, null, "createDate", createTime == null ? modDatePanel.getText() : createTime, 100, false);

		definitionsPanel.add(idPanel);
		definitionsPanel.add(namePanel);
		definitionsPanel.add(createDatePanel);
		definitionsPanel.add(modDatePanel);

		JPanel versionPanel = new JPanel();
		versionPanel.setLayout(new BoxLayout(versionPanel, BoxLayout.Y_AXIS));
		versionPanel.setBorder(BorderFactory.createTitledBorder(ResourceMap.getString("version.title")));

		revisionPanel = new TextPanel(pc, null, "revision", false, String.valueOf(revision), 50, 27, false);
		authorPanel = new TextPanel(pc, null, "author", System.getProperty("user.name"), true);
		JPanel authorRevPanel = new JPanel();
		authorRevPanel.setLayout(new BoxLayout(authorRevPanel, BoxLayout.X_AXIS));
		authorRevPanel.add(revisionPanel);
		authorRevPanel.add(Box.createHorizontalGlue());
		authorRevPanel.add(authorPanel);

		commentPanel = new XMLMultiLineTextPanel(pc, owner, "comment", 300, 90);
		versionPanel.add(authorRevPanel);
		versionPanel.add(commentPanel);

		this.add(definitionsPanel);
		this.add(versionPanel);
		validateInput();
	}

	public void validateInput() {
		for (XMLElement el : ((Definitions) owner).getImportList()) {
			Import i = (Import) el;
			String location = XMLModelUtils.getAbsoluteFilePath(ASAF.getSelectedFileTab().getFile().getParent(), i.getLocation());
			if (!new File(location).exists() && !location.startsWith("http")) {
				getPanelContainer().setWarningMessage(ResourceMap.getString("importedFileNotFound.text", location));
				getPanelContainer().getParentDialog().setHasValidationError(true);
				return;
			} else {
				if (Import.Type.XML_SCHEMA.equals(i.getImportType())) {
					Schema schema = XMLModelUtils.parseSchema(location);
					if (!XMLModelUtils.isValidSchema(schema)) {
						getPanelContainer().setWarningMessage(ResourceMap.getString("invalidXmlSchema.text", location));
						getPanelContainer().getParentDialog().setHasValidationError(true);
						return;
					}
				}
			}
		}
		getPanelContainer().clearMessage();
		getPanelContainer().getParentDialog().setHasValidationError(false);
	}

	public void saveObjects() {
		namePanel.saveObjects();
		FileTab fileTab = ASAF.getSelectedFileTab();
		if (fileTab instanceof BPMNFileTab) {
			BPMNEditorUtils.saveBPMNDefinitions(ASAF.getDBConnection(), ((BPMNFileTab) fileTab).getGraph(), namePanel.getText(), authorPanel.getText(),
					commentPanel.getText(), modDatePanel.getText(), exist, revision);
			ASAF.fireViewEvent("repoChange", null);
			((BPMNFileTab) fileTab).refreshHistoryTablePane();
		}
	}

}
