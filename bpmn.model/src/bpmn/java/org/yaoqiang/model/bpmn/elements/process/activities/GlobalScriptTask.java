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

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.bpmn.elements.process.GlobalTask;

/**
 * GlobalScriptTask
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class GlobalScriptTask extends GlobalTask {

	private static final long serialVersionUID = 5081588008104302269L;

	public GlobalScriptTask(XMLElement parent) {
		super(parent, "globalScriptTask");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "scriptLanguage"));
		add(new XMLTextElement(this, "script"));
	}

	public final XMLAttribute getScriptLanguageAttribute() {
		return (XMLAttribute) get("scriptLanguage");
	}

	public final String getScriptLanguage() {
		return getScriptLanguageAttribute().toValue();
	}

	public final XMLTextElement getScriptElement() {
		return (XMLTextElement) get("script");
	}

	public final String getScript() {
		return get("script").toValue();
	}

	public final void setScriptLanguage(String scriptLanguage) {
		set("scriptLanguage", scriptLanguage);
	}

	public final void setScript(String script) {
		set("script", script);
	}
}
