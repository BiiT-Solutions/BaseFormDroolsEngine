package com.biit.drools.baseform.core.engine;

import com.biit.drools.form.DroolsSubmittedCategory;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.drools.form.DroolsSubmittedGroup;
import com.biit.drools.form.DroolsSubmittedQuestion;
import com.biit.form.entity.BaseCategory;
import com.biit.form.entity.BaseForm;
import com.biit.form.entity.BaseGroup;
import com.biit.form.entity.BaseQuestionWithValue;
import com.biit.form.entity.TreeObject;
import com.biit.form.result.FormResult;
import com.biit.form.submitted.ISubmittedQuestion;
import com.biit.form.submitted.implementation.SubmittedCategory;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.form.submitted.implementation.SubmittedGroup;
import com.biit.form.submitted.implementation.SubmittedObject;
import com.biit.form.submitted.implementation.SubmittedQuestion;

import java.util.List;

public class DroolsSubmittedFormCreatorFromBaseForm {

    private SubmittedForm submittedForm;

    public DroolsSubmittedFormCreatorFromBaseForm(BaseForm submittedBaseForm) {
        createDroolsSubmittedForm(submittedBaseForm);
    }


    public void createDroolsSubmittedForm(BaseForm form) {
        setSubmittedForm(new DroolsSubmittedForm("", form.getLabel()));
        createSubmittedFromStructure(form, getSubmittedForm());
        if (form instanceof FormResult formResult) {
            getSubmittedForm().setSubmittedBy(formResult.getSubmittedBy());
        }
    }

    private void createSubmittedFromStructure(TreeObject treeObject, SubmittedObject parent) {
        for (TreeObject child : treeObject.getChildren()) {
            if (child instanceof BaseCategory) {
                final SubmittedObject droolsCategory = createCategory(parent, child.getName());
                createSubmittedFromStructure(child, droolsCategory);
            } else if (child instanceof BaseGroup) {
                final SubmittedObject droolsGroup = createGroup(parent, child.getName());
                createSubmittedFromStructure(child, droolsGroup);
            } else if (child instanceof BaseQuestionWithValue) {
                final List<String> answers = ((BaseQuestionWithValue) child).getQuestionValues();
                if (answers != null && !answers.isEmpty()) {
                    final ISubmittedQuestion question = (ISubmittedQuestion) createQuestion(parent, child.getName());
                    answers.forEach(question::addAnswer);
                }
            }
        }
    }

    private SubmittedObject createCategory(SubmittedObject parent, String tag) {
        final SubmittedCategory category = new DroolsSubmittedCategory(tag);
        parent.addChild(category);
        return category;
    }

    private SubmittedObject createGroup(SubmittedObject parent, String tag) {
        final SubmittedGroup group = new DroolsSubmittedGroup(tag);
        parent.addChild(group);
        return group;
    }

    private SubmittedObject createQuestion(SubmittedObject parent, String tag) {
        final SubmittedQuestion question = new DroolsSubmittedQuestion(tag);
        parent.addChild(question);
        return question;
    }

    public SubmittedForm getSubmittedForm() {
        return submittedForm;
    }

    private void setSubmittedForm(SubmittedForm submittedForm) {
        this.submittedForm = submittedForm;
    }
}
