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
package org.yaoqiang.model.dmn.elements;

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;

/**
 * DRGElements
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DRGElements extends XMLFactoryElement {

	private static final long serialVersionUID = 4056816571203088497L;

	public static final String TYPE_DECISION = "decision";

	public static final String TYPE_BUSINESS_KNOWLEDGE_MODEL = "businessKnowledgeModel";

	public static final String TYPE_INPUTDATA = "inputData";

	public static final String TYPE_KNOWLEDGE_SOURCE = "knowledgeSource";

	public DRGElements(XMLElement parent) {
		super(parent, "drgElements");
	}

	public XMLElement generateNewElement() {
		if (type.equals(TYPE_DECISION)) {
			Decision decision = new Decision(this);
			decision.setId(createId("d"));
			return decision;
		} else if (type.equals(TYPE_BUSINESS_KNOWLEDGE_MODEL)) {
			BusinessKnowledgeModel bkm = new BusinessKnowledgeModel(this);
			bkm.setId(createId("bkm"));
			return bkm;
		} else if (type.equals(TYPE_INPUTDATA)) {
			InputData id = new InputData(this);
			id.setId(createId("input"));
			return id;
		} else if (type.equals(TYPE_KNOWLEDGE_SOURCE)) {
			KnowledgeSource ks = new KnowledgeSource(this);
			ks.setId(createId("ks"));
			return ks;
		}
		return null;
	}

	public List<Decision> getDecisions() {
		List<Decision> decisions = new ArrayList<Decision>();
		for (XMLElement el : getXMLElements()) {
			if (el instanceof Decision) {
				decisions.add((Decision) el);
			}
		}
		return decisions;
	}

	public List<BusinessKnowledgeModel> getBusinessKnowledgeModels() {
		List<BusinessKnowledgeModel> businessKnowledgeModels = new ArrayList<BusinessKnowledgeModel>();
		for (XMLElement el : getXMLElements()) {
			if (el instanceof BusinessKnowledgeModel) {
				businessKnowledgeModels.add((BusinessKnowledgeModel) el);
			}
		}
		return businessKnowledgeModels;
	}

	public List<InputData> getInputDatas() {
		List<InputData> inputDatas = new ArrayList<InputData>();
		for (XMLElement el : getXMLElements()) {
			if (el instanceof InputData) {
				inputDatas.add((InputData) el);
			}
		}
		return inputDatas;
	}

	public List<KnowledgeSource> getKnowledgeSources() {
		List<KnowledgeSource> knowledgeSources = new ArrayList<KnowledgeSource>();
		for (XMLElement el : getXMLElements()) {
			if (el instanceof KnowledgeSource) {
				knowledgeSources.add((KnowledgeSource) el);
			}
		}
		return knowledgeSources;
	}

}
