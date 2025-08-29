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
package org.yaoqiang.model.bpmn.elements.core.infrastructure;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLConstants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.bpmn.BPMNModelConstants;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.artifacts.Category;
import org.yaoqiang.model.bpmn.elements.artifacts.CategoryValue;
import org.yaoqiang.model.bpmn.elements.bpmndi.BPMNDiagram;
import org.yaoqiang.model.bpmn.elements.bpmndi.BPMNDiagrams;
import org.yaoqiang.model.bpmn.elements.choreography.Choreography;
import org.yaoqiang.model.bpmn.elements.collaboration.Collaboration;
import org.yaoqiang.model.bpmn.elements.collaboration.MessageFlow;
import org.yaoqiang.model.bpmn.elements.collaboration.Participant;
import org.yaoqiang.model.bpmn.elements.core.common.BPMNError;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.common.Message;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerEntity;
import org.yaoqiang.model.bpmn.elements.core.common.PartnerRole;
import org.yaoqiang.model.bpmn.elements.core.common.Resource;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.Extensions;
import org.yaoqiang.model.bpmn.elements.core.foundation.Relationships;
import org.yaoqiang.model.bpmn.elements.core.foundation.RootElements;
import org.yaoqiang.model.bpmn.elements.core.service.Interface;
import org.yaoqiang.model.bpmn.elements.core.service.Operation;
import org.yaoqiang.model.bpmn.elements.events.Escalation;
import org.yaoqiang.model.bpmn.elements.events.EventDefinition;
import org.yaoqiang.model.bpmn.elements.events.Signal;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.GlobalTask;
import org.yaoqiang.model.bpmn.elements.process.data.DataStore;
import org.yaoqiang.model.dmn.DMNModelUtils;
import org.yaoqiang.model.dmn.elements.Decision;
import org.yaoqiang.model.elements.Import;
import org.yaoqiang.model.elements.Imports;
import org.yaoqiang.model.util.XMLModelUtils;
import org.yaoqiang.model.wsdl.WSDLModelUtils;
import org.yaoqiang.model.wsdl.elements.Fault;
import org.yaoqiang.model.wsdl.elements.PortType;
import org.yaoqiang.model.xsd.elements.ComplexType;
import org.yaoqiang.model.xsd.elements.Schema;

