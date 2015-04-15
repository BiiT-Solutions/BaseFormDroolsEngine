<?xml version="1.0" encoding="UTF-8"?>
<%@ page language="java" contentType="text/xml"%>
<%@ page import="java.util.*"%>
<%@ page import="java.util.Map.Entry"%>
<%
	String orbeonApplicationName = "";
	String orbeonFormName = "";
	String orbeonDocumentId = "";

	String droolsFile = "rules/droolsRules_v1.drl";
	String globalVariableFile = "rules/globalVariables_v1.json";

	// Get paramters. 
	Map<String, String[]> parameters = request.getParameterMap();
	try {
		orbeonApplicationName = parameters.get("app")[0];
		orbeonFormName = parameters.get("form")[0];
		orbeonDocumentId = parameters.get("document")[0];
	} catch (Exception e) {
		e.printStackTrace();
	}

	ISubmittedForm resultForm = OrbeonDroolsRulesManager.updateDroolsRules(droolsFile, globalVariableFile,
			orbeonApplicationName, orbeonFormName, orbeonDocumentId);
			out.println("<FormResult>");
	if (resultForm != null) {
		HashMap<Object, HashMap<String, Object>> formVariables = ((DroolsForm) resultForm).getSubmittedForm()
				.getFormVariables();

		for (Entry<Object, HashMap<String, Object>> treeObjectMap : formVariables.entrySet()) {
			treeObjectMap.getKey();
			out.println("\t<"+treeObjectMap.getKey().toString()+">");
			for (Entry<String, Object> variableValue : treeObjectMap.getValue().entrySet()) {
				out.print("\t\t<"+variableValue.getKey().toString()+">");
				out.print(variableValue.getValue().toString());
				out.println("</"+variableValue.getKey().toString()+">");
			}
			out.println("\t</"+treeObjectMap.getKey().toString()+">");
		}
	}
	out.println("</FormResult>");
%>