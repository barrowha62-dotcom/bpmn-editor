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
package org.yaoqiang.bpmn.editor.views.navigator;

import javax.swing.tree.DefaultMutableTreeNode;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * BPMNTreeNode
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNTreeNode extends DefaultMutableTreeNode {

	private static final long serialVersionUID = 1228007518760906717L;

	public BPMNTreeNode() {
		super("Definitions");
	}

	public BPMNTreeNode(XMLElement el) {
		super(el);
	}

	public BaseElement getXMLElement() {
		if (userObject instanceof XMLElement) {
			return (BaseElement) userObject;
		}
		return null;
	}

	public String toString() {
		if (userObject instanceof BaseElement) {
			BaseElement el = (BaseElement) userObject;
			return ResourceMap.getString(el.toName() + ".Element.text") + " - " + el.toString();
		}

		return userObject.toString();
	}
}
