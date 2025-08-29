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
package org.yaoqiang.model.bpmn.elements.process.activities;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;

/**
 * LoopTypes
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class LoopTypes extends XMLFactoryElement {

	private static final long serialVersionUID = -2423958092140243379L;

	public static final String STANDARD_LOOPCHARACTERISTICS = "standardLoopCharacteristics";
	public static final String MULTI_INSTANCE_LOOPCHARACTERISTICS = "multiInstanceLoopCharacteristics";

	public LoopTypes(Activity parent) {
		super(parent, "loopCharacteristics");
	}

	public XMLElement generateNewElement() {
		if (type.equals(MULTI_INSTANCE_LOOPCHARACTERISTICS)) {
			return new MultiInstanceLoopCharacteristics(this);
		} else if (type.equals(STANDARD_LOOPCHARACTERISTICS)) {
			return new StandardLoopCharacteristics(this);
		}
		return null;
	}

	public Activity getParent() {
		return (Activity) parent;
	}

}
