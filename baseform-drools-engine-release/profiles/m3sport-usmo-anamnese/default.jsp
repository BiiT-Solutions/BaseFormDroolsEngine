<%@ page language="java" contentType="text/html; charset=iso-8859-1"
	pageEncoding="iso-8859-1"%>

<%@ page import="java.util.*"%>
<%@ page import="java.io.IOException"%>
<%@ page import="com.biit.orbeon.drools.core.OrbeonDroolsRulesManager"%>
<%@ page import="com.biit.form.submitted.*"%>
<%@ page import="com.biit.abcd.persistence.entity.globalvariables.GlobalVariable"%>
<%@ page import="com.biit.abcd.core.drools.facts.inputform.SubmittedForm"%>
<%@ page import="com.biit.abcd.core.drools.facts.inputform.DroolsForm"%>
<%@ page import="com.biit.abcd.core.drools.json.globalvariables.JSonConverter" %>
<%@ page import="com.biit.abcd.core.drools.json.globalvariables.JSonConverter" %>
<%@ page import="com.biit.orbeon.form.*" %>
<%@ page import="com.biit.abcd.core.drools.facts.inputform.interfaces.ISubmittedFormElement" %>
<%@ page import="com.biit.form.importer.OrbeonElementTranslator" %>


<%
String orbeonApplicationName = "WebForms";
String orbeonFormName = "Preview_De_Haagse_Passage_v5_ABCD";
String orbeonDocumentId = "4e5419027e8bef85c100ebf6c326a98b7da90467";

String orbeonServer = "localhost";
int orbeonPort = 8080;
String orbeonProtocol = "http";

String droolsFile = "rules/droolsRules_v1.drl";
String globalVariableFile = "rules/globalVariables_v1.json";

	ISubmittedForm resultForm = OrbeonDroolsRulesManager.updateDroolsRules(droolsFile, globalVariableFile,
			orbeonApplicationName, orbeonFormName, orbeonDocumentId); 
			
	ISubmittedObject category = ((DroolsForm)resultForm).getSubmittedForm().getChild(ICategory.class, "ADL");
	out.println(category.getTag()+"<br>");
	

	if(resultForm != null){
		out.println(resultForm.getName()+"<br>");
		out.println(resultForm.getApplicationName()+"<br>");
		out.println(resultForm.getId()+"<br>");
		
		HashMap<Object, HashMap<String, Object>> formVariables = ((DroolsForm)resultForm).getSubmittedForm().getFormVariables();
		
		//Sort elements.
		List<ISubmittedObject> formObjects = new ArrayList<ISubmittedObject>();
		for(Object treeObject : formVariables.keySet()){
			formObjects.add((ISubmittedObject)treeObject);
		}
		Collections.sort(formObjects);
		
		//Get real labels of elements.
		OrbeonElementTranslator elementTranslator = new OrbeonElementTranslator(orbeonProtocol, orbeonServer, orbeonPort, orbeonApplicationName, orbeonFormName);	
		elementTranslator.setLabels(resultForm);
		
		
		//Show elements.
		for(Object treeObject : formObjects){
			for(String varName : formVariables.get(treeObject).keySet()){
				//Show element by XML tag
				out.println(treeObject.toString()+" --> "+varName + " = " + formVariables.get(treeObject).get(varName)+"<br>");	
				
				//Show element by Label.
				out.println(((ISubmittedObject)treeObject).getText()+" --> "+varName + " = " + formVariables.get(treeObject).get(varName)+"<br>");					
			}
		}
	}
	
	out.println("Form (MogelijkOnvoldoendeRegie): "+((DroolsForm)resultForm).getSubmittedForm().getVariableValue("MogelijkOnvoldoendeRegie") + "<br>");	
	out.println("Huiselijkerelaties (CategorieScore): " + ((ISubmittedFormElement)((DroolsForm)resultForm).getSubmittedForm().getChild(ICategory.class, "Huiselijkerelaties")).getVariableValue("CategorieScore")+ "<br>");	
	
	
%>

