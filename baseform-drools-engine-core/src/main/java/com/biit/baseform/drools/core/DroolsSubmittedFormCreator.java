package com.biit.baseform.drools.core;

import java.util.List;

import com.biit.drools.form.DroolsSubmittedCategory;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.drools.form.DroolsSubmittedGroup;
import com.biit.drools.form.DroolsSubmittedQuestion;
import com.biit.form.entity.BaseCategory;
import com.biit.form.entity.BaseForm;
import com.biit.form.entity.BaseGroup;
import com.biit.form.entity.BaseQuestionWithValue;
import com.biit.form.entity.TreeObject;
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
		setSubmittedForm(new DroolsSubmittedForm(form.getLabel(), form.getVersion().toString()));
		createSubmittedFromStructure(form, getSubmitedForm());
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
				List<String> answers = ((BaseQuestionWithValue) child).getQuestionValues();
				if (answers != null && !answers.isEmpty()) {
					String answer = answers.get(0);
					if (answers.size() > 1) {
						for (int i = 1; i < answers.size(); i++) {
							ISubmittedQuestion question = (ISubmittedQuestion) createQuestion(parent, child.getName());
							question.setAnswer(answers.get(i));
						}
					}
					ISubmittedQuestion question = (ISubmittedQuestion) createQuestion(parent, child.getName());
					question.setAnswer(answer);
				}
			}
		}
	}

	private ISubmittedObject createCategory(ISubmittedObject parent, String tag) {
		ISubmittedCategory category = new DroolsSubmittedCategory(tag);
		parent.addChild(category);
		return category;
	}

	private ISubmittedObject createGroup(ISubmittedObject parent, String tag) {
		ISubmittedGroup group = new DroolsSubmittedGroup(tag);
		parent.addChild(group);
		return group;
	}

	private ISubmittedObject createQuestion(ISubmittedObject parent, String tag) {
		ISubmittedQuestion question = new DroolsSubmittedQuestion(tag);
		parent.addChild(question);
		return question;
	}

	public ISubmittedForm getSubmitedForm() {
		return submittedForm;
	}

	private void setSubmittedForm(ISubmittedForm submittedForm) {
		this.submittedForm = submittedForm;
	}
}
