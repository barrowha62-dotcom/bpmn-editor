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
package org.yaoqiang.bpmn.editor.panels;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelFactory;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.AdHocSubProcessPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.AssignmentPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.BusinessRuleTaskPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.CallActivityPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.CategoryPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.CategoryValuePanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.DataAssociationPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.DataInOutPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.DataInputsPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.DataObjectPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.DataOutputsPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.DataStatePanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.DataStorePanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.DefinitionsPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.DocumentationPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ErrorPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ErrorRefPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.EscalationPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.EventDefinitionPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ExpressionPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.FlowElementsPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.GlobalTaskPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ImportPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.InterfacePanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.InterfaceRefPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ItemDefinitionPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.MessagePanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.MultiInstanceLoopCharacteristicsPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.NamespacePanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.OperationPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ParticipantPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ParticipantRefPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.PartnerPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ProcessPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.RecurringTimeIntervalPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ResourceAssignmentPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ResourcePanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ResourceParameterBindingPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ResourceParameterPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ResourceRolePanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.SelectPerformerPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.SignalPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.StandardLoopCharacteristicsPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.TaskPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.TimeIntervalPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.TransactionPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.URLPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ext.DurationPanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ext.ExtensionElementPanel;
import org.yaoqiang.bpmn.editor.panels.editor.ConnectToRepoPanel;
import org.yaoqiang.bpmn.editor.panels.editor.DiagramSettingsPanel;
import org.yaoqiang.bpmn.editor.panels.editor.ElementStylesPanel;
import org.yaoqiang.bpmn.editor.panels.editor.SaveToRepositoryPanel;
import org.yaoqiang.bpmn.editor.panels.editor.SelectCategoryPanel;
import org.yaoqiang.bpmn.editor.panels.editor.TaskPerformersPanel;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Category;
import org.yaoqiang.model.bpmn.elements.artifacts.CategoryValue;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.core.common.BPMNError;
import org.yaoqiang.model.bpmn.elements.core.common.Expression;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerEntity;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerRole;
import org.yaoqiang.model.bpmn.elements.core.common.Resource;
import org.yaoqiang.model.bpmn.elements.core.common.ResourceParameter;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.Documentation;
import org.yaoqiang.model.bpmn.elements.core.foundation.Documentations;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.core.service.Interface;
import org.yaoqiang.model.bpmn.elements.core.service.Operation;
import org.yaoqiang.model.bpmn.elements.events.CatchEvent;
import org.yaoqiang.model.bpmn.elements.events.Escalation;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.EventDefinition;
import org.yaoqiang.model.bpmn.elements.events.EventDefinitions;
import org.yaoqiang.model.bpmn.elements.events.Signal;
import org.yaoqiang.model.bpmn.elements.events.ThrowEvent;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.GlobalTask;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.AdHocSubProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.BusinessRuleTask;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.activities.MultiInstanceLoopCharacteristics;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceAssignmentExpression;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceParameterBinding;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceParameterBindings;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceRole;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceRoles;
import org.yaoqiang.model.bpmn.elements.process.activities.StandardLoopCharacteristics;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.bpmn.elements.process.activities.Task;
import org.yaoqiang.model.bpmn.elements.process.activities.Transaction;
import org.yaoqiang.model.bpmn.elements.process.data.Assignment;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataState;
import org.yaoqiang.model.bpmn.elements.process.data.DataStore;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;
import org.yaoqiang.model.bpmn.elements.process.data.Properties;
import org.yaoqiang.model.elements.Import;

public class BPMNEditorPanelFactory extends PanelFactory {

	public static final String CREATE_CATEGORY = "createCategory";

	public static final String REMOVE_CATEGORY = "removeCategory";

	public static final String RENAME_CATEGORY = "renameCategory";

	public static final String TASK_PERFORMERS = "taskPerformers";

	public static final String SELECT_PERFORMER = "selectPerformer";

	public static final String SAVE_TO_REPOSITORY = "saveToRepository";

	public static final String DIAGRAM_SETTINGS = "diagramSettings";

