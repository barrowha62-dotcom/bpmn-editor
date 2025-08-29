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
package org.yaoqiang.bpmn.editor.views.properties;

import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import org.w3c.dom.Element;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.bpmn.graph.view.BPMNGraph;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLComplexChoiceElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.bpmn.BPMNModelConstants;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Association;
import org.yaoqiang.model.bpmn.elements.collaboration.MessageFlow;
import org.yaoqiang.model.bpmn.elements.core.common.Expression;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.Documentation;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.events.BoundaryEvent;
import org.yaoqiang.model.bpmn.elements.process.Lane;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.CallActivity;
import org.yaoqiang.model.bpmn.elements.process.data.DataObject;
import org.yaoqiang.model.bpmn.elements.process.data.DataObjectReference;

import com.l2fprod.common.propertysheet.DefaultProperty;
import com.l2fprod.common.propertysheet.Property;
import com.l2fprod.common.propertysheet.PropertyEditorRegistry;
import com.l2fprod.common.propertysheet.PropertySheet;
import com.l2fprod.common.propertysheet.PropertySheetPanel;
import com.l2fprod.common.propertysheet.ReadOnlyProperty;
import com.mxgraph.model.mxCell;

/**
 * PropertySheetPage
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class PropertySheetPage extends JPanel {

	private static final long serialVersionUID = -8498537534113954358L;

	private PropertySheetPanel sheet;

	private Graph graph;

	private XMLElement element;

	private boolean ignoreChange = false;

	private PropertyChangeListener listener = new PropertyChangeListener() {
		public void propertyChange(PropertyChangeEvent evt) {
			if (ignoreChange) {
				return;
			}
			sheet.removePropertySheetChangeListener(listener);
			Property prop = (Property) evt.getSource();
			if ("id".equals(prop.getName()) && prop instanceof XMLElementProperty) {
				if (!setIdProperty((BaseElement) ((XMLElementProperty) prop).getXMLElement().getParent(), prop.getValue().toString())) {
					// showProperties();
					sheet.addPropertySheetChangeListener(listener);
					return;
				}
			} else if ("isCollection".equals(prop.getName()) && prop instanceof XMLElementProperty) {
				XMLElement el = ((XMLElementProperty) prop).getXMLElement().getParent();
				if (el instanceof ItemDefinition) {
					setIgnoreChange(true);
					setIsCollectionProperty((Boolean) prop.getValue(), ((ItemDefinition) el).getId());
					setIgnoreChange(false);
				}
			} else if ("name".equals(prop.getName()) && prop.getCategory().startsWith("BPMNDiagram")) {
				mxCell root = (mxCell) graph.getDefaultParent();
				((Element) root.getValue()).setAttribute("name", (String) prop.getValue());
				((BPMNFileTab) ASAF.getSelectedFileTab()).setDiagramName((String) prop.getValue());
			}
			prop.writeToObject(element);
			BPMNFileTab fileTab = (BPMNFileTab) ASAF.getSelectedFileTab();
			setIgnoreChange(true);
			fileTab.setModified(true);
			fileTab.getGraph().refresh();
			Object element = graph.getModel().getValue(graph.getSelectionCell());
			fileTab.refreshDiagramTree(element);
			try {
				fileTab.refreshSourcePane();
			} catch (IOException e) {
				e.printStackTrace();
			}
			setIgnoreChange(false);
			// showProperties();
			sheet.addPropertySheetChangeListener(listener);
		}

	};

	private void setIsCollectionProperty(Boolean isCollectionNew, String id) {
		for (XMLElement o : BPMNModelUtils.getAllDataObjects(BPMNModelUtils.getDefinitions(element), id)) {
			BaseElement data = (BaseElement) o;
			boolean isColOld = Boolean.parseBoolean(data.get("isCollection").toValue());
			data.set("isCollection", isCollectionNew.toString());
			boolean isColNew = Boolean.parseBoolean(data.get("isCollection").toValue());
			if (isColOld != isColNew) {
				String style = " ";
				if (isColNew) {
					style = "/org/yaoqiang/graph/images/marker_multiple.png";
				}
				String dataId = data.getId();
				if (data instanceof DataObject) {
					for (DataObjectReference dataObjectRef : ((FlowElements) data.getParent()).getDataObjectRefs(dataId)) {
						mxCell cell = (mxCell) graph.getModel().getCell(dataObjectRef.getId());
						graph.setCellStyles("loopImage", style, new Object[] { cell });
					}
				} else {
					mxCell cell = (mxCell) graph.getModel().getCell(dataId);
					graph.setCellStyles("loopImage", style, new Object[] { cell });
				}
			}
		}
	}

	private boolean setIdProperty(BaseElement element, String newId) {
		boolean idexist = false;
		String oldId = element.getId();

		boolean idvalid = newId.length() == 0 ? false : newId.indexOf(" ") == -1;
		if (idvalid) {
			try {
				Integer.parseInt(newId.substring(0, 1));
				idvalid = false;
			} catch (NumberFormatException e) {
				idvalid = true && idvalid;
			}
		}
		if (!idvalid) {
			JOptionPane.showMessageDialog(null, "Invalid id value", ResourceMap.getString("warning.Dialog.title"), JOptionPane.WARNING_MESSAGE);
			return false;
		}

		if (element instanceof Activity && ((Activity) element).getIoSpecification() != null) {
			JOptionPane.showMessageDialog(null, ResourceMap.getString("warningActivityIdCannotBeChanged.text"), ResourceMap.getString("warning.Dialog.title"),
					JOptionPane.WARNING_MESSAGE);
			return false;
		}

		if (element instanceof Definitions) {
			Definitions definitions = (Definitions) element;
			definitions.getNamespaces().remove(definitions.getTargetNamespace());
			definitions.setId(newId);
			definitions.setTargetNamespace(BPMNModelConstants.BPMN_TARGET_MODEL_NS + newId);
			definitions.getNamespaces().put(definitions.getTargetNamespace(), "tns");
			return true;
		}

		BPMNGraph graph = ((BPMNFileTab) ASAF.getSelectedFileTab()).getGraph();
		mxCell cell = (mxCell) graph.getModel().getCell(oldId);
		if (!oldId.equals(newId) && cell != null && graph.getModel().getCell(newId) == null) {
			if (cell.getValue() instanceof CallActivity) {
				if (((CallActivity) cell.getValue()).getCalledElement().equals(newId)) {
					idexist = true;
				}
			}
			if (!idexist) {
				if (graph.getModel().isSequenceFlow(cell)) {
					SequenceFlow sf = (SequenceFlow) cell.getValue();
					sf.getTargetFlowNode().removeIncoming(oldId);
					sf.getTargetFlowNode().addIncoming(newId);
					sf.getSourceFlowNode().removeOutgoing(oldId);
					sf.getSourceFlowNode().addOutgoing(newId);
				}
				Object[] edges = graph.getEdges(cell);
				if (edges.length > 0) {
					for (Object edge : graph.getIncomingEdges(cell)) {
						if (graph.getModel().isSequenceFlow(edge)) {
							SequenceFlow sf = (SequenceFlow) ((mxCell) edge).getValue();
							sf.setTargetRef(newId);
						} else if (graph.getModel().isAssociation(edge)) {
							Association ass = (Association) ((mxCell) edge).getValue();
							ass.setTargetRef(newId);
						} else if (graph.getModel().isMessageFlow(edge)) {
							MessageFlow mf = (MessageFlow) ((mxCell) edge).getValue();
							mf.setTargetRef(newId);
						}
					}
					for (Object edge : graph.getOutgoingEdges(cell)) {
						if (graph.getModel().isSequenceFlow(edge)) {
							SequenceFlow sf = (SequenceFlow) ((mxCell) edge).getValue();
							sf.setSourceRef(newId);
						} else if (graph.getModel().isAssociation(edge)) {
							Association ass = (Association) ((mxCell) edge).getValue();
							ass.setSourceRef(newId);
						} else if (graph.getModel().isMessageFlow(edge)) {
							MessageFlow mf = (MessageFlow) ((mxCell) edge).getValue();
							mf.setSourceRef(newId);
						}
					}
				}

				for (Object event : graph.getAttechedEvents(cell)) {
					BoundaryEvent be = (BoundaryEvent) ((mxCell) event).getValue();
					if (be != null) {
						be.setAttachedToRef(newId);
					}
				}

				if (graph.getModel().isLane(cell.getParent())) {
					Lane lane = (Lane) cell.getParent().getValue();
					lane.removeFlowNodeRef(oldId);
					lane.addFlowNodeRef(newId);
				}

				graph.getModel().getCells().remove(oldId);
				cell.setId(newId);
				graph.getModel().getCells().put(newId, cell);
			}
		} else if (graph.getModel().getCell(newId) != null && !oldId.equals(newId)) {
			idexist = true;
		}

		if (idexist) {
			JOptionPane.showMessageDialog(null, ResourceMap.getString("warningElementWithTheSameIdAlreadyExists.text"),
					ResourceMap.getString("warningConflict.Dialog.title"), JOptionPane.WARNING_MESSAGE);
			return false;
		}

		return true;
	}

	public void showProperties() {
		initProperties();
		setPropertyValues();
	}

	public void showProperties(Graph graph, XMLElement element) {
		this.graph = graph;
		this.element = element;
		initProperties();
		setPropertyValues();
	}

	public void clearProperties() {
		sheet.setProperties(new Property[0]);
	}

	public void initProperties() {
		List<Property> properties = new ArrayList<Property>();
		properties.addAll(addProperties(null, null, element));
		sheet.setProperties(properties.toArray(new Property[properties.size()]));
	}

	public List<Property> addProperties(DefaultProperty parent, String category, XMLElement el) {
		List<Property> properties = new ArrayList<Property>();
		if (el.isEmpty() || el.toName().equals("xsi:schemaLocation") || el.toName().equals("imports") || el.toName().equals("BPMNDiagrams")
				|| el.toName().equals("incoming") || el.toName().equals("outgoing") || el.toName().startsWith("xmlns")) {
			return properties;
		}
		if (el instanceof XMLAttribute || el instanceof XMLTextElement || el instanceof Expression || el instanceof Documentation) {
			DefaultProperty property = new XMLElementProperty(el, category, (PropertyEditorRegistry) sheet.getEditorFactory(), false);
			if (parent != null) {
				parent.addSubProperty(property);
			} else {
				properties.add(property);
			}
		} else if (el instanceof XMLComplexElement || el instanceof XMLCollectionElement) {
			String name = el.toName();
			if (el instanceof XMLCollectionElement) {
				name += " (" + ((XMLCollectionElement) el).size() + ")";
			} else if (el instanceof XMLComplexElement) {
				XMLElement id = ((XMLComplexElement) el).get("id");
				if (id != null && !id.isEmpty()) {
					name += " - " + id.toValue();
				}
			}
			DefaultProperty property = new ReadOnlyProperty(name, name, category);
			if (parent != null) {
				parent.addSubProperty(property);
			} else if (category != null) {
				properties.add(property);
			}
			if (category != null) {
				parent = property;
			}
			category = el.getClass().getSimpleName() + " - " + el.toString();
			if (el instanceof XMLComplexElement) {
				for (XMLElement child : ((XMLComplexElement) el).getXMLAttributes()) {
					properties.addAll(addProperties(parent, category, child));
				}
				for (XMLElement child : ((XMLComplexElement) el).getXMLElements()) {
					properties.addAll(addProperties(parent, category, child));
				}
			} else if (el instanceof XMLCollectionElement) {
				for (XMLElement child : ((XMLCollectionElement) el).toElements()) {
					properties.addAll(addProperties(parent, category, child));
				}
			}
		} else if (el instanceof XMLComplexChoiceElement) {
			properties.addAll(addProperties(parent, category, ((XMLComplexChoiceElement) el).getChoosen()));
		}
		return properties;
	}

	private void setPropertyValues() {
		Property[] properties = sheet.getProperties();
		for (int i = 0, c = properties.length; i < c; i++) {
			try {
				if ("diagramName".equals(properties[i].getName())) {
					properties[i].setValue(((BPMNFileTab) ASAF.getSelectedFileTab()).getDiagramName());
				} else {
					properties[i].readFromObject(element);
				}
			} catch (Exception e) {
			}
		}
	}

	public boolean isIgnoreChange() {
		return ignoreChange;
	}

	public void setIgnoreChange(boolean ignoreChange) {
		this.ignoreChange = ignoreChange;
	}

	public PropertySheetPage() {
		setLayout(new BorderLayout());
		sheet = new PropertySheetPanel();
		sheet.setMode(PropertySheet.VIEW_AS_CATEGORIES);
		sheet.setToolBarVisible(false);
		sheet.setDescriptionVisible(false);

		sheet.addPropertySheetChangeListener(listener);

		add(sheet);
	}

}
