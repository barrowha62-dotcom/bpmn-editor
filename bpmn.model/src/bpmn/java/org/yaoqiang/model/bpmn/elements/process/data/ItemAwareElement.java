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
package org.yaoqiang.model.bpmn.elements.process.data;

import org.yaoqiang.model.XMLComplexElement;

/**
 * ItemAwareElement
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public interface ItemAwareElement {

	public String getId();

	public String getName();

	public String getItemSubjectRef();

	public String getStructureRef();

	public XMLComplexElement getStructure();

	public Object getData();

	public void setData(Object data);

	public boolean isComplexData();

	public boolean isCollection();

	public String getDataState();

	public void setDataState(String dataState);

}
