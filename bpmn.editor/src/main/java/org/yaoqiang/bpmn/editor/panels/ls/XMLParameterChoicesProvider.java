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
package org.yaoqiang.bpmn.editor.panels.ls;

import java.util.ArrayList;
import java.util.List;

import javax.swing.text.JTextComponent;

import org.fife.rsta.ac.LanguageSupport;
import org.fife.rsta.ac.LanguageSupportFactory;
import org.fife.ui.autocomplete.BasicCompletion;
import org.fife.ui.autocomplete.Completion;
import org.fife.ui.autocomplete.CompletionProvider;
import org.fife.ui.autocomplete.ParameterChoicesProvider;
import org.fife.ui.autocomplete.ParameterizedCompletion.Parameter;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;

public class XMLParameterChoicesProvider implements ParameterChoicesProvider {

	private CompletionProvider provider;

	public List<Completion> getParameterChoices(JTextComponent tc, Parameter p) {
		LanguageSupportFactory lsf = LanguageSupportFactory.get();
		LanguageSupport support = lsf.getSupportFor(SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT);
		XMLLanguageSupport xls = (XMLLanguageSupport) support;
		provider = xls.getProvider();
		XMLParameter param = (XMLParameter) p;
		XMLElement xml = param.getXmlElement();

		List<Completion> list = new ArrayList<Completion>();
		if (param.getName().equals("elementName")) {
			if (xml instanceof XMLComplexElement) {
				for (XMLElement el : ((XMLComplexElement) xml).getXMLElements()) {
					list.add(new BasicCompletion(provider, "\"" + el.toName() + "\""));
				}
			}
		}
		return list;
	}

}