	public static final String ELEMENT_STYLES = "elementStyles";

	public static final String PREVIEW_DECISION = "previewDecision";

	public static final String CONNECT_TO_REPO = "connectToRepo";

	public static final String DURATION = "duration";

	public static final String EXTENSION_ELEMENTS = "extensionElements";

	private static BPMNEditorPanelFactory factory = null;

	public static BPMNEditorPanelFactory getInstance() {
		if (factory == null) {
			factory = new BPMNEditorPanelFactory();
		}
		return factory;
	}

	@Override
	public Panel createPanel(Object el, String type) {
		if (CREATE_CATEGORY.equals(type)) {
			return new SelectCategoryPanel(panelContainer, el, type);
		} else if (REMOVE_CATEGORY.equals(type)) {
			return new SelectCategoryPanel(panelContainer, el, type);
		} else if (RENAME_CATEGORY.equals(type)) {
			return new SelectCategoryPanel(panelContainer, el, type);
		} else if (TASK_PERFORMERS.equals(type)) {
			return new TaskPerformersPanel(panelContainer, (Connection) el);
		} else if (SELECT_PERFORMER.equals(type)) {
			return new SelectPerformerPanel(panelContainer, (Connection) el, type);
		} else if (SAVE_TO_REPOSITORY.equals(type)) {
			return new SaveToRepositoryPanel(panelContainer, (Definitions) el);
		} else if (ELEMENT_STYLES.equals(type)) {
			return new ElementStylesPanel(panelContainer, null);
		} else if (PREVIEW_DECISION.equals(type)) {
			Panel panel = getPanel(type);
			if (panel != null) {
				panel.initPanel(panelContainer, el, type);
				return panel;
			}
		} else if (DIAGRAM_SETTINGS.equals(type)) {
			return new DiagramSettingsPanel(panelContainer, null);
		} else if (CONNECT_TO_REPO.equals(type)) {
			return new ConnectToRepoPanel(panelContainer, null);
		} else if (DURATION.equals(type)) {
			return new DurationPanel(panelContainer, el);
		} else if (EXTENSION_ELEMENTS.equals(type)) {
			List<String> columnsToShow = new ArrayList<String>();
			columnsToShow.add("id");
			columnsToShow.add("name");
			columnsToShow.add("type");
			return new TablePanel(panelContainer, el, new BPMNTableGenerator(), "extensionElement", null, columnsToShow,
					((XMLExtensionElement) el).getCustomChildElements(), 300, 100, true, false);
		} else if (el instanceof Documentations) {
			List<String> columnsToShow = new ArrayList<String>();
			columnsToShow.add("id");
			columnsToShow.add("type");
			columnsToShow.add("description");
			return new TablePanel(panelContainer, (Documentations) el, new BPMNTableGenerator(), "", null, columnsToShow,
					((Documentations) el).getXMLElements(), 500, 150, true, false);
		} else if (el instanceof Documentation) {
			if ("text".equals(type)) {
				return new XMLMultiLineTextPanel(panelContainer, (Documentation) el, "text", "text/plain", 350, 100);
			} else if ("url".equals(type)) {
				return new URLPanel(panelContainer, (Documentation) el);
			} else if ("file".equals(type)) {
				return new XMLLocationPanel(panelContainer, (Documentation) el, "file");
			} else {
				return new DocumentationPanel(panelContainer, (Documentation) el);
			}
		} else if (el instanceof FlowElements) {
			if ("dataObjects".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				columnsToShow.add("itemSubjectRef");
				columnsToShow.add("isCollection");
				return new TablePanel(panelContainer, (XMLElement) el, new BPMNTableGenerator(), FlowElements.TYPE_DATAOBJECT, null, columnsToShow,
						((FlowElements) el).getDataObjects(), 500, 150, true, false);
			}
		} else if (el instanceof Properties) {
			List<String> columnsToShow = new ArrayList<String>();
			columnsToShow.add("id");
			columnsToShow.add("name");
			columnsToShow.add("itemSubjectRef");
			return new TablePanel(panelContainer, (Properties) el, new BPMNTableGenerator(), "", null, columnsToShow, ((Properties) el).getXMLElements(), 350,
					150, true, false);
		} else if (el instanceof ItemAwareElement && !"predefinedProp".equals(type)) {
			if (el instanceof DataStore) {
				return new DataStorePanel(panelContainer, (DataStore) el);
			} else {
				return new DataObjectPanel(panelContainer, (BaseElement) el);
			}
		} else if (el instanceof DataState) {
			return new DataStatePanel(panelContainer, (DataState) el);
		} else if (el instanceof ResourceRoles) {
			List<String> columnsToShow = new ArrayList<String>();
			columnsToShow.add("id");
			columnsToShow.add("type");
			columnsToShow.add("name");
			columnsToShow.add("resourceRef");
			return new TablePanel(panelContainer, (ResourceRoles) el, new BPMNTableGenerator(), "performer", null, columnsToShow,
					((ResourceRoles) el).getXMLElements(), 450, 150, true, false);
		} else if (el instanceof ResourceRole) {
			return new ResourceRolePanel(panelContainer, (ResourceRole) el);
		} else if (el instanceof ResourceAssignmentExpression) {
			return new ResourceAssignmentPanel(panelContainer, (ResourceAssignmentExpression) el);
		} else if (el instanceof StandardLoopCharacteristics) {
			return new StandardLoopCharacteristicsPanel(panelContainer, (StandardLoopCharacteristics) el);
		} else if (el instanceof MultiInstanceLoopCharacteristics) {
			return new MultiInstanceLoopCharacteristicsPanel(panelContainer, (MultiInstanceLoopCharacteristics) el);
		} else if (el instanceof Activity) {
			if (el instanceof Task) {
				if ("dataInputOutputs".equals(type)) {
					return new DataInOutPanel(panelContainer, (Activity) el);
				} else {
					if (el instanceof BusinessRuleTask) {
						return new BusinessRuleTaskPanel(panelContainer, (BusinessRuleTask) el);
					} else {
						return new TaskPanel(panelContainer, (Task) el);
					}
				}
			} else if (el instanceof CallActivity) {
				if ("dataInputOutputs".equals(type)) {
					return new DataInOutPanel(panelContainer, (Activity) el);
				} else {
					return new CallActivityPanel(panelContainer, (CallActivity) el);
				}
			} else if (el instanceof SubProcess) {
				if ("dataInputOutputs".equals(type)) {
					return new DataInOutPanel(panelContainer, (Activity) el);
				} else {
					if (el instanceof AdHocSubProcess) {
						return new AdHocSubProcessPanel(panelContainer, (AdHocSubProcess) el);
					} else if (el instanceof Transaction) {
						return new TransactionPanel(panelContainer, (Transaction) el);
					}
				}
			}
		} else if (el instanceof Event) {
			if (el instanceof CatchEvent) {
				if ("dataOutputs".equals(type)) {
					return new DataOutputsPanel(panelContainer, (CatchEvent) el);
				}
			} else if (el instanceof ThrowEvent) {
				if ("dataInputs".equals(type)) {
					return new DataInputsPanel(panelContainer, (ThrowEvent) el);
				}
			}
		} else if (el instanceof DataAssociation) {
			return new DataAssociationPanel(panelContainer, (DataAssociation) el);
		} else if (el instanceof Assignment) {
			return new AssignmentPanel(panelContainer, (Assignment) el);
		} else if (el instanceof BPMNProcess) {
			if ("dataInputOutputs".equals(type)) {
				return new DataInOutPanel(panelContainer, (BPMNProcess) el);
			} else {
				return new ProcessPanel(panelContainer, (BPMNProcess) el);
			}
		} else if (el instanceof EventDefinition) {
			return new EventDefinitionPanel(panelContainer, (EventDefinition) el,
					type.length() == 0 || !(((BaseElement) el).getParent() instanceof RootElements));
		} else if (el instanceof EventDefinitions) {
			List<String> columnsToShow = new ArrayList<String>();
			columnsToShow.add("id");
			columnsToShow.add("type");
			columnsToShow.add("reference");
			return new TablePanel(panelContainer, (EventDefinitions) el, new BPMNTableGenerator(), "", null, columnsToShow,
					((Event) ((EventDefinitions) el).getParent()).getAllEventDefinitionList(), 350, 150, true, false);
		} else if (el instanceof Expression) {
			if (((Expression) el).toName().equals("timeDuration")) {
				return new TimeIntervalPanel(panelContainer, (XMLElement) el);
			} else if (((Expression) el).toName().equals("timeCycle")) {
				return new RecurringTimeIntervalPanel(panelContainer, (XMLElement) el);
			} else if (((Expression) el).toName().equals("timeDate")) {
				return new RecurringTimeIntervalPanel(panelContainer, (XMLElement) el);
			}
			return new ExpressionPanel(panelContainer, (XMLElement) el, null, 300, 90);
		} else if (el instanceof Participant) {
			return new ParticipantPanel(panelContainer, (Participant) el);
		} else if (el instanceof XMLTextElement) {
			if (((XMLTextElement) el).toName().equals("errorRef")) {
				return new ErrorRefPanel(panelContainer, (XMLTextElement) el);
			} else if (((XMLTextElement) el).toName().equals("interfaceRef")) {
				return new InterfaceRefPanel(panelContainer, (XMLTextElement) el);
			} else if (((XMLTextElement) el).toName().equals("participantRef")) {
				return new ParticipantRefPanel(panelContainer, (XMLTextElement) el);
			}
		} else if (el instanceof Definitions) {
			if ("namespaces".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("name");
				columnsToShow.add("location");
				return new TablePanel(panelContainer, (Definitions) el, new BPMNTableGenerator(), "namespace", null, columnsToShow,
						((Definitions) el).getNamespaces(), 450, 150, true, false);
			} else if ("itemDefinitions".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("structureRef");
				columnsToShow.add("itemKind");
				columnsToShow.add("isCollection");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_ITEM_DEFINITION, null,
						columnsToShow, ((Definitions) el).getItemDefinitions(), 500, 150, true, false);
			} else if ("resources".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_RESOURCE, null,
						columnsToShow, ((Definitions) el).getResources(), 350, 150, true, false);
			} else if ("imports".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("importType");
				columnsToShow.add("location");
				columnsToShow.add("namespace");
				return new TablePanel(panelContainer, ((Definitions) el).getImports(), new BPMNTableGenerator(), null, null, columnsToShow,
						((Definitions) el).getImportList(), 600, 120, true, false);
			} else if ("globalTasks".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				columnsToShow.add("type");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_GLOBAL_TASK, null,
						columnsToShow, ((Definitions) el).getGlobalTasks(), 350, 150, true, false);
			} else if ("messages".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				columnsToShow.add("itemRef");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_MESSAGE, null,
						columnsToShow, ((Definitions) el).getMessages(), 500, 150, true, false);
			} else if ("errors".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				columnsToShow.add("errorCode");
				columnsToShow.add("structureRef");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_ERROR, null,
						columnsToShow, ((Definitions) el).getErrors(), 500, 150, true, false);
			} else if ("signals".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				columnsToShow.add("structureRef");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_SIGNAL, null,
						columnsToShow, ((Definitions) el).getSignals(), 500, 150, true, false);
			} else if ("escalations".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				columnsToShow.add("escalationCode");
				columnsToShow.add("structureRef");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_ESCALATION, null,
						columnsToShow, ((Definitions) el).getEscalations(), 500, 150, true, false);
			} else if ("interfaces".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_INTERFACE, null,
						columnsToShow, ((Definitions) el).getInterfaces(), 350, 150, true, false);
			} else if ("eventDefinitions".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("type");
				columnsToShow.add("references");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_EVENT_DEFINITION, null,
						columnsToShow, ((Definitions) el).getEventDefinitions(""), 350, 150, true, false);
			} else if ("partners".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				columnsToShow.add("type");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_PARTNER, null,
						columnsToShow, ((Definitions) el).getPartners(), 350, 150, true, false);
			} else if ("dataStores".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				columnsToShow.add("isUnlimited");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_DATASTORE, null,
						columnsToShow, ((Definitions) el).getDataStores(), 350, 150, true, false);
			} else if ("categories".equals(type)) {
				List<String> columnsToShow = new ArrayList<String>();
				columnsToShow.add("id");
				columnsToShow.add("name");
				return new TablePanel(panelContainer, ((Definitions) el).getRootElements(), new BPMNTableGenerator(), RootElements.TYPE_CATEGORY, null,
						columnsToShow, ((Definitions) el).getCategories(), 350, 150, true, false);
			} else {
				return new DefinitionsPanel(panelContainer, (Definitions) el);
			}
		} else if (el instanceof Import) {
			return new ImportPanel(panelContainer, (Import) el);
		} else if (el instanceof GlobalTask) {
			return new GlobalTaskPanel(panelContainer, (GlobalTask) el);
		} else if (el instanceof ItemDefinition) {
			return new ItemDefinitionPanel(panelContainer, (ItemDefinition) el);
		} else if (el instanceof Message) {
			return new MessagePanel(panelContainer, (Message) el);
		} else if (el instanceof BPMNError) {
			return new ErrorPanel(panelContainer, (BPMNError) el);
		} else if (el instanceof Signal) {
			return new SignalPanel(panelContainer, (Signal) el);
		} else if (el instanceof Escalation) {
			return new EscalationPanel(panelContainer, (Escalation) el);
		} else if (el instanceof Interface) {
			return new InterfacePanel(panelContainer, (Interface) el);
		} else if (el instanceof Operation) {
			return new OperationPanel(panelContainer, (Operation) el);
		} else if (el instanceof PartnerEntity || el instanceof PartnerRole) {
			return new PartnerPanel(panelContainer, (BaseElement) el);
		} else if (el instanceof Resource) {
			return new ResourcePanel(panelContainer, (Resource) el);
		} else if (el instanceof ResourceParameterBindings) {
			boolean hasToolbar = true;
			if (BPMNModelUtils.getDefinitions((XMLElement) el).getResource(type).getResourceParameters().isEmpty()) {
				hasToolbar = false;
			}
			List<String> columnsToShow = new ArrayList<String>();
			columnsToShow.add("parameterRef");
			columnsToShow.add("value");
			return new TablePanel(panelContainer, (ResourceParameterBindings) el, new BPMNTableGenerator(), type, "resourceParameterBindings", columnsToShow,
					((ResourceParameterBindings) el).getXMLElements(), 450, 150, hasToolbar, false);
		} else if (el instanceof ResourceParameterBinding) {
			return new ResourceParameterBindingPanel(panelContainer, (ResourceParameterBinding) el,
					BPMNModelUtils.getDefinitions((XMLElement) el).getResource(type));
		} else if (el instanceof ResourceParameter) {
			return new ResourceParameterPanel(panelContainer, (ResourceParameter) el);
		} else if (el instanceof Category) {
			return new CategoryPanel(panelContainer, (Category) el);
		} else if (el instanceof XMLAttribute) {
			return new XMLTextPanel(panelContainer, (XMLElement) el);
		} else if (el instanceof Map.Entry<?, ?>) {
			return new NamespacePanel(panelContainer, ((BPMNFileTab) ASAF.getSelectedFileTab()).getBpmnModel(), (Map.Entry<?, ?>) el);
		} else if (el instanceof CategoryValue) {
			if ("selectFlowElements".equals(type)) {
				return new FlowElementsPanel(panelContainer, (CategoryValue) el);
			} else {
				return new CategoryValuePanel(panelContainer, (CategoryValue) el);
			}
		} else if (el instanceof XMLExtensionElement) {
			return new ExtensionElementPanel(panelContainer, (XMLExtensionElement) el);
		} else {

		}
		return null;
	}
}
