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
package org.yaoqiang.model;

import java.util.ArrayList;
import java.util.List;

/**
 * XMLComplexChoiceElement
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class XMLComplexChoiceElement extends XMLElement {

	private static final long serialVersionUID = 1481531265569472328L;

	protected List<XMLElement> choices;

	protected XMLElement choosen;

	public XMLComplexChoiceElement(XMLComplexElement parent) {
		super(parent);
		fillChoices();
	}

	public List<XMLElement> getChoices() {
		return choices;
	}

	public XMLElement getChoosen() {
		return choosen;
	}

	public void setChoosen(XMLElement ch) {
		this.choosen = ch;
	}

	public boolean isEmpty() {
		return choosen == null || choosen.isEmpty();
	}

	protected abstract void fillChoices();

	public Object clone() {
		XMLComplexChoiceElement d = (XMLComplexChoiceElement) super.clone();
		d.choices = new ArrayList<XMLElement>();
		d.choosen = null;
		for (XMLElement c : choices) {
			XMLElement cloned = (XMLElement) c.clone();
			d.choices.add(cloned);
			cloned.setParent(d);
			if (d.choosen == null && this.choosen != null && this.choosen.equals(c)) {
				d.choosen = cloned;
			}
		}
		return d;
	}

}
