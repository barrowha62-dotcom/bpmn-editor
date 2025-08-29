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

import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.table.TableColumn;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.SystemInfo;
import org.yaoqiang.asaf.panel.Dialog;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.asaf.panel.TableGenerator;
import org.yaoqiang.asaf.panel.TablePanel;
import org.yaoqiang.bpmn.editor.panels.bpmn.ResourceRolePanel;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.util.GraphUtils;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.XMLFactoryElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.BPMNModelConstants;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Category;
import org.yaoqiang.model.bpmn.elements.artifacts.CategoryValue;
import org.yaoqiang.model.bpmn.elements.artifacts.Group;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElement;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerEntity;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerRole;
import org.yaoqiang.model.bpmn.elements.core.common.ResourceParameter;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.Documentation;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.events.CatchEvent;
import org.yaoqiang.model.bpmn.elements.events.Event;
import org.yaoqiang.model.bpmn.elements.events.EventDefinition;
import org.yaoqiang.model.bpmn.elements.events.EventDefinitions;
import org.yaoqiang.model.bpmn.elements.events.ThrowEvent;
import org.yaoqiang.model.bpmn.elements.gateways.EventBasedGateway;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceParameterBinding;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceRole;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataInputAssociations;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputAssociations;
import org.yaoqiang.model.bpmn.elements.process.data.DataStore;
import org.yaoqiang.model.bpmn.elements.process.data.DataStoreReference;
import org.yaoqiang.model.bpmn.elements.process.data.InputOutputSpecification;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;
import org.yaoqiang.model.bpmn.elements.process.data.Property;
import org.yaoqiang.model.elements.Import;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.wsdl.elements.Binding;
import org.yaoqiang.model.wsdl.elements.BindingFault;
import org.yaoqiang.model.wsdl.elements.Operation;
import org.yaoqiang.model.wsdl.elements.Part;
import org.yaoqiang.model.wsdl.elements.Port;
import org.yaoqiang.model.wsdl.elements.http.MimeContent;
import org.yaoqiang.model.wsdl.elements.soap.Header;

import com.mxgraph.model.mxCell;

public class BPMNTableGenerator implements TableGenerator {

	private TablePanel sourcePanel;

	private PanelContainer panelContainer;

	private Object owner;

	private String type;

	private boolean hasToolbar = true;

	private boolean readonly = false;

	private JPopupMenu popup;

	private LinkedHashMap<String, String> choiceMap = new LinkedHashMap<String, String>();

	@Override
	public void setPanelContainer(PanelContainer pc) {
		this.panelContainer = pc;
	}

	@Override
	public void setSourcePanel(TablePanel sourcePanel) {
		this.sourcePanel = sourcePanel;
		this.panelContainer = sourcePanel.getPanelContainer();
		this.owner = sourcePanel.getOwner();
		this.type = sourcePanel.getTableType();
		this.popup = sourcePanel.getPopup();
		this.hasToolbar = sourcePanel.hasToolbar();
		this.readonly = sourcePanel.isReadonly();
	}

