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
package org.yaoqiang.model.bpmn.elements.core.common;

import java.util.List;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.artifacts.Artifacts;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;

/**
 * FlowElementsContainer
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public interface FlowElementsContainer {

	public String getId();

	public FlowElement getFlowElement(String id);

	public FlowElements getFlowElements();

	public List<FlowNode> getFlowNodes();

	public List<FlowNode> getStartingFlowNodes();

	public List<SubProcess> getEventSubProcesses();

	public List<SequenceFlow> getSequenceFlows();

	public XMLElement generateFlowElement(String type);

	public void addFlowElement(XMLElement flowElement);

	public Artifacts getArtifacts();

	public void addFlowElements(FlowElements flowElements);

	public void addArtifacts(Artifacts artifacts);

	public void addArtifact(XMLElement artifact);

}
