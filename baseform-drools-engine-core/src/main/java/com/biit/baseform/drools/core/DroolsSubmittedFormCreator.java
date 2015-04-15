package com.biit.baseform.drools.core;

import java.util.List;

import com.biit.drools.form.DroolsForm;
import com.biit.drools.form.DroolsSubmittedCategory;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.drools.form.DroolsSubmittedGroup;
import com.biit.drools.form.DroolsSubmittedQuestion;
import com.biit.form.BaseCategory;
import com.biit.form.BaseForm;
import com.biit.form.BaseGroup;
import com.biit.form.BaseQuestionWithValue;
import com.biit.form.TreeObject;
import com.biit.form.submitted.ISubmittedCategory;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.ISubmittedGroup;
import com.biit.form.submitted.ISubmittedObject;
import com.biit.form.submitted.ISubmittedQuestion;

public class DroolsSubmittedFormCreator {

	private ISubmittedForm submittedForm;

	public DroolsSubmittedFormCreator(BaseForm submittedBaseForm) {
		createDroolsSubmittedForm(submittedBaseForm);
	};

	public void createDroolsSubmittedForm(BaseForm form) {
		ISubmittedForm droolsSubmittedForm = new DroolsSubmittedForm(form.getLabel(), form.getVersion().toString());
		createSubmittedFromStructure(form, droolsSubmittedForm);
		setSubmittedForm(new DroolsForm(droolsSubmittedForm));
	}

	private void createSubmittedFromStructure(TreeObject treeObject, ISubmittedObject parent) {
		for (TreeObject child : treeObject.getChildren()) {
			if (child instanceof BaseCategory) {
				ISubmittedObject droolsCategory = createCategory(parent, child.getName());
				createSubmittedFromStructure(child, droolsCategory);
			} else if (child instanceof BaseGroup) {
				ISubmittedObject droolsGroup = createGroup(parent, child.getName());
				createSubmittedFromStructure(child, droolsGroup);
			} else if (child instanceof BaseQuestionWithValue) {
				ISubmittedQuestion question = (ISubmittedQuestion) createQuestion(parent, child.getName());
				setAnswer(question, ((BaseQuestionWithValue) child).getQuestionValues());
			}
		}
	}

	private ISubmittedObject createCategory(ISubmittedObject parent, String tag) {
		ISubmittedCategory category = new DroolsSubmittedCategory(tag);
		category.setParent(parent);
		return category;
	}

	private ISubmittedObject createGroup(ISubmittedObject parent, String tag) {
		ISubmittedGroup group = new DroolsSubmittedGroup(tag);
		group.setParent(parent);
		return group;
	}

	private ISubmittedObject createQuestion(ISubmittedObject parent, String tag) {
		ISubmittedQuestion question = new DroolsSubmittedQuestion(tag);
		question.setParent(parent);
		return question;
	}

	private void setAnswer(ISubmittedQuestion question, List<String> answers) {
		if (answers != null && !answers.isEmpty()) {
			String answer = answers.get(0);
			if (answers.size() > 1) {
				for (int i = 1; i < answers.size(); i++) {
					answer += " " + answers.get(i);
				}
			}
			question.setAnswer(answer);
		}
	}

	public ISubmittedForm getSubmitedForm() {
		return submittedForm;
	}

	private void setSubmittedForm(ISubmittedForm submittedForm) {
		this.submittedForm = submittedForm;
	}
}