	@Override
	public void addTableListener() {
		sourcePanel.getTable().getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0, false), "edit");
		sourcePanel.getTable().getActionMap().put("edit", editElementAction);

		sourcePanel.getTable().getInputMap(JComponent.WHEN_FOCUSED)
				.put(KeyStroke.getKeyStroke(SystemInfo.isMacOS() ? KeyEvent.VK_BACK_SPACE : KeyEvent.VK_DELETE, 0, false), "delete");
		sourcePanel.getTable().getActionMap().put("delete", deleteElementAction);

		sourcePanel.getTable().addMouseListener(new MouseAdapter() {
			public void mouseClicked(MouseEvent me) {
				if (me.getClickCount() > 1) {
					editElementAction.actionPerformed(null);
				}
			}
		});
	}

	@Override
	public int getRowIndex(Object el) {
		int row = -1;
		for (int i = 0; i < sourcePanel.getTable().getRowCount(); i++) {
			Object toCompare = sourcePanel.getTable().getValueAt(i, 0);
			if (el == toCompare || toCompare instanceof Import && ((Import) toCompare).getLocation().equals(((Import) el).getLocation())
					|| toCompare instanceof XMLTextElement && ((XMLTextElement) toCompare).toValue().equals(((XMLTextElement) el).toValue())
					|| toCompare instanceof BaseElement && ((BaseElement) toCompare).getId().equals(((BaseElement) el).getId())
					|| toCompare instanceof Map.Entry<?, ?> && ((Map.Entry<?, ?>) toCompare).getKey().equals(((Map.Entry<?, ?>) el).getKey())) {
				row = i;
				break;
			}
		}
		return row;
	}

	@Override
	public void setColumnWidth(TableColumn column) {
		if (column.getHeaderValue().toString().equals(ResourceMap.getString("id.Column.title"))) {
			column.setMaxWidth(300);
			column.setPreferredWidth(100);
		} else if (column.getHeaderValue().toString().equals(ResourceMap.getString("type.Column.title"))) {
			column.setMaxWidth(200);
			column.setPreferredWidth(160);
		} else if (column.getHeaderValue().toString().equals(ResourceMap.getString("description.Column.title"))) {
			column.setMinWidth(300);
			column.setPreferredWidth(200);
		}
	}

	@Override
	public JToolBar createToolbar() {
		JToolBar toolbar = new JToolBar();
		toolbar.setFloatable(false);
		if (owner instanceof EventDefinitions || owner instanceof RootElements && type.equals(RootElements.TYPE_EVENT_DEFINITION)) {
			List<String> choices = new ArrayList<String>();
			choices.add(EventDefinitions.TYPE_CANCEL_EVENT_DEFINITION);
			choices.add(EventDefinitions.TYPE_COMPENSATE_EVENT_DEFINITION);
			choices.add(EventDefinitions.TYPE_CONDITIONAL_EVENT_DEFINITION);
			choices.add(EventDefinitions.TYPE_ERROR_EVENT_DEFINITION);
			choices.add(EventDefinitions.TYPE_ESCALATION_EVENT_DEFINITION);
			// choices.add(EventDefinitions.TYPE_LINK_EVENT_DEFINITION);
			choices.add(EventDefinitions.TYPE_MESSAGE_EVENT_DEFINITION);
			choices.add(EventDefinitions.TYPE_SIGNAL_EVENT_DEFINITION);
			choices.add(EventDefinitions.TYPE_TERMINATE_EVENT_DEFINITION);
			choices.add(EventDefinitions.TYPE_TIMER_EVENT_DEFINITION);
			toolbar.add(createToolbarPopupButton(choices));
		} else if (owner instanceof RootElements && type.equals(RootElements.TYPE_GLOBAL_TASK)) {
			List<String> choices = new ArrayList<String>();
			choices.add(RootElements.TYPE_GLOBAL_TASK);
			choices.add(RootElements.TYPE_GLOBAL_USER_TASK);
			choices.add(RootElements.TYPE_GLOBAL_SCRIPT_TASK);
			choices.add(RootElements.TYPE_GLOBAL_MANUAL_TASK);
			choices.add(RootElements.TYPE_GLOBAL_BUSINESS_RULE_TASK);
			toolbar.add(createToolbarPopupButton(choices));
		} else if (owner instanceof RootElements && type.equals(RootElements.TYPE_PARTNER)) {
			List<String> choices = new ArrayList<String>();
			choices.add(RootElements.TYPE_PARTNER_ENTITY);
			choices.add(RootElements.TYPE_PARTNER_ROLE);
			toolbar.add(createToolbarPopupButton(choices));
		} else if (owner instanceof InputOutputSpecification) {
			List<String> choices = new ArrayList<String>();
			choices.add("dataInput");
			choices.add("dataOutput");
			toolbar.add(createToolbarPopupButton(choices));
		} else if (type != null && type.equals("dataAssociations") && !(owner instanceof Event)) {
			List<String> choices = new ArrayList<String>();
			choices.add("dataInputAssociation");
			choices.add("dataOutputAssociation");
			toolbar.add(createToolbarPopupButton(choices));
		} else {
			toolbar.add(createToolbarButton(newElementAction));
		}
		toolbar.add(createToolbarButton(editElementAction));
		toolbar.add(createToolbarButton(deleteElementAction));
		return toolbar;
	}

	private JButton createToolbarPopupButton(List<String> choices) {
		for (String choice : choices) {
			choiceMap.put(ResourceMap.getString(choice + ".Item.text"), choice);
			JMenuItem mi = popup.add(ResourceMap.getString(choice + ".Item.text"));
			mi.addActionListener(popupNewElementAction);
		}

		String actionName = (String) popupNewElementAction.getValue(Action.NAME);
		JButton b = new JButton(ResourceMap.getImageIcon("icons/new_file.gif"));
		b.setName(actionName);
		b.addActionListener(popupNewElementAction);
		b.setToolTipText(ResourceMap.getString(actionName + ".Action.text"));

		return b;
	}

	private JButton createToolbarButton(Action a) {
		String actionName = (String) a.getValue(Action.NAME);
		ImageIcon curIc = null;
		if ("new".equals(actionName)) {
			curIc = ResourceMap.getImageIcon("icons/new_file.gif");
		} else if ("edit".equals(actionName)) {
			curIc = ResourceMap.getImageIcon("icons/rename.gif");
		} else if ("delete".equals(actionName)) {
			curIc = ResourceMap.getImageIcon("icons/delete.gif");
		}
		JButton b = new JButton(curIc);

		b.setName(actionName);
		b.addActionListener(a);
		b.setToolTipText(ResourceMap.getString(actionName + ".Button.text"));
		return b;
	}

	private Action editElementAction = new AbstractAction("edit") {
		private static final long serialVersionUID = 1L;

		public void actionPerformed(ActionEvent ae) {
			Object editElement = sourcePanel.getSelectedObject();
			if (editElement != null) {
				if (hasToolbar) {
					boolean openfile = false;
					String filepath = "";
					if (editElement instanceof Documentation) {
						String format = ((Documentation) editElement).getTextFormat();
						if (format.length() != 0 && !format.equals("text/plain")) {
							filepath = XMLModelUtils.getAbsoluteFilePath(ASAF.getSelectedFileTab().getFile().getParent(),
									((Documentation) editElement).toValue());
							if (new File(filepath).exists()) {
								openfile = true;
							}
						}
					}

					if (openfile && Desktop.isDesktopSupported()) {
						try {
							Desktop.getDesktop().open(new File(filepath));
						} catch (Exception e) {
							BPMNEditorDialog.createDialog().show(sourcePanel, editElement, type);
						}
					} else {
						BPMNEditorDialog.createDialog().show(sourcePanel, editElement, type);
					}
				} else {
					if ("predefinedProp".equals(type)) {
						BPMNEditorDialog.createDialog().show(sourcePanel, editElement, type);
					} else if ("bindingFault".equals(type)) {
						BPMNEditorDialog.createDialog().show(sourcePanel, editElement, type);
					}
				}
			}
		}
	};

	private Action deleteElementAction = new AbstractAction("delete") {

		private static final long serialVersionUID = -3846460537541388360L;

		public void actionPerformed(ActionEvent ae) {
			Object selectElement = sourcePanel.getSelectedObject();

			BPMNGraph graph = ((BPMNFileTab) ASAF.getSelectedFileTab()).getGraph();
			if (selectElement != null && selectElement instanceof XMLComplexElement && hasToolbar) {
				XMLComplexElement deleteElement = (XMLComplexElement) selectElement;
				String item = "";
				if (deleteElement instanceof Import) {
					item = deleteElement.get("location").toValue();
				} else if (deleteElement instanceof Header) {
					item = deleteElement.get("message").toValue() + "/" + deleteElement.get("part").toValue();
				} else {
					if (deleteElement.get("id") != null) {
						item = deleteElement.get("id").toValue();
					} else if (deleteElement.get("name") != null) {
						item = deleteElement.get("name").toValue();
					}

					if (deleteElement instanceof DataAssociation && graph != null && graph.getModel().getCells().containsKey(item)) {
						JOptionPane.showMessageDialog(null, "Cannot delete Item '" + item + "'", ResourceMap.getString("warning.Dialog.title"),
								JOptionPane.WARNING_MESSAGE);
						return;
					}
				}
				int option = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete Item '" + item + "'?", "Confirm Item Delete",
						JOptionPane.YES_NO_OPTION);
				if (option == JOptionPane.YES_OPTION) {
					XMLCollectionElement parent = (XMLCollectionElement) deleteElement.getParent();
					if (deleteElement instanceof EventDefinition && parent.getParent() instanceof Event) {
						((Event) parent.getParent()).removeEventDefinition(item);
					} else if (deleteElement instanceof Import) {
						graph.getBpmnModel().removeImportedElement((Import) deleteElement);
						parent.remove(deleteElement.get("location").toValue());
					} else if (deleteElement instanceof Header) {
						parent.removeCollectionElement(deleteElement);
					} else if (deleteElement instanceof DataObject) {
						parent.remove(item);
						BPMNModelUtils.removeEmptyProcess(graph.getBpmnModel(), deleteElement);
					} else {
						parent.remove(item);
						if (deleteElement instanceof DataInput) {
							if (parent.getParent() instanceof InputOutputSpecification) {
								((InputOutputSpecification) parent.getParent()).removeDataInputRef(item);
							} else {
								((ThrowEvent) parent.getParent()).removeDataInputRef(item);
							}
						} else if (deleteElement instanceof DataOutput) {
							if (parent.getParent() instanceof InputOutputSpecification) {
								((InputOutputSpecification) parent.getParent()).removeDataOutputRef(item);
							} else {
								((CatchEvent) parent.getParent()).removeDataOutputRef(item);
							}
						}
					}

					int row = getRowIndex(deleteElement);
					if (row != -1) {
						sourcePanel.removeRow(row);
						if (deleteElement instanceof Category) {
							Category category = (Category) deleteElement;
							for (mxCell group : GraphUtils.getAllGroups(graph)) {
								Group groupElement = (Group) group.getValue();
								String categoryValueId = groupElement.getCategoryValueRef();
								if (BPMNModelUtils.getAllCategoryValueIds(category).contains(categoryValueId)) {
									groupElement.setCategoryValueRef("");
								}
							}
							for (XMLElement catValue : category.getCategoryValueList()) {
								CategoryValue categoryValue = (CategoryValue) catValue;
								String categoryValueId = categoryValue.getId();
								for (XMLElement el : categoryValue.getCategorizedFlowElements()) {
									((FlowElement) el).removeCategoryValueRef(categoryValueId);
								}
							}
						} else if (deleteElement instanceof CategoryValue) {
							CategoryValue categoryValue = (CategoryValue) deleteElement;
							String categoryValueId = categoryValue.getId();
							for (mxCell group : GraphUtils.getAllGroups(graph)) {
								Group groupElement = (Group) group.getValue();
								if (categoryValueId.equals(groupElement.getCategoryValueRef())) {
									groupElement.setCategoryValueRef("");
								}
							}
							for (XMLElement el : categoryValue.getCategorizedFlowElements()) {
								((FlowElement) el).removeCategoryValueRef(categoryValueId);
							}
						} else if (deleteElement instanceof DataStore) {
							DataStore dataStore = (DataStore) deleteElement;
							String dataStoreId = dataStore.getId();
							for (XMLElement dsRef : BPMNModelUtils.getAllDataStoreRefs(graph.getBpmnModel())) {
								DataStoreReference dataStoreRef = (DataStoreReference) dsRef;
								if (dataStoreId.equals(dataStoreRef.getDataStoreRef())) {
									dataStoreRef.setDataStoreRef("");
								}
							}
						} else if (deleteElement instanceof DataObject) {
							DataObject dataObject = (DataObject) deleteElement;
							String dataObjectId = dataObject.getId();
							for (DataObjectReference dataObjectRef : dataObject.getParent().getDataObjectRefs(dataObjectId)) {
								dataObjectRef.setDataObjectRef("");
								dataObjectRef.setDataState("");
							}
						} else if (deleteElement instanceof ResourceParameterBinding) {
							if (parent.size() == 0) {
								ResourceRolePanel panel = (ResourceRolePanel) sourcePanel.getParent().getParent();
								panel.getResourceRefPanel().setEnabled(true);
							}
						} else if (deleteElement instanceof EventDefinition) {
							for (XMLElement el : BPMNModelUtils.getAllEvents(deleteElement)) {
								((Event) el).removeEventDefinition(deleteElement.get("id").toValue());
							}
						}
						if (graph != null) {
							graph.refresh();
						}
						ASAF.getSelectedFileTab().setModified(true);
					}
				}
			} else if (selectElement instanceof FlowElement && !(selectElement instanceof SequenceFlow) && !readonly) {
				FlowElement deleteElement = (FlowElement) selectElement;
				int option = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete Item '" + deleteElement.getId() + "'?", "Confirm Item Delete",
						JOptionPane.YES_NO_OPTION);
				if (option == JOptionPane.YES_OPTION) {
					sourcePanel.removeRow(getRowIndex(deleteElement));
				}
			} else if (selectElement instanceof XMLTextElement && !readonly) {
				XMLTextElement deleteElement = (XMLTextElement) selectElement;
				int option = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete Item '" + deleteElement.toValue() + "'?",
						"Confirm Item Delete", JOptionPane.YES_NO_OPTION);
				if (option == JOptionPane.YES_OPTION) {
					XMLCollectionElement parent = (XMLCollectionElement) deleteElement.getParent();
					parent.remove(deleteElement.toValue());
					sourcePanel.removeRow(getRowIndex(deleteElement));
				}
			} else if (selectElement instanceof XMLExtensionElement && !readonly) {
				XMLExtensionElement deleteElement = (XMLExtensionElement) selectElement;
				String item = deleteElement.getAttribute("id") == null
						? deleteElement.getAttribute("name") == null ? deleteElement.toValue() : deleteElement.getAttribute("name").toValue()
						: deleteElement.getAttribute("id").toValue();
				int option = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete Item '" + item + "'?", "Confirm Item Delete",
						JOptionPane.YES_NO_OPTION);
				if (option == JOptionPane.YES_OPTION) {
					XMLExtensionElement parent = (XMLExtensionElement) deleteElement.getParent();
					parent.removeChildElement(deleteElement);
					sourcePanel.removeRow(getRowIndex(deleteElement));
				}
			} else if ((selectElement instanceof SequenceFlow || selectElement instanceof Property) && !readonly) {
				String item = null;
				if (selectElement instanceof Property) {
					item = "Property '" + ((Property) selectElement).getName();
				} else if (selectElement instanceof SequenceFlow) {
					item = "Expression '" + ((SequenceFlow) selectElement).getConditionExpression().toValue();
				}
				int option = JOptionPane.showConfirmDialog(null, "Are you sure you want to reset the value of " + item + "' ?", "Confirm Item Delete",
						JOptionPane.YES_NO_OPTION);
				if (option == JOptionPane.YES_OPTION) {
					BaseElement resetElement = (BaseElement) selectElement;
					String value = "";
					if (resetElement instanceof Property) {
						String type = ((Property) resetElement).getItemSubjectRef();
						if ("xsd:string".equals(type)) {
							value = "";
						} else if ("xsd:boolean".equals(type)) {
							value = "true";
						} else if ("xsd:date".equals(type)) {
							value = ASAF.DF.format(new Date());
						} else {
							value = "0";
						}
					} else if (resetElement instanceof SequenceFlow) {
						value = "true";
					}
					resetElement.add(new XMLAttribute(resetElement, "yaoqiang:value", value));
					sourcePanel.addRow(resetElement, getRowIndex(resetElement));
					ASAF.getSelectedFileTab().setModified(true);
				}
			} else if (selectElement instanceof Map.Entry<?, ?> && !readonly) {
				Map.Entry<?, ?> deleteElement = (Map.Entry<?, ?>) selectElement;
				if (deleteElement.getKey().toString().startsWith(BPMNModelConstants.BPMN_TARGET_MODEL_NS)
						|| BPMNModelConstants.READONLY_ELEMENT.contains(deleteElement.getKey())) {
					JOptionPane.showMessageDialog(null, "Cannot delete Item '" + deleteElement.getValue() + "'", ResourceMap.getString("warning.Dialog.title"),
							JOptionPane.WARNING_MESSAGE);
					return;
				}
				int option = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete Item '" + deleteElement.getValue() + "'?",
						"Confirm Item Delete", JOptionPane.YES_NO_OPTION);
				if (option == JOptionPane.YES_OPTION) {
					graph.getBpmnModel().removeNamespace(deleteElement.getKey().toString());
					sourcePanel.removeRow(getRowIndex(deleteElement));
					ASAF.getSelectedFileTab().setModified(true);
				}
			}
		}
	};

	private Action newElementAction = new AbstractAction("new") {
		private static final long serialVersionUID = 1L;

		public void actionPerformed(ActionEvent ae) {
			Dialog parent = panelContainer.getParentDialog();
			if (parent.getParentPanel() != null) {
				panelContainer.setModified(true);
			}
			if (type != null && owner instanceof Definitions) {
				if (type.equals("namespace")) {
					Map.Entry<?, ?> entry = new AbstractMap.SimpleEntry<String, String>("", "");
					BPMNEditorDialog.createDialog().show(sourcePanel, entry, "");
				}
			} else if (type != null && owner instanceof Event) {
				XMLElement newElement = ((XMLCollectionElement) ((Event) owner).get(type)).generateNewElement();
				BPMNEditorDialog.createDialog().show(sourcePanel, newElement, type);
			} else if (owner instanceof XMLExtensionElement && type != null && type.equals("extensionElement")) {
				XMLExtensionElement newElement = ((XMLExtensionElement) owner).generateNewExtensionElement();
				((XMLExtensionElement) owner).addChildElement(newElement);
				Dialog dialog = BPMNEditorDialog.createDialog().show(sourcePanel, newElement, type);
				if (!dialog.getPanelContainer().isModified()) {
					((XMLExtensionElement) owner).removeChildElement(newElement);
				}
			} else if (type != null && owner instanceof XMLExtensionElement) {
				XMLExtensionElement newElement = new XMLExtensionElement((XMLElement) owner, type);
				BPMNEditorDialog.createDialog().show(sourcePanel, newElement, type);
			} else {
				if (type != null && owner instanceof XMLFactoryElement) {
					((XMLFactoryElement) owner).setType(type);
				}
				XMLElement newElement = ((XMLCollectionElement) owner).generateNewElement();
				BPMNEditorDialog.createDialog().show(sourcePanel, newElement, type);
			}
		}
	};

	private Action popupNewElementAction = new AbstractAction("new") {
		private static final long serialVersionUID = -1742285672879597809L;

		public void actionPerformed(ActionEvent ae) {
			if (ae.getSource() instanceof JButton) {
				JButton btn = (JButton) ae.getSource();
				popup.show(btn.getParent(), btn.getX(), btn.getY() + btn.getHeight());
			} else {
				JMenuItem selected = (JMenuItem) ae.getSource();
				String sel = selected.getText();
				String type = choiceMap.get(sel);
				XMLElement newElement = null;
				if (owner instanceof XMLFactoryElement) {
					((XMLFactoryElement) owner).setType(type);
					newElement = ((XMLCollectionElement) owner).generateNewElement();
				} else if (owner instanceof InputOutputSpecification) {
					if (type.equals("dataInput")) {
						newElement = ((InputOutputSpecification) owner).getDataInputs().generateNewElement();
					} else {
						newElement = ((InputOutputSpecification) owner).getDataOutputs().generateNewElement();
					}
				} else if (type.equals("dataInputAssociation")) {
					newElement = ((DataInputAssociations) ((XMLComplexElement) owner).get("dataInputAssociations")).generateNewElement();
				} else if (type.equals("dataOutputAssociation")) {
					newElement = ((DataOutputAssociations) ((XMLComplexElement) owner).get("dataOutputAssociations")).generateNewElement();
				} else if (owner instanceof XMLExtensionElement) {
					newElement = new XMLExtensionElement((XMLElement) owner, type);
				}
				BPMNEditorDialog.createDialog().show(sourcePanel, newElement, type);
			}
		}
	};

	@Override
	public Vector<Object> createRow(Object owner, Object elem, List<String> columns) {
		Vector<Object> v = new Vector<Object>();
		if (elem instanceof XMLComplexElement) {
			XMLComplexElement cmel = (XMLComplexElement) elem;
			for (String elName : columns) {
				XMLElement el = cmel.get(elName);
				if (el != null) {
					if (elName.equals("sourceRef")) {
						if (cmel instanceof DataAssociation) {
							String sourceRef = "";
							for (XMLElement s : ((XMLTextElements) el).getXMLElements()) {
								if (sourceRef.length() == 0) {
									sourceRef += s.toValue();
								} else {
									sourceRef += ";" + s.toValue();
								}
							}
							v.add(sourceRef);
						}
					} else if (elName.equals("parameterRef")) {
						if (cmel instanceof ResourceParameterBinding) {
							ResourceParameter p = BPMNModelUtils.getResourceParameter(BPMNModelUtils.getDefinitions(cmel), el.toValue());
							if (p == null || p.getName().length() == 0) {
								v.add(new XMLElementView(el, XMLElementView.TOVALUE));
							} else {
								v.add(p.getName());
							}
						}
					} else if (elName.equals("name") && "predefinedProp".equals(type)) {
						if (cmel instanceof SequenceFlow) {
							v.add(((SequenceFlow) cmel).getConditionExpression().toValue());
						} else {
							v.add(new XMLElementView(el, XMLElementView.TOVALUE));
						}
					} else if (elName.equals("name") && "bindingFault".equals(type)) {
						if (cmel instanceof BindingFault) {
							v.add(((BindingFault) cmel).getFault().getName());
						}
					} else if (elName.equals("input") || elName.equals("output")) {
						if (cmel instanceof Operation) {
							v.add(new XMLElementView(((XMLComplexElement) el).get("message"), XMLElementView.TOVALUE));
						}
					} else if (elName.equals("address")) {
						if (cmel instanceof Port) {
							v.add(((Port) cmel).getAddress());
						}
					} else {
						v.add(new XMLElementView(el, XMLElementView.TOVALUE));
					}
				} else if (elName.length() == 0) {
					if (owner instanceof CategoryValue && elem instanceof FlowElement) {
						Panel targetPanel = panelContainer.getParentDialog().getParentPanel();
						v.add(new Boolean(((TablePanel) targetPanel).getAllElements().contains(elem)));
					}
				} else if (elName.equals("type")) {
					if ("predefinedProp".equals(type)) {
						if (cmel instanceof SequenceFlow) {
							v.add("Expr");
						} else if (cmel instanceof EventBasedGateway) {
							v.add("Path");
						} else if (cmel instanceof BoundaryEvent) {
							v.add("Event");
						} else if (cmel instanceof Property) {
							v.add("Prop");
						}
					} else if (cmel instanceof ResourceRole) {
						v.add(ResourceMap.getString(cmel.toName()));
					} else if (cmel instanceof Documentation) {
						v.add(((Documentation) cmel).getTextFormat());
					} else if (cmel instanceof EventDefinition || cmel instanceof PartnerRole || cmel instanceof PartnerEntity
							|| cmel instanceof ItemAwareElement || cmel instanceof DataAssociation) {
						v.add(ResourceMap.getString(cmel.toName() + ".Element.text"));
					} else {
						v.add(cmel.getClass().getSimpleName());
					}
				} else if (elName.equals("scope")) {
					if (cmel instanceof Property) {
						BaseElement parent = (BaseElement) cmel.getParent().getParent();
						String value = parent.get("name").toValue();
						if (value.length() == 0) {
							value = parent.getId();
						}
						v.add(ResourceMap.getString(parent.toName() + ".Element.text") + ": " + value);
					} else if (cmel instanceof SequenceFlow) {
						v.add("SequenceFlow");
					} else if (cmel instanceof EventBasedGateway) {
						v.add("EventGateway");
					} else if (cmel instanceof BoundaryEvent) {
						v.add("BoundaryEvent");
					}
				} else if (elName.equals("reference")) {
					if (cmel instanceof EventDefinition) {
						v.add(String.valueOf(!((XMLCollectionElement) cmel.getParent()).contains(((EventDefinition) cmel).getId())));
					}
				} else if (elName.equals("references")) {
					if (cmel instanceof EventDefinition) {
						v.add(String.valueOf(BPMNModelUtils.getEventDefinitionRefNumbers(cmel, ((EventDefinition) cmel).getId())));
					}
				} else if (elName.equals("resourceRef")) {
					if (cmel instanceof ResourceRole) {
						v.add(((ResourceRole) cmel).getResourceRef());
					}
				} else if (elName.equals("value")) {
					if (cmel instanceof ResourceParameterBinding) {
						v.add(((ResourceParameterBinding) cmel).getExpressionElement().toValue());
					} else {
						XMLElement valueEl = cmel.get("yaoqiang:value");
						if (valueEl == null) {
							String value = "";
							if (cmel instanceof Property) {
								String type = ((Property) cmel).getItemSubjectRef();
								if ("xsd:string".equals(type)) {
									value = "";
								} else if ("xsd:boolean".equals(type)) {
									value = "true";
								} else if ("xsd:date".equals(type)) {
									value = ASAF.DF.format(new Date());
								} else {
									value = "0";
								}
							} else if (cmel instanceof SequenceFlow) {
								value = "true";
							}
							cmel.add(new XMLAttribute(cmel, "yaoqiang:value", value));
							v.add(value);
						} else {
							v.add(valueEl.toValue());
						}

					}
				} else if (elName.equals("description")) {
					if (cmel instanceof Documentation) {
						if (((Documentation) cmel).getTextFormat().equals("text/plain")) {
							v.add(cmel.toValue());
						} else {
							v.add(cmel.toValue());
						}
					}
				} else if (elName.equals("operationName")) {
					if (cmel instanceof Operation) {
						v.add(new XMLElementView(cmel.get("name"), XMLElementView.TOVALUE));
					}
				} else if (elName.equals("bindingType")) {
					if (cmel instanceof Binding) {
						XMLElement binding = cmel.get("binding");
						if (binding != null) {
							v.add(ResourceMap.getString(binding.getPrefix() + ".Cell.text"));
						}
					}
				} else if (elName.equals("portType")) {
					if (cmel instanceof Binding) {
						v.add(new XMLElementView(cmel.get("type"), XMLElementView.TOVALUE));
					}
				} else if (elName.equals("endpointName")) {
					if (cmel instanceof Port) {
						v.add(new XMLElementView(cmel.get("name"), XMLElementView.TOVALUE));
					}
				} else if (elName.equals("partName")) {
					if (cmel instanceof Part) {
						v.add(new XMLElementView(cmel.get("name"), XMLElementView.TOVALUE));
					}
				} else if (elName.equals("use")) {
					if (cmel instanceof BindingFault) {
						v.add(((BindingFault) cmel).getFault().getUse());
					}
				} else if (elName.equals("mimeType")) {
					if (cmel instanceof MimeContent) {
						v.add(new XMLElementView(cmel.get("type"), XMLElementView.TOVALUE));
					}
				} else if (elName.equals("partElementOrType")) {
					if (cmel instanceof Part) {
						el = cmel.get("element");
						if (el == null || el.toValue().length() == 0) {
							el = cmel.get("type");
						}
						v.add(new XMLElementView(el, XMLElementView.TOVALUE));
					}
				}
			}
		} else if (elem instanceof XMLTextElement) {
			v.add(((XMLTextElement) elem).toValue());
		} else if (elem instanceof XMLExtensionElement && type != null && type.equals("extensionElement")) {
			XMLExtensionElement extEl = (XMLExtensionElement) elem;
			for (String elName : columns) {
				XMLElement el = extEl.getAttribute(elName);
				if (el != null) {
					v.add(new XMLElementView(el, XMLElementView.TOVALUE));
				} else if (elName.equals("type")) {
					v.add(new XMLElementView(extEl, XMLElementView.TONAME));
				}
			}
		} else if (elem instanceof XMLExtensionElement) {
			XMLExtensionElement extEl = (XMLExtensionElement) elem;
			for (String elName : columns) {
				XMLElement el = extEl.getAttribute(elName);
				if (el == null && !elName.equals("value")) {
					el = new XMLAttribute(extEl, elName);
					extEl.addAttribute((XMLAttribute) el);
				}
				if (el != null) {
					v.add(new XMLElementView(el, XMLElementView.TOVALUE));
				}
			}
		} else if (elem instanceof Map.Entry<?, ?>) {
			Map.Entry<?, ?> entry = (Map.Entry<?, ?>) elem;
			v.add(new XMLElementView(entry.getValue().toString()));
			v.add(new XMLElementView(entry.getKey().toString()));
		}
		v.add(0, elem);
		return v;
	}

}
