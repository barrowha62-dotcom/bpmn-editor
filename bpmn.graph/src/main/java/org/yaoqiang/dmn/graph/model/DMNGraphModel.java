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
package org.yaoqiang.dmn.graph.model;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.dmn.DMNModelConstants;
import org.yaoqiang.model.dmn.elements.Artifact;
import org.yaoqiang.model.dmn.elements.Artifacts;
import org.yaoqiang.model.dmn.elements.Association;
import org.yaoqiang.model.dmn.elements.BusinessKnowledgeModel;
import org.yaoqiang.model.dmn.elements.DMNElement;
import org.yaoqiang.model.dmn.elements.DRGElement;
import org.yaoqiang.model.dmn.elements.DRGElements;
import org.yaoqiang.model.dmn.elements.Decision;
import org.yaoqiang.model.dmn.elements.Definitions;
import org.yaoqiang.model.dmn.elements.InputData;
import org.yaoqiang.model.dmn.elements.KnowledgeSource;
import org.yaoqiang.model.dmn.elements.TextAnnotation;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxICell;

public class DMNGraphModel extends GraphModel {

	private static final long serialVersionUID = 25478924744686104L;

	protected Definitions dmnModel;

	public DMNGraphModel() {
		this("6.1");
	}

	public DMNGraphModel(String version) {
		super();
		setDmnModel(new Definitions(), version);
		setPageFormat(Constants.PAGE_FORMAT);
	}

	public DMNGraphModel(Definitions dmnModel) {
		super();
		if (dmnModel == null) {
			setDmnModel(new Definitions(), "6.1");
		} else {
			setDmnModel(dmnModel);
		}
		setPageFormat(Constants.PAGE_FORMAT);
	}

	public Definitions getDmnModel() {
		return dmnModel;
	}

	public void setDmnModel(Definitions dmnModel) {
		this.dmnModel = dmnModel;
	}

	public void setDmnModel(Definitions dmnModel, String version) {
		this.dmnModel = dmnModel;
		dmnModel.setExporter(ResourceMap.getString("bpmn.editor.title"));
		dmnModel.setExporterVersion(version);
		dmnModel.setId("_" + System.currentTimeMillis());
		dmnModel.setNamespace(DMNModelConstants.DMN_TARGET_NS + dmnModel.getId());
		dmnModel.getNamespaces().put(dmnModel.getNamespace(), "tns");
	}

	public String createId(Object cell) {
		String id = super.createId(cell);
		if (isDecision(cell)) {
			id = "d" + id;
		} else if (isBusinessKnowledgeModel(cell)) {
			id = "bkm" + id;
		} else if (isInputData(cell)) {
			id = "input" + id;
		} else if (isKnowledgeSource(cell)) {
			id = "ks" + id;
		} else if (isDMNTextAnnotation(cell)) {
			id = "txt" + id;
		}
		return id;
	}

	protected Object valueForCellChanged(Object cell, Object value) {
		Object oldValue = ((mxICell) cell).getValue();
		((mxICell) cell).setValue(value);
		if (oldValue instanceof DMNElement && value instanceof DMNElement) {
			XMLElement parent = ((DMNElement) oldValue).getParent();
			if (parent instanceof XMLCollectionElement) {
				((XMLCollectionElement) parent).add((DMNElement) value);
			}
		}
		return oldValue;
	}

	protected Object parentForCellChanged(Object cell, Object parent, int index) {
		mxICell child = (mxICell) cell;
		mxICell previous = (mxICell) getParent(cell);

		boolean changed = false;
		if (parent != null) {
			if (parent != previous || previous.getIndex(child) != index) {
				if (index > ((mxICell) parent).getChildCount()) {
					index = 0;
				}
				((mxICell) parent).insert(child, index);
				changed = true;
			}
		} else if (previous != null) {
			int oldIndex = previous.getIndex(child);
			previous.remove(oldIndex);
		}

		// Checks if the previous parent was already in the
		// model and avoids calling cellAdded if it was.
		if (!contains(previous) && (previous == null || previous.getParent() != null) && parent != null) {
			cellAdded(cell);
			if (isVertex(cell)) {
				addElement(child, parent);
			}
		} else if (parent == null) {
			cellRemoved(cell);
			removeElement(child, parent);
		} else if (changed) {
			changeElement(child, parent);
		}

		return previous;
	}

