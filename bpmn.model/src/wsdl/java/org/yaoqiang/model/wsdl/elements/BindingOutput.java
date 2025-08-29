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
package org.yaoqiang.model.wsdl.elements;

import java.util.List;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.wsdl.elements.http.MimeContents;
import org.yaoqiang.model.wsdl.elements.soap.Body;
import org.yaoqiang.model.wsdl.elements.soap.Headers;

public class BindingOutput extends WSDLBaseElement {

	private static final long serialVersionUID = -3953222821312331466L;

	public BindingOutput(XMLElement parent) {
		super(parent, "output");
	}

	protected void fillStructure() {
		super.fillStructure();
		Body refBody = new Body(this);
		Headers refHeaders = new Headers(this);
		MimeContents refMimeContents = new MimeContents(this);
		add(refBody);
		add(refHeaders);
		add(refMimeContents);
	}

	public final Body getBody() {
		return (Body) get("body");
	}

	public final Headers getHeaders() {
		return (Headers) get("Headers");
	}

	public final List<XMLElement> getHeaderList() {
		return getHeaders().getXMLElements();
	}

	public final MimeContents getMimeContents() {
		return (MimeContents) get("MimeContents");
	}

	public final List<XMLElement> getMimeContentList() {
		return getMimeContents().getXMLElements();
	}

}
