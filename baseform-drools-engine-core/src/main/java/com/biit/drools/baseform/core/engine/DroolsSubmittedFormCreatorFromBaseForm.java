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
import com.biit.form.submitted.ISubmittedCategory;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.ISubmittedGroup;
import com.biit.form.submitted.ISubmittedObject;
import com.biit.form.submitted.ISubmittedQuestion;

import java.util.List;

public class DroolsSubmittedFormCreatorFromBaseForm {

    private ISubmittedForm submittedForm;

    public DroolsSubmittedFormCreatorFromBaseForm(BaseForm submittedBaseForm) {
        createDroolsSubmittedForm(submittedBaseForm);
    }


    public void createDroolsSubmittedForm(BaseForm form) {
        setSubmittedForm(new DroolsSubmittedForm("", form.getLabel()));
        createSubmittedFromStructure(form, getSubmittedForm());
    }

    private void createSubmittedFromStructure(TreeObject treeObject, ISubmittedObject parent) {
        for (TreeObject child : treeObject.getChildren()) {
            if (child instanceof BaseCategory) {
                final ISubmittedObject droolsCategory = createCategory(parent, child.getName());
                createSubmittedFromStructure(child, droolsCategory);
            } else if (child instanceof BaseGroup) {
                final ISubmittedObject droolsGroup = createGroup(parent, child.getName());
                createSubmittedFromStructure(child, droolsGroup);
            } else if (child instanceof BaseQuestionWithValue) {
                final List<String> answers = ((BaseQuestionWithValue) child).getQuestionValues();
                if (answers != null && !answers.isEmpty()) {
                    answers.forEach(answer -> {
                        final ISubmittedQuestion question = (ISubmittedQuestion) createQuestion(parent, child.getName());
                        question.addAnswer(answer);
                    });
                }
            }
        }
    }

    private ISubmittedObject createCategory(ISubmittedObject parent, String tag) {
        final ISubmittedCategory category = new DroolsSubmittedCategory(tag);
        parent.addChild(category);
        return category;
    }

    private ISubmittedObject createGroup(ISubmittedObject parent, String tag) {
        final ISubmittedGroup group = new DroolsSubmittedGroup(tag);
        parent.addChild(group);
        return group;
    }

    private ISubmittedObject createQuestion(ISubmittedObject parent, String tag) {
        final ISubmittedQuestion question = new DroolsSubmittedQuestion(tag);
        parent.addChild(question);
        return question;
    }

    public ISubmittedForm getSubmittedForm() {
        return submittedForm;
    }

    private void setSubmittedForm(ISubmittedForm submittedForm) {
        this.submittedForm = submittedForm;
    }
}