	protected Object terminalForCellChanged(Object edge, Object terminal, boolean isSource) {
		mxICell previous = (mxICell) getTerminal(edge, isSource);
		mxCell cell = (mxCell) edge;
		if (terminal != null) {
			((mxICell) terminal).insertEdge(cell, isSource);
			if (!isSource || isSource && previous != null && previous != terminal) {
				insertEdge(cell);
			}
		} else if (previous != null) {
			previous.removeEdge(cell, isSource);
		}

		return previous;
	}

	private void addElement(mxICell child, Object parent) {
		Object value = getValue(child);
		if (value instanceof DRGElement) {
			System.out.print("Add DRG Element: " + value + "(" + ((DMNElement) value).getId() + ")");
			DRGElement drgElement = (DRGElement) value;
			DRGElements parentElement = drgElement.getParent();
			System.out.println(", Parent Element is " + (parentElement == null ? "NULL" : "Not NULL"));
			if (parentElement == null) {// Added from Palette
				dmnModel.addDRGElement(drgElement);
			} else if (parentElement instanceof XMLCollectionElement) {
				// Added from 1)undo remove, 2) redo add or 3) paste
				dmnModel.addDRGElement(drgElement);
			}
		} else if (value instanceof Artifact) {
			System.out.print("Add Artifact: " + value);
			Artifact artifact = (Artifact) value;
			XMLElement parentElement = artifact.getParent();
			System.out.println(", Parent Element is " + (parentElement == null ? "NULL" : "Not NULL"));
			if (parentElement == null) {// Added from Palette
				dmnModel.addArtifact(artifact);
			} else if (parentElement instanceof XMLCollectionElement) {
				// Added from 1)undo remove, 2) redo add or 3) paste
				dmnModel.addArtifact(artifact);
			}
		}
	}

	private void removeElement(mxICell child, Object parent) {
		Object value = getValue(child);
		if (isVertex(child)) {
			if (value instanceof DRGElement) {
				System.out.println("Remove DRG Element: " + value + "(" + ((DMNElement) value).getId() + ")");
				DRGElement drgElement = (DRGElement) value;
				DRGElements parentElement = drgElement.getParent();
				parentElement.remove(drgElement.getId());
			} else if (value instanceof TextAnnotation) {
				System.out.println("Remove Artifact: " + value);
				TextAnnotation artifact = (TextAnnotation) value;
				Artifacts parentElement = artifact.getParent();
				parentElement.remove(artifact.getId());
			}
		} else {
			removeEdge((mxCell) child);
		}
	}

	private void changeElement(mxICell child, Object parent) {
		Object value = getValue(child);
		if (isVertex(child)) {
			System.out.println("Change DRG Element: " + value);
		} else {
			System.out.println("Change DRG Requirement: " + child.getId());
		}
	}

	private void insertEdge(mxCell cell) {
		DMNElement source = (DMNElement) cell.getSource().getValue();
		DMNElement target = (DMNElement) cell.getTarget().getValue();
		if (source instanceof TextAnnotation || target instanceof TextAnnotation) {
			addAssociation(cell, source, target);
		} else if (source instanceof DRGElement && target instanceof DRGElement) {
			addRequirement(cell, (DRGElement) source, (DRGElement) target);
		}
	}

	private void addAssociation(mxCell cell, DMNElement source, DMNElement target) {
		System.out.println("Add Association: " + cell.getId());
		Artifacts artifacts = dmnModel.getArtifacts();
		Association association = new Association(artifacts);
		association.setId(cell.getId());
		association.setSourceRef("#" + source.getId());
		association.setTargetRef("#" + target.getId());
		dmnModel.addArtifact(association);
		cell.setValue(association);
	}

