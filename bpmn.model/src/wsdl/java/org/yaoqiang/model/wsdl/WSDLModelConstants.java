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

import java.util.HashSet;
import java.util.Set;

import org.yaoqiang.model.XMLConstants;

/**
 * WSDLModelConstants
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public final class WSDLModelConstants {

	public static final Set<String> READONLY_ELEMENT = new HashSet<String>();
	static {
		READONLY_ELEMENT.add(WSDLModelConstants.WSDL_NS);
		READONLY_ELEMENT.add(WSDLModelConstants.WSDL_SOAP_NS);
		READONLY_ELEMENT.add(WSDLModelConstants.WSDL_SOAP12_NS);
		READONLY_ELEMENT.add(WSDLModelConstants.WSDL_HTTP_NS);
		READONLY_ELEMENT.add(WSDLModelConstants.WSDL_MIME_NS);
		READONLY_ELEMENT.add(WSDLModelConstants.WSDL20_NS);
		READONLY_ELEMENT.add(WSDLModelConstants.WSDL20_SOAP_NS);
		READONLY_ELEMENT.add(WSDLModelConstants.WSDL20_HTTP_NS);
		READONLY_ELEMENT.add(WSDLModelConstants.WSDL20_RPC_NS);
		READONLY_ELEMENT.add(XMLConstants.XMLNS_XSI);
		READONLY_ELEMENT.add(XMLConstants.XMLNS_XSD);
		READONLY_ELEMENT.add(XMLConstants.YAOQIANG_NS);
	}

	public static final String WSDL_SCHEMA_BASEURI = "org/yaoqiang/model/wsdl/resources/";

	public static final String WSDL_SYSTEM_ID = "wsdl.xsd";
	public static final String WSDL_SOAP_SYSTEM_ID = "wsdl-soap.xsd";
	public static final String WSDL_SOAP12_SYSTEM_ID = "wsdl-soap12.xsd";
	public static final String WSDL_HTTP_SYSTEM_ID = "wsdl-http.xsd";
	public static final String WSDL_MIME_SYSTEM_ID = "wsdl-mime.xsd";

	public static final String WSDL20_SYSTEM_ID = "wsdl20.xsd";
	public static final String WSDL20_SOAP_SYSTEM_ID = "wsdl20-soap.xsd";
	public static final String WSDL20_HTTP_SYSTEM_ID = "wsdl20-http.xsd";
	public static final String WSDL20_RPC_SYSTEM_ID = "wsdl20-rpc.xsd";

	public final static String WSDL_XSI_SCHEMA_LOCATION = "http://schemas.xmlsoap.org/wsdl/ http://schemas.xmlsoap.org/wsdl/2003-02-11.xsd "
			+ "http://schemas.xmlsoap.org/wsdl/soap/ http://schemas.xmlsoap.org/wsdl/soap/2003-02-11.xsd "
			+ "http://schemas.xmlsoap.org/wsdl/soap12/ http://schemas.xmlsoap.org/wsdl/soap12/wsdl11soap12.xsd "
			+ "http://schemas.xmlsoap.org/wsdl/http/ http://schemas.xmlsoap.org/wsdl/http/wsdl-http.xsd "
			+ "http://schemas.xmlsoap.org/wsdl/mime/ http://schemas.xmlsoap.org/wsdl/mime/2002-01-29.xsd";
	public final static String WSDL20_XSI_SCHEMA_LOCATION = "http://www.w3.org/ns/wsdl http://www.w3.org/2007/06/wsdl/wsdl20.xsd "
			+ "http://www.w3.org/ns/wsdl/soap http://www.w3.org/2007/06/wsdl/soap.xsd "
			+ "http://www.w3.org/ns/wsdl/http http://www.w3.org/2007/06/wsdl/http.xsd "
			+ "http://www.w3.org/ns/wsdl/rpc http://www.w3.org/2007/06/wsdl/rpc.xsd";

	public static final String WSDL_NS = "http://schemas.xmlsoap.org/wsdl/";
	public static final String WSDL_SOAP_NS = "http://schemas.xmlsoap.org/wsdl/soap/";
	public static final String WSDL_SOAP12_NS = "http://schemas.xmlsoap.org/wsdl/soap12/";
	public static final String WSDL_HTTP_NS = "http://schemas.xmlsoap.org/wsdl/http/";
	public static final String WSDL_MIME_NS = "http://schemas.xmlsoap.org/wsdl/mime/";

	public static final String WSDL20_NS = "http://www.w3.org/ns/wsdl";
	public static final String WSDL20_SOAP_NS = "http://www.w3.org/ns/wsdl/soap";
	public static final String WSDL20_HTTP_NS = "http://www.w3.org/ns/wsdl/http";
	public static final String WSDL20_RPC_NS = "http://www.w3.org/ns/wsdl/rpc";

	public static final String WSDL_TARGET_NS = "http://bpmn.sourceforge.net/wsdl/";

}
