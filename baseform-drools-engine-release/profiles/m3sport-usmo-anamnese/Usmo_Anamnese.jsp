<%@ page language="java" contentType="text/html; charset=iso-8859-1" pageEncoding="iso-8859-1" %>

<%@ page import="java.util.*"%>
<%@ page import="com.biit.orbeon.drools.core.OrbeonDroolsRulesManager"%>
<%@ page import="com.biit.orbeon.form.ISubmittedForm"%>
<%@ page import="com.biit.abcd.core.drools.facts.inputform.SubmittedForm"%>
<%@ page import="com.biit.abcd.core.drools.facts.inputform.DroolsForm"%>

<html>
<head>
  <title>de Haagse Passage</title>
  <style>
    table,th,td {
      border: 1px solid lightgrey;
      border-collapse: collapse
    }
    table {
      width: 90%;
      margin-left: auto;
      margin-right: auto;
    }
    tr {
      width: 100%;
    }
    th {
      font-style: italic;
      font-weight: bold;
      text-align: left;
    }
    td {
      vertical-align: text-top;
    }
    p.left {
      text-align: left;
    }
    p.bold {
      font-weight: bold;
    }
    p.small {
      font-size: small;
    }
  </style>
</head>
<body>
  <h1>USMO Anamnese</h1>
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

  ISubmittedForm resultForm = OrbeonDroolsRulesManager.updateDroolsRules(droolsFile, globalVariableFile, orbeonApplicationName, orbeonFormName, orbeonDocumentId); 
  if(resultForm!=null) {
	HashMap<Object, HashMap<String, Object>> formVariables = ((DroolsForm)resultForm).getSubmittedForm().getFormVariables();
  	out.println("<h2>Result</h2>"); 
    out.println("Patient score: "+String.format("%.1f",formVariables.get(((DroolsForm)resultForm).getSubmittedForm()).get("formScore"))+"<br/>"); 
  }
  %>

</body>
</html>