	private void addRequirement(mxCell cell, DRGElement source, DRGElement target) {
		System.out.println("Add DRG Requirement [" + source + "(" + source.getId() + ")] For [" + target + "(" + target.getId() + ")], Id=" + cell.getId());
		if (target instanceof Decision) {
			Decision decision = (Decision) target;
			if (source instanceof Decision) {
				decision.addInformationRequirement("requiredDecision", source.getId());
			} else if (source instanceof InputData) {
				decision.addInformationRequirement("requiredInput", source.getId());
			} else if (source instanceof BusinessKnowledgeModel) {
				decision.addKnowledgeRequirement(source.getId());
			} else if (source instanceof KnowledgeSource) {
				decision.addAuthorityRequirement("requiredAuthority", source.getId());
			}
		} else if (target instanceof BusinessKnowledgeModel) {
			BusinessKnowledgeModel bkm = (BusinessKnowledgeModel) target;
			if (source instanceof BusinessKnowledgeModel) {
				bkm.addKnowledgeRequirement(source.getId());
			} else if (source instanceof KnowledgeSource) {
				bkm.addAuthorityRequirement("requiredAuthority", source.getId());
			}
		} else if (target instanceof KnowledgeSource) {
			KnowledgeSource ks = (KnowledgeSource) target;
			String type = "";
			if (source instanceof Decision) {
				type = "requiredDecision";
			} else if (source instanceof KnowledgeSource) {
				type = "requiredAuthority";
			} else if (source instanceof InputData) {
				type = "requiredInput";
			}
			ks.addAuthorityRequirement(type, source.getId());
		}
		if (!cell.getId().equals(cell.getValue())) {
			String newId = target.getId() + "_require_" + source.getId();
			getCells().remove(cell.getId());
			cell.setId(newId);
			getCells().put(newId, cell);
			cell.setValue(newId);
		}
	}

	private void removeEdge(mxCell cell) {
		Object value = getValue(cell);
		if (value instanceof Association) {
			removeAssociation((Association) value);
		} else if (value instanceof String) {
			String[] ids = value.toString().split("_require_");
			mxICell sourceCell = cell.getSource();
			if (sourceCell == null && ids.length == 2) {
				sourceCell = (mxICell) getCell(ids[1]);
			}
			mxICell targetCell = cell.getTarget();
			if (targetCell == null && ids.length == 2) {
				targetCell = (mxICell) getCell(ids[0]);
			}
			DMNElement source = (DMNElement) sourceCell.getValue();
			DMNElement target = (DMNElement) targetCell.getValue();
			if (source instanceof DRGElement && target instanceof DRGElement) {
				removeRequirement((DRGElement) source, (DRGElement) target);
			}
		}

	}

	private void removeAssociation(Association association) {
		System.out.println("Remove Association: " + association.getId());
		Artifacts parentElement = association.getParent();
		parentElement.remove(association.getId());
	}

	private void removeRequirement(DRGElement source, DRGElement target) {
		System.out.println("Remove DRG Requirement [" + source + "(" + source.getId() + ")] For [" + target + "(" + target.getId() + ")]");
		if (target instanceof Decision) {
			Decision decision = (Decision) target;
			if (source instanceof Decision || source instanceof InputData) {
				decision.removeInformationRequirement(source.getId());
			} else if (source instanceof BusinessKnowledgeModel) {
				decision.removeKnowledgeRequirement(source.getId());
			} else if (source instanceof KnowledgeSource) {
				decision.removeAuthorityRequirement(source.getId());
			}
		} else if (target instanceof BusinessKnowledgeModel) {
			BusinessKnowledgeModel bkm = (BusinessKnowledgeModel) target;
			if (source instanceof BusinessKnowledgeModel) {
				bkm.removeKnowledgeRequirement(source.getId());
			} else if (source instanceof KnowledgeSource) {
				bkm.removeAuthorityRequirement(source.getId());
			}
		} else if (target instanceof KnowledgeSource) {
			KnowledgeSource ks = (KnowledgeSource) target;
			ks.removeAuthorityRequirement(source.getId());
		}
	}
}
