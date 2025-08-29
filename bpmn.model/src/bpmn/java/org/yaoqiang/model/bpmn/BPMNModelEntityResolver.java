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
package org.yaoqiang.model.bpmn;

import java.io.IOException;

import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/**
 * BPMNModelEntityResolver
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNModelEntityResolver implements EntityResolver {

	public InputSource resolveEntity(String publicId, String systemId) throws SAXException, IOException {
		if (systemId != null) {
			java.net.URL u = null;
			try {
				if (systemId.endsWith(BPMNModelConstants.BPMN_SYSTEM_ID)) {
					u = BPMNModelEntityResolver.class.getResource(BPMNModelConstants.BPMN_SCHEMA_BASEURI + BPMNModelConstants.BPMN_SYSTEM_ID);
				} else if (systemId.endsWith(BPMNModelConstants.BPMNDI_SYSTEM_ID)) {
					u = BPMNModelEntityResolver.class.getResource(BPMNModelConstants.BPMN_SCHEMA_BASEURI + BPMNModelConstants.BPMNDI_SYSTEM_ID);
				} else if (systemId.endsWith(BPMNModelConstants.DI_SYSTEM_ID)) {
					u = BPMNModelEntityResolver.class.getResource(BPMNModelConstants.BPMN_SCHEMA_BASEURI + BPMNModelConstants.DI_SYSTEM_ID);
				} else if (systemId.endsWith(BPMNModelConstants.DC_SYSTEM_ID)) {
					u = BPMNModelEntityResolver.class.getResource(BPMNModelConstants.BPMN_SCHEMA_BASEURI + BPMNModelConstants.DC_SYSTEM_ID);
				} else if (systemId.endsWith(BPMNModelConstants.SEMANTIC_SYSTEM_ID)) {
					u = BPMNModelEntityResolver.class.getResource(BPMNModelConstants.BPMN_SCHEMA_BASEURI + BPMNModelConstants.SEMANTIC_SYSTEM_ID);
				} else {
					u = BPMNModelEntityResolver.class.getResource(BPMNModelConstants.BPMN_SCHEMA_BASEURI + BPMNModelConstants.BPMN_SYSTEM_ID);
				}
				return new InputSource(u.openStream());
			} catch (Exception ex) {
				return null;
			}
		}
		return null;
	}

}
