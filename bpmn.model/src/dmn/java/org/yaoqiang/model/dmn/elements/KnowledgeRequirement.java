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

import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.dmn.DMNModelUtils;

public class KnowledgeRequirement extends XMLComplexElement {

	private static final long serialVersionUID = 7389753372359589276L;

	public KnowledgeRequirement(KnowledgeRequirements parent) {
		super(parent, "knowledgeRequirement");
	}

	protected void fillStructure() {
		add(new DMNElementReference(this, "requiredKnowledge"));
	}

	public KnowledgeRequirements getParent() {
		return (KnowledgeRequirements) parent;
	}

	public final String getHref() {
		return ((DMNElementReference) get("requiredKnowledge")).getHref();
	}

	public void setRequirement(String id) {
		((DMNElementReference) get("requiredKnowledge")).setHref("#" + id);
	}

	public BusinessKnowledgeModel getRequiredKnowledge() {
		String href = getHref();
		if (href.startsWith("#")) {
			return DMNModelUtils.getDefinitions(parent).getBusinessKnowledgeModel(href.substring(1));
		}
		return null;
	}

}
