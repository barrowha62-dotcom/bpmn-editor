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
package org.yaoqiang.dmn.graph.view;

import org.yaoqiang.dmn.graph.model.DMNGraphModel;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.dmn.elements.AuthorityRequirement;
import org.yaoqiang.model.dmn.elements.BusinessKnowledgeModel;
import org.yaoqiang.model.dmn.elements.DRGElement;
import org.yaoqiang.model.dmn.elements.Decision;
import org.yaoqiang.model.dmn.elements.InformationRequirement;
import org.yaoqiang.model.dmn.elements.KnowledgeRequirement;
import org.yaoqiang.model.dmn.elements.KnowledgeSource;

import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxICell;
import com.mxgraph.util.mxEvent;
import com.mxgraph.util.mxEventObject;
import com.mxgraph.util.mxEventSource;

/**
 * DMNGraphManager
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DMNGraphManager extends mxEventSource {

	protected DMNGraph graph;

	protected DMNGraphModel model;

	public DMNGraphManager(DMNGraph graph) {
		this.graph = graph;
		this.model = graph.getModel();

		if (this.graph != null) {
			this.graph.addListener(mxEvent.CELLS_ADDED, handler);
		}
	}

	public final mxIEventListener getHandler() {
		return handler;
	}

	protected mxIEventListener handler = new mxIEventListener() {
		public void invoke(Object source, mxEventObject evt) {
			String eventName = evt.getName();

			model.beginUpdate();
			try {
				if (eventName.equals(mxEvent.CELLS_ADDED)) {
					Object[] cells = (Object[]) evt.getProperty("cells");
					for (Object cell : cells) {
						if (model.isDRGElement(cell)) {
							createDRGRequirement((mxICell) cell);
						}
					}
				} else if (eventName.equals(mxEvent.UNDO) || eventName.equals(mxEvent.REDO)) {
					Object edit = evt.getProperty("edit");
					if (edit != null) {
					}
				}
				graph.refresh();
			} finally {
				model.endUpdate();
			}
		}
	};

	private void createDRGRequirement(mxICell cell) {
		mxCell parent = (mxCell) model.getChildAt(model.getRoot(), 0);
		DRGElement drgElement = (DRGElement) cell.getValue();
		if (drgElement instanceof Decision) {
			for (XMLElement r : ((Decision) drgElement).getInformationRequirementList()) {
				InformationRequirement requirement = (InformationRequirement) r;
				String sourceId = requirement.getRequirement().getHref().substring(1);
				Object source = model.getCell(sourceId);
				String id = cell.getId() + "_require_" + sourceId;
				if (model.getCell(id) == null) {
					graph.insertEdge(parent, id, id, source, cell, "informationRequirement");
				}
			}

			for (XMLElement r : ((Decision) drgElement).getKnowledgeRequirementList()) {
				KnowledgeRequirement requirement = (KnowledgeRequirement) r;
				String sourceId = requirement.getHref().substring(1);
				Object source = model.getCell(sourceId);
				String id = cell.getId() + "_require_" + sourceId;
				if (model.getCell(id) == null) {
					graph.insertEdge(parent, id, id, source, cell, "knowledgeRequirement");
				}
			}

			for (XMLElement r : ((Decision) drgElement).getAuthorityRequirementList()) {
				AuthorityRequirement requirement = (AuthorityRequirement) r;
				String sourceId = requirement.getRequirement().getHref().substring(1);
				Object source = model.getCell(sourceId);
				String id = cell.getId() + "_require_" + sourceId;
				if (model.getCell(id) == null) {
					graph.insertEdge(parent, id, id, source, cell, "authorityRequirement");
				}
			}
		}

		if (drgElement instanceof BusinessKnowledgeModel) {
			for (XMLElement r : ((BusinessKnowledgeModel) drgElement).getKnowledgeRequirementList()) {
				KnowledgeRequirement requirement = (KnowledgeRequirement) r;
				String sourceId = requirement.getHref().substring(1);
				Object source = model.getCell(sourceId);
				String id = cell.getId() + "_require_" + sourceId;
				if (model.getCell(id) == null) {
					graph.insertEdge(parent, id, id, source, cell, "knowledgeRequirement");
				}
			}

			for (XMLElement r : ((BusinessKnowledgeModel) drgElement).getAuthorityRequirementList()) {
				AuthorityRequirement requirement = (AuthorityRequirement) r;
				String sourceId = requirement.getRequirement().getHref().substring(1);
				Object source = model.getCell(sourceId);
				String id = cell.getId() + "_require_" + sourceId;
				if (model.getCell(id) == null) {
					graph.insertEdge(parent, id, id, source, cell, "authorityRequirement");
				}
			}
		}

		if (drgElement instanceof KnowledgeSource) {
			for (XMLElement r : ((KnowledgeSource) drgElement).getAuthorityRequirementList()) {
				AuthorityRequirement requirement = (AuthorityRequirement) r;
				String sourceId = requirement.getRequirement().getHref().substring(1);
				Object source = model.getCell(sourceId);
				String id = cell.getId() + "_require_" + sourceId;
				if (model.getCell(id) == null) {
					graph.insertEdge(parent, id, id, source, cell, "authorityRequirement");
				}
			}
		}
	}

}
