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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.w3c.dom.Document;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLConstants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.elements.Import;
import org.yaoqiang.model.elements.Imports;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.wsdl.WSDLModelCodec;
import org.yaoqiang.model.wsdl.WSDLModelConstants;
import org.yaoqiang.model.xsd.elements.ComplexType;
import org.yaoqiang.model.xsd.elements.Element;
import org.yaoqiang.model.xsd.elements.Schema;

/**
 * Definitions
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Definitions extends XMLComplexElement {

	private static final long serialVersionUID = -5591245804395132982L;

	protected LinkedHashMap<String, String> namespaces;

	protected Map<String, XMLElement> importCache = new HashMap<String, XMLElement>();

	public Definitions() {
		super(null, "definitions");
		resetNamespace();
	}

	protected void fillStructure() {
		XMLAttribute attrName = new XMLAttribute(this, "name");
		XMLAttribute attrTargetNamespace = new XMLAttribute(this, "targetNamespace");

		Types refTypes = new Types(this);
		Imports refImports = new Imports(this);
		Messages refMessages = new Messages(this);
		PortTypes refPortTypes = new PortTypes(this);
		Bindings refBindings = new Bindings(this);
		Services refServices = new Services(this);

		add(attrName);
		add(attrTargetNamespace);

		add(refTypes);
		add(refImports);
		add(refMessages);
		add(refPortTypes);
		add(refBindings);
		add(refServices);
	}

	public Map<String, String> getNamespaces() {
		return namespaces;
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getTargetNamespace() {
		return get("targetNamespace").toValue();
	}

	public final String getTargetNamespacePrefix() {
		return getNamespacePrefix(getTargetNamespace());
	}

	public final String getNamespacePrefix(String namespace) {
		return namespaces.get(namespace);
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final void setTargetNamespace(String targetNamespace) {
		set("targetNamespace", targetNamespace);
	}

	public final List<Schema> getSchemas() {
		List<Schema> schemas = new ArrayList<Schema>();
		for (XMLElement el : getTypes().toElements()) {
			Schema schema = (Schema) el;
			if (!schema.getTargetNamespace().isEmpty()) {
				schemas.add(schema);
			}
			schemas.addAll(schema.getImportSchemas());
		}
		return schemas;
	}

	public final List<String> getSchemaTypeNames() {
		List<String> typeList = new ArrayList<String>();
		for (Schema s : getSchemas()) {
			typeList.addAll(s.getComplexTypeNameList());
		}
		return typeList;
	}

	public final List<ComplexType> getSchemaTypes() {
		List<ComplexType> typeList = new ArrayList<ComplexType>();
		for (Schema s : getSchemas()) {
			typeList.addAll(s.getComplexTypeList());
		}
		return typeList;
	}

	public ComplexType getSchemaType(String typeName) {
		for (Schema schema : getSchemas()) {
			ComplexType type = schema.getComplexType(typeName);
			if (type != null) {
				type.setNamespace(schema.getTargetNamespace());
				return type;
			}
		}
		return null;
	}

	public final List<String> getSchemaElementNames() {
		List<String> elList = new ArrayList<String>();
		for (Schema s : getSchemas()) {
			elList.addAll(s.getElementNameList());
		}
		return elList;
	}

	public final List<Element> getSchemaElements() {
		List<Element> elList = new ArrayList<Element>();
		for (Schema s : getSchemas()) {
			elList.addAll(s.getElementList());
		}
		return elList;
	}

	public Element getSchemaElement(String elementName) {
		for (Schema schema : getSchemas()) {
			Element element = schema.getElement(elementName);
			if (element != null) {
				element.setNamespace(schema.getTargetNamespace());
				return element;
			}
		}
		return null;
	}

	public final Imports getImports() {
		return (Imports) get("imports");
	}

	public final List<XMLElement> getImportList() {
		return getImports().getXMLElements();
	}

	public final List<Definitions> getImportDefinitions() {
		List<Definitions> definitions = new ArrayList<Definitions>();
		for (XMLElement _import : getImportList()) {
			String location = ((Import) _import).getLocation();
			XMLElement model = importCache.get(location);
			if (model == null) {
				Document document = XMLModelUtils.parseXml(location);
				if (document != null) {
					if (XMLModelUtils.isWSDL11File(document.getDocumentElement().getNamespaceURI())) {
						Definitions wsdlModel = new Definitions();
						new WSDLModelCodec().decode(document.getDocumentElement(), wsdlModel);
						definitions.add(wsdlModel);
						importCache.put(location, wsdlModel);
					}
				}
			} else if (model instanceof Definitions) {
				definitions.add((Definitions) model);
			}
		}
		return definitions;
	}

	public final Types getTypes() {
		return (Types) get("types");
	}

	public final Messages getMessages() {
		return (Messages) get("Messages");
	}

	public final List<XMLElement> getMessageList() {
		List<XMLElement> messages = getMessages().getXMLElements();
		for (Definitions def : getImportDefinitions()) {
			messages.addAll(def.getMessageList());
		}
		return messages;
	}

	public final Message getMessage(String name) {
		int index = name.indexOf(":");
		if (index != -1) {
			name = name.substring(index + 1);
		}
		for (XMLElement msg : getMessageList()) {
			Message message = (Message) msg;
			if (message.getName().equals(name)) {
				return message;
			}
		}
		return null;
	}

	public final PortTypes getPortTypes() {
		return (PortTypes) get("PortTypes");
	}

	public final List<XMLElement> getPortTypeList() {
		List<XMLElement> portTypes = getPortTypes().getXMLElements();
		for (Definitions def : getImportDefinitions()) {
			portTypes.addAll(def.getPortTypeList());
		}
		return portTypes;
	}

	public final PortType getPortType(String name) {
		int index = name.indexOf(":");
		if (index != -1) {
			name = name.substring(index + 1);
		}
		for (XMLElement pt : getPortTypeList()) {
			PortType portType = (PortType) pt;
			if (portType.getName().equals(name)) {
				return portType;
			}
		}
		return null;
	}

	public final List<XMLElement> getOperations() {
		List<XMLElement> operations = new ArrayList<XMLElement>();
		for (XMLElement portType : getPortTypeList()) {
			operations.addAll(((PortType) portType).getOperationList());
		}
		return operations;
	}

	public final Bindings getBindings() {
		return (Bindings) get("Bindings");
	}

	public final List<XMLElement> getBindingList() {
		return getBindings().getXMLElements();
	}

	public final Binding getBinding(String name) {
		int index = name.indexOf(":");
		if (index != -1) {
			name = name.substring(index + 1);
		}
		for (XMLElement b : getBindingList()) {
			Binding binding = (Binding) b;
			if (binding.getName().equals(name)) {
				return binding;
			}
		}
		return null;
	}

	public final Binding getBindingByType(String type) {
		int index = type.indexOf(":");
		if (index != -1) {
			type = type.substring(index + 1);
		}
		for (XMLElement b : getBindingList()) {
			Binding binding = (Binding) b;
			String portType = binding.getPortType();
			index = portType.indexOf(":");
			if (index != -1) {
				portType = portType.substring(index + 1);
			}
			if (portType.equals(type)) {
				return binding;
			}
		}
		return null;
	}

	public String getBindingPrefix(String bindType) {
		if ("http".equals(bindType)) {
			return getNamespacePrefix(WSDLModelConstants.WSDL_HTTP_NS);
		} else if ("soap".equals(bindType)) {
			return getNamespacePrefix(WSDLModelConstants.WSDL_SOAP_NS);
		} else if ("soap12".equals(bindType)) {
			return getNamespacePrefix(WSDLModelConstants.WSDL_SOAP12_NS);
		}
		return "";
	}

	public final Port getPortByPortType(String portType) {
		Binding binding = getBindingByType(portType);
		if (binding != null) {
			for (XMLElement s : getServiceList()) {
				Port port = ((Service) s).getPortByBinding(binding.getName());
				if (port != null) {
					return port;
				}
			}
		}
		return null;
	}

	public String getSOAPBindingPrefix() {
		return getNamespacePrefix(WSDLModelConstants.WSDL_SOAP_NS);
	}

	public String getSOAP12BindingPrefix() {
		return getNamespacePrefix(WSDLModelConstants.WSDL_SOAP12_NS);
	}

	public String getHTTPBindingPrefix() {
		return getNamespacePrefix(WSDLModelConstants.WSDL_HTTP_NS);
	}

	public String getMIMEBindingPrefix() {
		return getNamespacePrefix(WSDLModelConstants.WSDL_MIME_NS);
	}

	public final Services getServices() {
		return (Services) get("Services");
	}

	public final List<XMLElement> getServiceList() {
		return getServices().getXMLElements();
	}

	public void resetNamespace() {
		namespaces = new LinkedHashMap<String, String>();
		namespaces.put(WSDLModelConstants.WSDL_SOAP_NS, "soap");
		namespaces.put(WSDLModelConstants.WSDL_SOAP12_NS, "soap12");
		namespaces.put(WSDLModelConstants.WSDL_HTTP_NS, "http");
		namespaces.put(WSDLModelConstants.WSDL_MIME_NS, "mime");
		namespaces.put(XMLConstants.XMLNS_XSI, "xsi");
		namespaces.put(XMLConstants.XMLNS_XSD, "xsd");
		namespaces.put(XMLConstants.YAOQIANG_NS, "yaoqiang");
	}

}
