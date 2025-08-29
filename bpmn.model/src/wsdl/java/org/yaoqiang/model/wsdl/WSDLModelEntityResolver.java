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
package org.yaoqiang.model.wsdl;

import java.io.IOException;
import java.io.InputStream;

import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

/**
 * WSDLModelEntityResolver
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class WSDLModelEntityResolver implements EntityResolver {

	public InputSource resolveEntity(String publicId, String systemId) throws SAXException, IOException {
		if (systemId != null) {
			InputStream is = null;
			java.net.URL u = null;
			try {
				if (systemId.endsWith(WSDLModelConstants.WSDL_SYSTEM_ID)) {
					u = WSDLModelEntityResolver.class.getClassLoader().getResource(WSDLModelConstants.WSDL_SCHEMA_BASEURI + WSDLModelConstants.WSDL_SYSTEM_ID);
				} else if (systemId.endsWith(WSDLModelConstants.WSDL_SOAP_SYSTEM_ID)) {
					u = WSDLModelEntityResolver.class.getClassLoader().getResource(
							WSDLModelConstants.WSDL_SCHEMA_BASEURI + WSDLModelConstants.WSDL_SOAP_SYSTEM_ID);
				} else if (systemId.endsWith(WSDLModelConstants.WSDL_SOAP12_SYSTEM_ID)) {
					u = WSDLModelEntityResolver.class.getClassLoader().getResource(
							WSDLModelConstants.WSDL_SCHEMA_BASEURI + WSDLModelConstants.WSDL_SOAP12_SYSTEM_ID);
				} else if (systemId.endsWith(WSDLModelConstants.WSDL_HTTP_SYSTEM_ID)) {
					u = WSDLModelEntityResolver.class.getClassLoader().getResource(
							WSDLModelConstants.WSDL_SCHEMA_BASEURI + WSDLModelConstants.WSDL_HTTP_SYSTEM_ID);
				} else if (systemId.endsWith(WSDLModelConstants.WSDL_MIME_SYSTEM_ID)) {
					u = WSDLModelEntityResolver.class.getClassLoader().getResource(
							WSDLModelConstants.WSDL_SCHEMA_BASEURI + WSDLModelConstants.WSDL_MIME_SYSTEM_ID);
				} else if (systemId.endsWith(WSDLModelConstants.WSDL20_SYSTEM_ID)) {
					u = WSDLModelEntityResolver.class.getClassLoader()
							.getResource(WSDLModelConstants.WSDL_SCHEMA_BASEURI + WSDLModelConstants.WSDL20_SYSTEM_ID);
				} else if (systemId.endsWith(WSDLModelConstants.WSDL20_SOAP_SYSTEM_ID)) {
					u = WSDLModelEntityResolver.class.getClassLoader().getResource(
							WSDLModelConstants.WSDL_SCHEMA_BASEURI + WSDLModelConstants.WSDL20_SOAP_SYSTEM_ID);
				} else if (systemId.endsWith(WSDLModelConstants.WSDL20_HTTP_SYSTEM_ID)) {
					u = WSDLModelEntityResolver.class.getClassLoader().getResource(
							WSDLModelConstants.WSDL_SCHEMA_BASEURI + WSDLModelConstants.WSDL20_HTTP_SYSTEM_ID);
				} else if (systemId.endsWith(WSDLModelConstants.WSDL20_RPC_SYSTEM_ID)) {
					u = WSDLModelEntityResolver.class.getClassLoader().getResource(
							WSDLModelConstants.WSDL_SCHEMA_BASEURI + WSDLModelConstants.WSDL20_RPC_SYSTEM_ID);
				} else {
					u = WSDLModelEntityResolver.class.getClassLoader().getResource(WSDLModelConstants.WSDL_SCHEMA_BASEURI + WSDLModelConstants.WSDL_SYSTEM_ID);
				}

				is = (InputStream) u.getContent();
				return new InputSource(is);
			} catch (Exception ex) {
				return null;
			}
		}
		return null;
	}

}
