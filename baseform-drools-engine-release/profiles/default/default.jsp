<%@ page language="java" contentType="text/html; charset=iso-8859-1"
	pageEncoding="iso-8859-1"%>

<%@ page import="java.util.*"%>
<%@ page import="com.biit.orbeon.drools.core.OrbeonDroolsRulesManager"%>
<%@ page import="com.biit.orbeon.form.ISubmittedForm"%>
<%@ page
	import="com.biit.abcd.core.drools.facts.inputform.SubmittedForm"%>
<%@ page import="com.biit.abcd.core.drools.facts.inputform.DroolsForm"%>


<%
	String orbeonApplicationName = "WebForms";
	String orbeonFormName = "KidsScreen_v2";
	String orbeonDocumentId = "c3bfe59dc98cd881b68531dfa912c2ea1f7ca878";

	String droolsFile = "rules/droolsRules.drl";
	String globalVariableFile = null;

	ISubmittedForm resultForm = OrbeonDroolsRulesManager.updateDroolsRules(droolsFile, globalVariableFile,
			orbeonApplicationName, orbeonFormName, orbeonDocumentId);

	out.println(resultForm + "<br>");
	if (resultForm != null) {
		out.println(resultForm.getName());
		out.println(resultForm.getApplicationName());
		out.println(resultForm.getId());

		HashMap<Object, HashMap<String, Object>> formVariables = ((DroolsForm) resultForm).getSubmittedForm()
				.getFormVariables();

		for (Object treeObject : formVariables.keySet()) {
			out.println(treeObject.toString());
			for (String varName : formVariables.get(treeObject).keySet()) {
				out.println("\t" + varName + " = " + formVariables.get(treeObject).get(varName) + "<br>");
			}
		}
	}
%>