/**
 * Definitions
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Definitions extends BaseElement {

	private static final long serialVersionUID = 8157094629298601195L;

	protected LinkedHashMap<String, String> namespaces;

	protected Map<String, Set<XMLElement>> importedElements = new HashMap<String, Set<XMLElement>>();

	protected Map<String, Set<XMLElement>> importedElementsByNamespace = new HashMap<String, Set<XMLElement>>();

	protected Set<String> types;

	protected Set<String> extTypes;

	protected Map<String, Set<String>> extTypeMap = new HashMap<String, Set<String>>();

	private String description = "";

	public Definitions() {
		super(null, "definitions");
		setNamespace(BPMNModelConstants.BPMN_SEMANTIC_MODEL_NS);
		resetNamespace();
		resetTypes();
		extTypes = new HashSet<String>();
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new XMLAttribute(this, "targetNamespace"));
		add(new XMLAttribute(this, "expressionLanguage", "http://www.w3.org/1999/XPath"));
		add(new XMLAttribute(this, "typeLanguage", "http://www.w3.org/2001/XMLSchema"));
		add(new XMLAttribute(this, "exporter"));
		add(new XMLAttribute(this, "exporterVersion"));
		add(new Imports(this));
		add(new Extensions(this));
		add(new RootElements(this));
		add(new BPMNDiagrams(this));
		add(new Relationships(this));
	}

	public final String getName() {
		return get("name").toValue();
	}

	public Map<String, String> getNamespaces() {
		return namespaces;
	}

	public final String getTargetNamespacePrefix() {
		return getNamespacePrefix(getTargetNamespace());
	}

	public final String getNamespacePrefix(String namespace) {
		return namespaces.get(namespace);
	}

	public final String getNamespace(String prefix) {
		for (Entry<String, String> n : namespaces.entrySet()) {
			if (n.getValue().equals(prefix)) {
				return n.getKey();
			}
		}
		return "";
	}

	public final String removeNamespace(String namespace) {
		return namespaces.remove(namespace);
	}

	public final boolean hasNamespacePrefix(String prefix) {
		return namespaces.containsValue(prefix);
	}

	public final void addNamespace(String namespace, String prefix) {
		namespaces.put(namespace, prefix);
	}

	public final void changeNamespace(String old_namespace, String new_namespace) {
		String prefix = namespaces.remove(old_namespace);
		if (prefix != null) {
			namespaces.put(new_namespace, prefix);
		}
	}

	public final String addUnknownNamespace(String prefix) {
		String namespace = BPMNModelConstants.ADDITIONAL_NAMESPACES.get(prefix);
		if (namespace == null) {
			namespace = "change me ";
			int n = 1;
			while (namespaces.containsKey(namespace + n)) {
				n++;
			}
			namespace += n;
		}

		namespaces.put(namespace, prefix);
		return namespace;
	}

	public final String addNamespace(String namespace) {
		String prefix = null;
		if (!namespaces.containsKey(namespace)) {
			String name = "ns";
			int n = 1;
			while (namespaces.containsValue(name + n)) {
				n++;
			}
			prefix = name + n;
			namespaces.put(namespace, prefix);
		} else {
			prefix = namespaces.get(namespace);
		}
		return prefix;
	}

	public final String getTargetNamespace() {
		return get("targetNamespace").toValue();
	}

	public final String getExpressionLanguage() {
		return get("expressionLanguage").toValue();
	}

	public final String getTypeLanguage() {
		return get("typeLanguage").toValue();
	}

	public final String getExporter() {
		return get("exporter").toValue();
	}

	public final String getExporterVersion() {
		return get("exporterVersion").toValue();
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Set<String> getTypes() {
		return types;
	}

	public Set<String> getExtTypes() {
		return extTypes;
	}

	public Set<String> getExtTypes(String extensionOf) {
		Set<String> types = new HashSet<String>();
		for (Entry<String, Set<String>> e : extTypeMap.entrySet()) {
			if (e.getValue().contains(extensionOf)) {
				types.add(e.getKey());
			}
		}
		return types;
	}

	public final RootElements getRootElements() {
		return (RootElements) get("rootElements");
	}

	public final List<XMLElement> getRootElementList() {
		return getRootElements().getXMLElements();
	}

	public final Imports getImports() {
		return (Imports) get("imports");
	}

	public final List<XMLElement> getImportList() {
		return getImports().getXMLElements();
	}

	public final void initImportedElements(String parentLocation) {
		for (XMLElement el : getImportList()) {
			Import i = (Import) el;
			String location = i.getLocation();
			String namespace = i.getNamespace();
			String type = i.getImportType();
			if (!new File(location).exists()) {
				if (!location.startsWith("http") && !location.startsWith("ftp")) {
					location = parentLocation.isEmpty() ? location : parentLocation + File.separator + location;
					File importedFile = new File(location);
					if (importedFile.exists()) {
						i.setImportedFile(importedFile);
					} else {
						continue;
					}
				}
			}
			XMLElement importedModel = null;
			if (XMLModelUtils.isXSDFile(type)) {
				Schema schema = XMLModelUtils.parseSchema(location);
				importedModel = schema;
				addImportedElement(location, namespace, schema);
			} else if (XMLModelUtils.isDMNFile(type)) {
				org.yaoqiang.model.dmn.elements.Definitions dmnModel = DMNModelUtils.parseDMN(location);
				String parent = "";
				File parentFile = new File(location);
				if (parentFile.exists()) {
					parent = parentFile.getParent();
				}
				dmnModel.initImportedElements(parent);
				importedModel = dmnModel;
				addImportedElement(location, namespace, dmnModel);
			} else if (XMLModelUtils.isBPMNFile(type)) {
				Definitions bpmnModel = BPMNModelUtils.parseBPMN(location);
				String parent = "";
				File parentFile = new File(location);
				if (parentFile.exists()) {
					parent = parentFile.getParent();
				}
				bpmnModel.initImportedElements(parent);
				importedModel = bpmnModel;
				addImportedElement(location, namespace, bpmnModel);
			} else if (XMLModelUtils.isWSDL11File(type)) {
				org.yaoqiang.model.wsdl.elements.Definitions wsdlModel = WSDLModelUtils.parseWSDL(location);
				importedModel = wsdlModel;
				addImportedElement(location, namespace, wsdlModel);
			} else if (XMLModelUtils.isWSDL20File(type)) {
				// TODO:
			}
			i.setImportedModel(importedModel);
		}
	}

	public final void initImportedElements(Map<String, XMLElement> importedElements) {
		for (XMLElement el : getImportList()) {
			Import i = (Import) el;
			String namespace = i.getNamespace();
			String location = i.getLocation();
			String type = i.getImportType();
			XMLElement importedElement = null;
			if (!location.startsWith("http") && !location.startsWith("ftp")) {
				importedElement = importedElements.get(namespace);
			}
			if (importedElement != null) {
				for (Entry<String, XMLElement> entry : importedElements.entrySet()) {
					if (entry.getValue() == importedElement) {
						if (entry.getKey().endsWith(location)) {
							location = entry.getKey();
							break;
						}
					}
				}

				if (XMLModelUtils.isBPMNFile(type)) {
					((Definitions) importedElement).initImportedElements(importedElements);
				} else if (XMLModelUtils.isDMNFile(type)) {
					((org.yaoqiang.model.dmn.elements.Definitions) importedElement).initImportedElements(importedElements);
				}
				addImportedElement(location, namespace, importedElement);
			} else {// http or ftp location
				if (XMLModelUtils.isXSDFile(type)) {
					Schema schema = XMLModelUtils.parseSchema(location);
					importedElement = schema;
					addImportedElement(location, namespace, schema);
				} else if (XMLModelUtils.isDMNFile(type)) {
					org.yaoqiang.model.dmn.elements.Definitions dmnModel = DMNModelUtils.parseDMN(location);
					String parent = "";
					File parentFile = new File(location);
					if (parentFile.exists()) {
						parent = parentFile.getParent();
					}
					dmnModel.initImportedElements(parent);
					importedElement = dmnModel;
					addImportedElement(location, namespace, dmnModel);
				} else if (XMLModelUtils.isBPMNFile(type)) {
					Definitions bpmnModel = BPMNModelUtils.parseBPMN(location);
					String parent = "";
					File parentFile = new File(location);
					if (parentFile.exists()) {
						parent = parentFile.getParent();
					}
					bpmnModel.initImportedElements(parent);
					importedElement = bpmnModel;
					addImportedElement(location, namespace, bpmnModel);
				} else if (XMLModelUtils.isWSDL11File(type)) {
					org.yaoqiang.model.wsdl.elements.Definitions wsdlModel = WSDLModelUtils.parseWSDL(location);
					importedElement = wsdlModel;
					addImportedElement(location, namespace, wsdlModel);
				} else if (XMLModelUtils.isWSDL20File(type)) {
					// TODO:
				}
			}
			i.setImportedModel(importedElement);
		}
	}

	public final String addImportedElement(String location, String namespace, XMLElement element) {
		Set<XMLElement> elements = importedElementsByNamespace.get(namespace);
		if (elements == null) {
			elements = new HashSet<XMLElement>();
			importedElementsByNamespace.put(namespace, elements);
		}
		elements.add(element);

		elements = importedElements.get(location);
		if (elements == null) {
			elements = new HashSet<XMLElement>();
			importedElements.put(location, elements);
		}
		elements.add(element);

		String prefix = addNamespace(namespace);
		Set<String> types = getImportedElementTypes(prefix, element);
		if (XMLModelUtils.isExtensionSchema(element)) {
			addExtTypes(types, (Schema) element);
			return prefix;
		}
		addTypes(types);
		for (String type : types) {
			boolean isCollection = false;
			if (element instanceof Schema) {
				ComplexType ct = ((Schema) element).getComplexType(type);
				if (ct != null) {
					isCollection = ct.isCollectionContainer();
				}
			}
			String itemId = addItemDefinition(type, isCollection);
			if (element instanceof org.yaoqiang.model.wsdl.elements.Definitions) {
				addMessage(itemId, type);
			}
		}
		if (element instanceof org.yaoqiang.model.wsdl.elements.Definitions) {
			addInterfaces(prefix, (org.yaoqiang.model.wsdl.elements.Definitions) element);
			for (Schema schema : ((org.yaoqiang.model.wsdl.elements.Definitions) element).getSchemas()) {
				addImportedElement(location, schema.getTargetNamespace(), schema);
			}
		}
		return prefix;
	}

	public final String removeImportedElement(Import _import) {
		String prefix = null;
		importedElementsByNamespace.remove(_import.getNamespace());
		if (_import.getImportedFile() == null) {
			return prefix;
		}
		Set<XMLElement> elements = importedElements.remove(_import.getImportedFile().getAbsolutePath());
		if (elements != null) {
			for (XMLElement element : elements) {
				if (element instanceof org.yaoqiang.model.wsdl.elements.Definitions) {
					prefix = namespaces.remove(((org.yaoqiang.model.wsdl.elements.Definitions) element).getTargetNamespace());
				} else if (element instanceof Schema) {
					prefix = namespaces.remove(((Schema) element).getTargetNamespace());
				}
				if (prefix != null) {
					Set<String> types = getImportedElementTypes(prefix, element);
					if (XMLModelUtils.isExtensionSchema(element)) {
						removeExtTypes(types);
						continue;
					}
					removeTypes(types);
					for (String type : types) {
						String itemId = removeItemDefinition(type);
						removeMessage(itemId);
						removeError(itemId);
					}
					if (element instanceof org.yaoqiang.model.wsdl.elements.Definitions) {
						removeInterfaces(prefix, (org.yaoqiang.model.wsdl.elements.Definitions) element);
					}
				}
			}
		}
		return prefix;
	}

	public final Set<String> getImportedElementTypes(String prefix, XMLElement element) {
		Set<String> typeList = new HashSet<String>();
		if (element instanceof Schema) {
			Schema schema = (Schema) element;
			for (String type : schema.getComplexTypeNameList()) {
				typeList.add(prefix + ":" + type);
			}
			for (String type : schema.getSimpleTypeNameList()) {
				typeList.add(prefix + ":" + type);
			}
		} else if (element instanceof org.yaoqiang.model.wsdl.elements.Definitions) {
			org.yaoqiang.model.wsdl.elements.Definitions wsdlModel = (org.yaoqiang.model.wsdl.elements.Definitions) element;
			for (XMLElement el : wsdlModel.getMessageList()) {
				typeList.add(prefix + ":" + ((org.yaoqiang.model.wsdl.elements.Message) el).getName());
			}
		} else {
			// TODO:
		}
		return typeList;
	}

	public final Map<String, Set<XMLElement>> getImportedElements() {
		return importedElements;
	}

	public final Map<String, Set<XMLElement>> getImportedElementsByNamespace() {
		return importedElementsByNamespace;
	}

	public final Map<String, Definitions> getImportedBPMNModels() {
		Map<String, Definitions> bpmnModels = new HashMap<String, Definitions>();
		for (Entry<String, Set<XMLElement>> importedElement : importedElements.entrySet()) {
			String location = importedElement.getKey();
			File file = new File(location);
			if (file.exists()) {
				location = file.getName();
			}
			for (XMLElement el : importedElement.getValue()) {
				if (el instanceof Definitions) {
					bpmnModels.put(location, (Definitions) el);
				}
			}
		}
		return bpmnModels;
	}

	public final Map<String, org.yaoqiang.model.dmn.elements.Definitions> getImportedDMNModels() {
		Map<String, org.yaoqiang.model.dmn.elements.Definitions> dmnModels = new HashMap<String, org.yaoqiang.model.dmn.elements.Definitions>();
		for (Entry<String, Set<XMLElement>> importedElement : importedElements.entrySet()) {
			String location = importedElement.getKey();
			File file = new File(location);
			if (file.exists()) {
				location = file.getName();
			}
			for (XMLElement el : importedElement.getValue()) {
				if (el instanceof org.yaoqiang.model.dmn.elements.Definitions) {
					dmnModels.put(location, (org.yaoqiang.model.dmn.elements.Definitions) el);
				}
			}
		}
		return dmnModels;
	}

	public final Map<String, Set<String>> getImportedFiles() {
		Map<String, Set<String>> files = new HashMap<String, Set<String>>();
		for (XMLElement el : getImportList()) {
			Import i = (Import) el;
			String location = i.getLocation();
			String ns = i.getNamespace();

			Set<XMLElement> els = getImportedElementsByNamespace().get(ns);
			if (els != null) {
				for (XMLElement e : els) {
					location = getImportedElementLocation(e);
					if (location != null) {
						break;
					}
				}
			}

			String prefix = getNamespacePrefix(ns);
			Set<String> locations = files.get(prefix);
			if (locations == null) {
				locations = new HashSet<String>();
				files.put(prefix, locations);
			}
			locations.add(location);
			Set<XMLElement> elements = importedElements.get(location);
			if (elements != null) {
				for (XMLElement e : elements) {
					String namespace = null;
					if (e instanceof org.yaoqiang.model.wsdl.elements.Definitions) {
						namespace = ((org.yaoqiang.model.wsdl.elements.Definitions) e).getTargetNamespace();
					} else if (e instanceof org.yaoqiang.model.dmn.elements.Definitions) {
						namespace = ((org.yaoqiang.model.dmn.elements.Definitions) e).getNamespace();
					} else if (e instanceof Schema) {
						namespace = ((Schema) e).getTargetNamespace();
					} else if (e instanceof Definitions) {
						namespace = ((Definitions) e).getTargetNamespace();
					}
					String p = getNamespacePrefix(namespace);
					if (!prefix.equals(p)) {
						files.put(p, locations);
					}
				}
			}
		}
		return files;
	}

	public final Set<XMLElement> getImportedElement(String prefix) {
		Set<XMLElement> elements = new HashSet<XMLElement>();
		Set<String> locations = getImportedFiles().get(prefix);
		if (locations != null) {
			for (String l : locations) {
				elements.addAll(importedElements.get(l));
			}
		}
		return elements;
	}

	public final String getImportedBPMNFile(String prefix) {
		Set<String> locations = getImportedFiles().get(prefix);
		if (locations != null) {
			for (String l : locations) {
				Set<XMLElement> elements = importedElements.get(l);
				if (elements != null) {
					for (XMLElement element : elements) {
						if (element instanceof Definitions) {
							return l;
						}
					}
				}
			}
		}
		return null;
	}

	public final Definitions getImportedBPMNModel(String prefix) {
		Set<String> locations = getImportedFiles().get(prefix);
		if (locations != null) {
			for (String l : locations) {
				Set<XMLElement> elements = importedElements.get(l);
				if (elements != null) {
					for (XMLElement element : elements) {
						if (element instanceof Definitions) {
							return (Definitions) element;
						}
					}
				}
			}
		}
		return null;
	}

	public final String getImportedBPMNModelPrefix(Definitions definitions) {
		return getImportedFilePrefix(getImportedElementLocation(definitions));
	}

	public final String getImportedElementLocation(XMLElement element) {
		for (Entry<String, Set<XMLElement>> entry : importedElements.entrySet()) {
			if (entry.getValue().contains(element)) {
				return entry.getKey();
			}
		}
		return null;
	}

	public final String getImportedFilePrefix(String location) {
		for (Entry<String, Set<String>> entry : getImportedFiles().entrySet()) {
			if (entry.getValue().contains(location)) {
				return entry.getKey();
			}
		}
		return null;
	}

	public final String getImportedDMNFile(String prefix) {
		Set<String> locations = getImportedFiles().get(prefix);
		if (locations != null) {
			for (String l : locations) {
				Set<XMLElement> elements = importedElements.get(l);
				if (elements != null) {
					for (XMLElement element : elements) {
						if (element instanceof org.yaoqiang.model.dmn.elements.Definitions) {
							return l;
						}
					}
				}
			}
		}
		return null;
	}

	public final org.yaoqiang.model.dmn.elements.Definitions getImportedDMNModel(String prefix) {
		Set<String> locations = getImportedFiles().get(prefix);
		if (locations != null) {
			for (String l : locations) {
				Set<XMLElement> elements = importedElements.get(l);
				if (elements != null) {
					for (XMLElement element : elements) {
						if (element instanceof org.yaoqiang.model.dmn.elements.Definitions) {
							return (org.yaoqiang.model.dmn.elements.Definitions) element;
						}
					}
				}
			}
		}
		return null;
	}

	public final BaseElement getRootElement(String id) {
		int index = id.indexOf(":");
		if (index != -1) {
			id = id.substring(index + 1);
		}
		return (BaseElement) getRootElements().getCollectionElement(id);
	}

	public String getDiagramName() {
		return "";
	}

	public void setDiagramName(String diagramName) {
	}

	public final BPMNDiagrams getBPMNDiagrams() {
		return (BPMNDiagrams) get("BPMNDiagrams");
	}

	public final BPMNDiagram getFirstBPMNDiagram() {
		if (getBPMNDiagrams().getXMLElements().isEmpty()) {
			return null;
		}
		return (BPMNDiagram) getBPMNDiagrams().getXMLElements().get(0);
	}

	public final String getFirstBPMNDiagramElement() {
		if (getBPMNDiagrams().getXMLElements().isEmpty()) {
			return null;
		}
		return ((BPMNDiagram) getBPMNDiagrams().getXMLElements().get(0)).getBPMNPlane().getBpmnElement();
	}

	public final List<String> getBPMNPlaneElements() {
		List<String> bpmnElements = new ArrayList<String>();
		for (XMLElement d : getBPMNDiagrams().getXMLElements()) {
			bpmnElements.add(((BPMNDiagram) d).getBPMNPlane().getBpmnElement());
		}
		return bpmnElements;
	}

	public final String getBPMNDiagramName(String bpmnElement) {
		for (XMLElement d : getBPMNDiagrams().getXMLElements()) {
			if (bpmnElement.equals(((BPMNDiagram) d).getBPMNPlane().getBpmnElement())) {
				return ((BPMNDiagram) d).getName();
			}
		}
		return "";
	}

	public final List<ItemDefinition> getItemDefinitions() {
		List<ItemDefinition> itemDefinitions = new ArrayList<ItemDefinition>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof ItemDefinition) {
				itemDefinitions.add((ItemDefinition) root);
			}
		}
		Collections.sort(itemDefinitions, new Comparator<ItemDefinition>() {
			public int compare(ItemDefinition id1, ItemDefinition id2) {
				String ref1 = id1.getStructureRef();
				String ref2 = id2.getStructureRef();
				return (int) ref1.compareTo(ref2);
			}

		});
		return itemDefinitions;
	}

	public final List<ItemDefinition> getItemDefinitions(boolean isCollection) {
		List<ItemDefinition> itemDefinitions = new ArrayList<ItemDefinition>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof ItemDefinition && (isCollection == ((ItemDefinition) root).isCollection())) {
				itemDefinitions.add((ItemDefinition) root);
			}
		}
		return itemDefinitions;
	}

	public final String addItemDefinition(String type, boolean isCollection) {
		ItemDefinition itemDefinition = null;
		if (hasItemDefinition(type)) {
			itemDefinition = getItemDefinitionByStructure(type);
		} else {
			itemDefinition = (ItemDefinition) generateRootElement(RootElements.TYPE_ITEM_DEFINITION);
			itemDefinition.setStructureRef(type);
			addRootElement(itemDefinition);
		}
		if (isCollection) {
			itemDefinition.setIsCollection(isCollection);
		}
		return itemDefinition.getId();
	}

	public final String removeItemDefinition(String type) {
		for (ItemDefinition id : getItemDefinitions()) {
			if (id.getStructureRef().equals(type)) {
				removeRootElement(id.getId());
				return id.getId();
			}
		}
		return null;
	}

	public final ItemDefinition getItemDefinitionByStructure(String type) {
		for (ItemDefinition id : getItemDefinitions()) {
			if (id.getStructureRef().equals(type)) {
				return id;
			}
		}
		return null;
	}

	public final boolean hasItemDefinition(String type) {
		for (ItemDefinition id : getItemDefinitions()) {
			if (id.getStructureRef().equals(type)) {
				return true;
			}
		}
		return false;
	}

	public final List<Message> getMessages() {
		List<Message> messages = new ArrayList<Message>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof Message) {
				messages.add((Message) root);
			}
		}
		return messages;
	}

	public final Message getMessage(String id) {
		return (Message) getRootElement(id);
	}

	public Message getMessageByStructure(String type) {
		for (Message msg : getMessages()) {
			String itemId = msg.getItemRef();
			XMLElement item = getRootElement(itemId);
			if (item != null) {
				if (((ItemDefinition) item).getStructureRef().equals(type)) {
					return msg;
				}
			}
		}
		return null;
	}

	public Message getMessageByItem(String itemId) {
		for (Message msg : getMessages()) {
			String id = msg.getItemRef();
			if (id.equals(itemId)) {
				return msg;
			}
		}
		return null;
	}

	public final void addMessage(String itemId, String name) {
		Message message = getMessageByItem(itemId);
		if (message == null) {
			int index = name.indexOf(":");
			if (index != -1) {
				name = name.substring(index + 1);
			}
			message = (Message) generateRootElement(RootElements.TYPE_MESSAGE);
			message.setName(name);
			// message.setItemRef("tns:" + itemDefinition.getId());
			message.setItemRef(itemId);
			addRootElement(message);
		}
	}

	public final void removeMessage(String itemId) {
		for (Message msg : getMessages()) {
			if (msg.getItemRef().equals(itemId)) {
				removeRootElement(msg.getId());
			}
		}
	}

	public final List<XMLElement> getErrors() {
		List<XMLElement> errors = new ArrayList<XMLElement>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof BPMNError) {
				errors.add(root);
			}
		}
		return errors;
	}

	public BPMNError getErrorByStructure(String type) {
		for (XMLElement err : getErrors()) {
			String itemId = ((BPMNError) err).getStructureRef();
			XMLElement item = getRootElement(itemId);
			if (item != null) {
				if (((ItemDefinition) item).getStructureRef().equals(type)) {
					return (BPMNError) err;
				}
			}
		}
		return null;
	}

	public final BPMNError addError(String itemId, String name) {
		int index = name.indexOf(":");
		if (index != -1) {
			name = name.substring(index + 1);
		}
		BPMNError error = (BPMNError) generateRootElement(RootElements.TYPE_ERROR);
		error.setName(name);
		error.setStructureRef(itemId);
		addRootElement(error);
		return error;
	}

	public final void removeError(String itemId) {
		for (XMLElement err : getErrors()) {
			BPMNError error = (BPMNError) err;
			if (error.getStructureRef().equals(itemId)) {
				removeRootElement(error.getId());
			}
		}
	}

	public final List<XMLElement> getSignals() {
		List<XMLElement> errors = new ArrayList<XMLElement>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof Signal) {
				errors.add(root);
			}
		}
		return errors;
	}

	public final List<XMLElement> getEscalations() {
		List<XMLElement> errors = new ArrayList<XMLElement>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof Escalation) {
				errors.add(root);
			}
		}
		return errors;
	}

	public final List<XMLElement> getInterfaces() {
		List<XMLElement> interfaces = new ArrayList<XMLElement>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof Interface) {
				interfaces.add(root);
			}
		}
		return interfaces;
	}

	public final Interface getInterfaceByName(String name) {
		for (XMLElement i : getInterfaces()) {
			Interface _interface = (Interface) i;
			if (_interface.getName().equals(name)) {
				return _interface;
			}
		}
		return null;
	}

	public final Interface addInterface(String prefix, String name) {
		Interface _interface = (Interface) generateRootElement(RootElements.TYPE_INTERFACE);
		_interface.setName(name);
		_interface.setImplementationRef(prefix + ":" + name);
		addRootElement(_interface);
		return _interface;
	}

	public final void removeInterface(String name) {
		for (XMLElement i : getInterfaces()) {
			Interface _interface = (Interface) i;
			if (_interface.getName().equals(name)) {
				removeRootElement(_interface.getId());
			}
		}
	}

	public void addInterfaces(String prefix, org.yaoqiang.model.wsdl.elements.Definitions wsdlModel) {
		for (XMLElement p : wsdlModel.getPortTypeList()) {
			PortType pt = (PortType) p;
			Interface _interface = getInterfaceByName(pt.getName());
			if (_interface == null) {
				_interface = addInterface(prefix, pt.getName());
			}
			for (XMLElement o : pt.getOperationList()) {
				org.yaoqiang.model.wsdl.elements.Operation op = (org.yaoqiang.model.wsdl.elements.Operation) o;
				Operation operation = _interface.getOperationByName(op.getName());
				if (operation == null) {
					operation = _interface.addOperation(prefix, op.getName());
				}
				String input = op.getInput().getMessageName();
				int index = input.indexOf(":");
				if (index != -1) {
					input = input.substring(index + 1);
				}
				input = prefix + ":" + input;
				Message message = getMessageByStructure(input);
				if (message != null) {
					operation.setInMessageRef(message.getId());
				}

				String output = op.getOutput().getMessageName();
				index = output.indexOf(":");
				if (index != -1) {
					output = output.substring(index + 1);
				}
				output = prefix + ":" + output;
				message = getMessageByStructure(output);
				if (message != null) {
					operation.setOutMessageRef(message.getId());
				}

				for (XMLElement f : op.getFaultList()) {
					Fault fault = (Fault) f;
					String msg = fault.getMessageName();
					index = msg.indexOf(":");
					if (index != -1) {
						msg = msg.substring(index + 1);
					}
					msg = prefix + ":" + msg;
					ItemDefinition item = getItemDefinitionByStructure(msg);
					BPMNError error = getErrorByStructure(msg);
					if (error == null && item != null) {
						error = addError(item.getId(), msg);
					}
					operation.addErrorRef(error.getId());
				}
			}
		}
	}

	public void removeInterfaces(String prefix, org.yaoqiang.model.wsdl.elements.Definitions wsdlModel) {
		for (XMLElement p : wsdlModel.getPortTypeList()) {
			PortType pt = (PortType) p;
			removeInterface(pt.getName());
		}
	}

	public final List<XMLElement> getOperations() {
		List<XMLElement> operations = new ArrayList<XMLElement>();
		for (XMLElement _interface : getInterfaces()) {
			operations.addAll(((Interface) _interface).getOperationList());
		}
		return operations;
	}

	public final List<XMLElement> getPartners() {
		List<XMLElement> partners = new ArrayList<XMLElement>();
		partners.addAll(getPartnerEntities());
		partners.addAll(getPartnerRoles());
		return partners;
	}

	public final List<XMLElement> getPartnerEntities() {
		List<XMLElement> partnerEntities = new ArrayList<XMLElement>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof PartnerEntity) {
				partnerEntities.add(root);
			}
		}
		return partnerEntities;
	}

	public final List<XMLElement> getPartnerRoles() {
		List<XMLElement> partnerRoles = new ArrayList<XMLElement>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof PartnerRole) {
				partnerRoles.add(root);
			}
		}
		return partnerRoles;
	}

	public final List<XMLElement> getEventDefinitions(String type) {
		List<XMLElement> eventDefs = new ArrayList<XMLElement>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof EventDefinition && root.toName().startsWith(type)) {
				eventDefs.add(root);
			}
		}
		return eventDefs;
	}

	public final GlobalTask getGlobalTask(String id) {
		BaseElement root = getRootElement(id);
		if (root instanceof GlobalTask) {
			return (GlobalTask) root;
		}
		return null;
	}

	public List<GlobalTask> getGlobalTasks() {
		List<GlobalTask> globalTasks = new ArrayList<GlobalTask>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof GlobalTask) {
				globalTasks.add((GlobalTask) root);
			}
		}
		return globalTasks;
	}

	public List<XMLElement> getGlobalTasks(String type) {
		List<XMLElement> globalTasks = new ArrayList<XMLElement>();
		for (GlobalTask globalTask : getGlobalTasks()) {
			if (globalTask.toName().startsWith(type)) {
				globalTasks.add(globalTask);
			}
		}
		return globalTasks;
	}

	public Set<String> getGlobalTaskIds() {
		Set<String> globalTasks = new HashSet<String>();
		for (XMLElement root : getGlobalTasks()) {
			if (root instanceof GlobalTask) {
				globalTasks.add(((GlobalTask) root).getId());
			}
		}
		return globalTasks;
	}

	public Map<String, String> getGlobalTaskMap(String type) {
		Map<String, String> globalTasks = new HashMap<String, String>();
		for (GlobalTask globalTask : getGlobalTasks()) {
			if (type == null || globalTask.toName().equals(type)) {
				globalTasks.put(globalTask.getId(), globalTask.toString());
			}
		}
		for (Entry<String, Definitions> entry : getImportedBPMNModels().entrySet()) {
			String location = entry.getKey();
			Definitions bpmnModel = entry.getValue();
			String ns = getNamespacePrefix(bpmnModel.getTargetNamespace());
			for (Entry<String, String> globalTaskEntry : bpmnModel.getGlobalTaskMap(type).entrySet()) {
				String p = globalTaskEntry.getValue();
				if (p.equals(globalTaskEntry.getKey())) {
					p = ns + ":" + p;
				}
				p += " [" + location + "]";
				globalTasks.put(ns + ":" + globalTaskEntry.getKey(), p);
			}
		}
		return globalTasks;
	}

	public final GlobalTask createGlobalTask(String type) {
		GlobalTask globalTask = (GlobalTask) generateRootElement(type);
		globalTask.setName("Global Task");
		addRootElement(globalTask);
		return globalTask;
	}

	public final BPMNProcess getProcess(String id) {
		BaseElement root = getRootElement(id);
		if (root instanceof BPMNProcess) {
			return (BPMNProcess) root;
		}
		return null;
	}

	public List<BPMNProcess> getProcesses() {
		List<BPMNProcess> processes = new ArrayList<BPMNProcess>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof BPMNProcess) {
				processes.add((BPMNProcess) root);
			}
		}
		return processes;
	}

	public List<BPMNProcess> getStartingProcesses() {
		List<BPMNProcess> processes = new ArrayList<BPMNProcess>();
		List<String> bpmnElements = getBPMNPlaneElements();
		bpmnElements.remove(getFirstBPMNDiagramElement());
		for (BPMNProcess process : getProcesses()) {
			if (!bpmnElements.contains(process.getId()) && !process.getStartingFlowNodes().isEmpty()) {
				processes.add(process);
			}
		}
		return processes;
	}

	public List<BPMNProcess> getProcesses(Set<String> ids) {
		List<BPMNProcess> processes = new ArrayList<BPMNProcess>();
		for (BPMNProcess process : getProcesses()) {
			if (ids.contains(process.getId())) {
				processes.add(process);
			}
		}
		return processes;
	}

	public Set<String> getStartingProcesseIds() {
		Set<String> processes = new HashSet<String>();
		List<String> bpmnElements = getBPMNPlaneElements();
		bpmnElements.remove(getFirstBPMNDiagramElement());
		for (BPMNProcess process : getProcesses()) {
			if (!bpmnElements.contains(process.getId()) && !process.getStartingFlowNodes().isEmpty()) {
				processes.add(process.getId());
			}
		}
		return processes;
	}

	public Map<String, String> getCallableProcesses() {
		return getCallableProcesses(false);
	}

	public Map<String, String> getCallableProcesses(boolean imported) {
		Map<String, String> processes = new HashMap<String, String>();
		for (BPMNProcess process : getProcesses()) {
			if (BPMNModelUtils.getParticipantByProcessId(process.getId(), this) == null) {
				processes.put(process.getId(), process.toString());
			}
		}
		if (!imported) {
			BPMNProcess process = BPMNModelUtils.getDefaultProcess(this);
			if (process != null) {
				processes.remove(process.getId());
			}
		}
		for (Entry<String, Definitions> entry : getImportedBPMNModels().entrySet()) {
			String location = entry.getKey();
			Definitions bpmnModel = entry.getValue();
			String ns = getNamespacePrefix(bpmnModel.getTargetNamespace());
			for (Entry<String, String> processEntry : bpmnModel.getCallableProcesses(true).entrySet()) {
				String p = processEntry.getValue();
				if (p.equals(processEntry.getKey())) {
					p = ns + ":" + p;
				}
				p += " [" + location + "]";
				processes.put(ns + ":" + processEntry.getKey(), p);
			}
		}
		return processes;
	}

	public Map<String, String> getDecisions() {
		Map<String, String> decisions = new HashMap<String, String>();
		for (Entry<String, org.yaoqiang.model.dmn.elements.Definitions> entry : getImportedDMNModels().entrySet()) {
			String location = entry.getKey();
			org.yaoqiang.model.dmn.elements.Definitions dmnModel = entry.getValue();
			String ns = getNamespacePrefix(dmnModel.getNamespace());
			for (Decision decision : dmnModel.getDecisions()) {
				String d = decision.toString();
				if (d.equals(decision.getId())) {
					d = ns + ":" + d;
				}
				d += " [" + location + "]";
				decisions.put(ns + ":" + decision.getId(), d);
			}
		}
		return decisions;
	}

	public final Operation getOperation(String id) {
		int index = id.indexOf(":");
		if (index != -1) {
			id = id.substring(index + 1);
		}
		for (XMLElement o : getOperations()) {
			Operation operation = (Operation) o;
			if (operation.getId().equals(id)) {
				return operation;
			}
		}
		return null;
	}

	public final EventDefinition getEventDefinition(String id) {
		return (EventDefinition) getRootElement(id);
	}

	public final BPMNError getError(String id) {
		return (BPMNError) getRootElement(id);
	}

	public final Signal getSignal(String id) {
		return (Signal) getRootElement(id);
	}

	public final Escalation getEscalation(String id) {
		return (Escalation) getRootElement(id);
	}

	public final Interface getInterface(String id) {
		return (Interface) getRootElement(id);
	}

	public final List<DataStore> getDataStores() {
		List<DataStore> dataStores = new ArrayList<DataStore>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof DataStore) {
				dataStores.add((DataStore) root);
			}
		}
		return dataStores;
	}

	public final List<XMLElement> getResources() {
		List<XMLElement> resources = new ArrayList<XMLElement>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof Resource) {
				resources.add(root);
			}
		}
		return resources;
	}

	public final DataStore getDataStore(String id) {
		return (DataStore) getRootElement(id);
	}

	public final Resource getResource(String id) {
		return (Resource) getRootElement(id);
	}

	public final List<XMLElement> getCategories() {
		List<XMLElement> categories = new ArrayList<XMLElement>();
		for (XMLElement root : getRootElementList()) {
			if (root instanceof Category) {
				categories.add(root);
			}
		}
		return categories;
	}

	public final Category getCategory(String id) {
		return (Category) getRootElement(id);
	}

	public final List<XMLElement> getAllCategoryValues() {
		List<XMLElement> categoryValues = new ArrayList<XMLElement>();
		for (XMLElement category : getCategories()) {
			categoryValues.addAll(((Category) category).getCategoryValueList());
		}
		return categoryValues;
	}

	public final CategoryValue getCategoryValue(String id) {
		for (XMLElement category : getCategories()) {
			CategoryValue categoryValue = ((Category) category).getCategoryValue(id);
			if (categoryValue != null) {
				return categoryValue;
			}
		}
		return null;
	}

	public final CategoryValue getDefaultCategoryValue() {
		for (XMLElement category : getCategories()) {
			for (XMLElement categoryValue : ((Category) category).getCategoryValueList()) {
				return (CategoryValue) categoryValue;
			}
		}
		return null;
	}

	public final List<XMLElement> getParticipants() {
		Collaboration collaboration = BPMNModelUtils.getCollaboration(this);
		if (collaboration != null) {
			return collaboration.getParticipantList();
		}
		return Collections.emptyList();
	}

	public final Participant getParticipant(String id) {
		int index = id.indexOf(":");
		if (index != -1) {
			id = id.substring(index + 1);
		}
		for (XMLElement part : getParticipants()) {
			Participant participant = (Participant) part;
			if (participant.getId().equals(id)) {
				return participant;
			}
		}
		return null;
	}

	public final Participant getParticipantByProcess(String processId) {
		for (XMLElement part : getParticipants()) {
			Participant participant = (Participant) part;
			if (processId.equals(participant.getProcessRef())) {
				return participant;
			}
		}
		return null;
	}

	public final List<XMLElement> getMessageFlows() {
		Collaboration collaboration = BPMNModelUtils.getCollaboration(this);
		if (collaboration != null) {
			return collaboration.getMessageFlowList();
		}
		return Collections.emptyList();
	}

	public final MessageFlow getMessageFlowByMessage(String messageId) {
		Collaboration collaboration = BPMNModelUtils.getCollaboration(this);
		if (collaboration != null) {
			for (XMLElement messageFlow : collaboration.getMessageFlowList()) {
				if (messageId.equals(((MessageFlow) messageFlow).getMessageRef())) {
					return (MessageFlow) messageFlow;
				}
			}
		}
		return null;
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final void setTargetNamespace(String targetNamespace) {
		set("targetNamespace", targetNamespace);
	}

	public final void setExporter(String exporter) {
		set("exporter", exporter);
	}

	public final void setExporterVersion(String exporterVersion) {
		set("exporterVersion", exporterVersion);
	}

	public final XMLElement generateRootElement(String type) {
		RootElements rootElements = getRootElements();
		rootElements.setType(type);
		XMLElement el = rootElements.generateNewElement();
		return el;
	}

	public final void addType(String type) {
		if (!getTypes().contains(type)) {
			getTypes().add(type);
		}
	}

	public final void addTypes(Collection<String> types) {
		getTypes().addAll(types);
	}

	public final void removeType(String type) {
		getTypes().remove(type);
	}

	public final void removeTypes(Collection<String> types) {
		getTypes().removeAll(types);
	}

	public final void addExtTypes(Collection<String> types, Schema schema) {
		getExtTypes().addAll(types);
		for (String type : types) {
			ComplexType ct = schema.getComplexType(type);
			if (ct != null) {
				XMLExtensionElement appInfo = ct.getAppInfo();
				if (appInfo != null) {
					Set<String> exts = new HashSet<String>();
					for (XMLExtensionElement ext : appInfo.getChildElements("extensionOf")) {
						exts.add(ext.toValue());
					}
					extTypeMap.put(type, exts);
				}
			}
		}
	}

	public final void removeExtTypes(Collection<String> types) {
		getExtTypes().removeAll(types);
		for (String type : extTypeMap.keySet()) {
			if (types.contains(type)) {
				extTypeMap.remove(type);
			}
		}
	}

	public final void addRootElement(XMLElement el) {
		getRootElements().add(el);
	}

	public final XMLElement removeRootElement(String id) {
		return getRootElements().remove(id);
	}

	public final BPMNProcess createProcess(boolean defaultProcess) {
		BPMNProcess process = (BPMNProcess) generateRootElement(RootElements.TYPE_PROCESS);
		// if (defaultProcess) {
		// process.setId("_1");
		// } else {
		// process.setId("P_1");
		// }
		// process.setProcessType(BPMNProcess.ProcessType.Private.toString());
		process.setIsExecutable(true);
		addRootElement(process);
		return process;
	}

	public final Choreography createChoreography() {
		Choreography choreography = (Choreography) generateRootElement(RootElements.TYPE_CHOREOGRAPHY);

		BaseElement rootElement = getRootElement("_1");
		if (rootElement == null) {
			choreography.setId("_1");
		} else if (rootElement instanceof Collaboration) {
			choreography.setId("C_1");
		} else if (rootElement instanceof BPMNProcess) {
			choreography.setId("_1");
		}
		if (rootElement instanceof BPMNProcess || rootElement != null && getRootElement("P_1") != null) {
			if (!(rootElement instanceof BPMNProcess)) {
				rootElement = getRootElement("P_1");
			}
			choreography.addFlowElements(((BPMNProcess) rootElement).getFlowElements());
			choreography.addArtifacts(((BPMNProcess) rootElement).getArtifacts());
			removeRootElement(rootElement.getId());
		}
		addRootElement(choreography);
		return choreography;
	}

	public final Collaboration createCollaboration() {
		Collaboration collaboration = (Collaboration) generateRootElement(RootElements.TYPE_COLLABORATION);
		// collaboration.setId("_1");

		// BaseElement rootElement = (BaseElement) getRootElement("_1");
		// if (rootElement != null) {
		// removeRootElement(rootElement.getId());
		// if (rootElement instanceof BPMNProcess) {
		// rootElement.setId("P_1");
		// } else if (rootElement instanceof Choreography) {
		// rootElement.setId("C_1");
		// }
		// collaboration.addArtifacts(((FlowElementsContainer) rootElement).getArtifacts());
		// addRootElement(rootElement);
		// }

		addRootElement(collaboration);
		return collaboration;
	}

	public final DataStore createDataStore(String name) {
		DataStore dataStore = (DataStore) generateRootElement(RootElements.TYPE_DATASTORE);
		dataStore.setName(name);
		addRootElement(dataStore);
		return dataStore;
	}

	public final Participant addParticipant(String id, String name) {
		Collaboration collaboration = BPMNModelUtils.getCollaboration(this);
		if (collaboration == null) {
			collaboration = createCollaboration();
		}
		return collaboration.addParticipant(id, name);
	}

	public final Participant addParticipantInChoreography(String id, String name) {
		Choreography choreography = null;
		BaseElement rootElement = getRootElement("_1");
		if (rootElement == null || rootElement != null && rootElement instanceof BPMNProcess) {
			choreography = (Choreography) generateRootElement(RootElements.TYPE_COLLABORATION);
			choreography.setId(rootElement.getId());
			if (rootElement != null && rootElement != choreography) {
				removeRootElement(rootElement.getId());
				rootElement.setId("P_1");
				choreography.addArtifacts(((BPMNProcess) rootElement).getArtifacts());
				addRootElement(rootElement);
			}
			addRootElement(choreography);
		} else if (rootElement instanceof Choreography) {
			choreography = (Choreography) rootElement;
		}
		return choreography.addParticipant(id, name);
	}

	public void resetNamespace() {
		namespaces = new LinkedHashMap<String, String>();
		namespaces.put(BPMNModelConstants.BPMN_DI_NS, "bpmndi");
		namespaces.put(BPMNModelConstants.DI_NS, "di");
		namespaces.put(BPMNModelConstants.DC_NS, "dc");
		namespaces.put(XMLConstants.XMLNS_XSI, "xsi");
		namespaces.put(XMLConstants.XMLNS_XSD, "xsd");
		namespaces.put(XMLConstants.YAOQIANG_NS, "yaoqiang");
	}

	public void resetTypes() {
		types = new HashSet<String>();
		String[] types = null;
		String type = getTypeLanguage();
		if (type.equals("http://www.java.com/javaTypes")) {
			types = new String[] { "String", "Boolean", "Integer", "Long", "Double", "Float" };
		}
		if (types != null) {
			addTypes(Arrays.asList(types));
		}

	}

	public void clear() {
		importedElements.clear();
		getImports().clear();
		getRootElements().clear();
		getBPMNDiagrams().clear();
		resetNamespace();
		resetTypes();
		extTypes.clear();
		extTypeMap.clear();
	}

}
