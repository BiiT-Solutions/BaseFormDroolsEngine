package com.biit.drools.baseform.core;

import com.biit.drools.form.DroolsSubmittedCategory;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.drools.form.DroolsSubmittedGroup;
import com.biit.drools.form.DroolsSubmittedQuestion;
import com.biit.form.entity.*;
import com.biit.form.submitted.*;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.form.submitted.implementation.SubmittedObject;

import java.util.List;
import java.util.Set;

public class DroolsSubmittedFormCreatorFromSubmittedForm {

    private ISubmittedForm submittedForm;

    public DroolsSubmittedFormCreatorFromSubmittedForm(SubmittedForm submittedBaseForm) {
        createDroolsSubmittedForm(submittedBaseForm);
    }

    ;

    public void createDroolsSubmittedForm(SubmittedForm form) {
        setSubmittedForm(new DroolsSubmittedForm("", form.getTag()));
        createSubmittedFromStructure(form, getSubmittedForm());
    }

    private void createSubmittedFromStructure(ISubmittedObject submittedObject, ISubmittedObject parent) {
        for (ISubmittedObject child : submittedObject.getChildren()) {
            if (child instanceof DroolsSubmittedCategory) {
                ISubmittedObject droolsCategory = createCategory(parent, child.getTag());
                createSubmittedFromStructure(child, droolsCategory);
            } else if (child instanceof DroolsSubmittedGroup) {
                ISubmittedObject droolsGroup = createGroup(parent, child.getTag());
                createSubmittedFromStructure(child, droolsGroup);
            } else if (child instanceof DroolsSubmittedQuestion) {
                Set<String> answers = ((DroolsSubmittedQuestion) child).getAnswers();
                answers.forEach(answer -> {
                    ISubmittedQuestion question = (ISubmittedQuestion) createQuestion(parent, child.getTag());
                    question.addAnswer(answer);
                });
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

    public ISubmittedForm getSubmittedForm() {
        return submittedForm;
    }

    private void setSubmittedForm(ISubmittedForm submittedForm) {
        this.submittedForm = submittedForm;
    }
}
