package com.biit.drools.baseform.core.engine;

import com.biit.drools.form.DroolsSubmittedCategory;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.drools.form.DroolsSubmittedGroup;
import com.biit.drools.form.DroolsSubmittedQuestion;
import com.biit.form.submitted.ISubmittedCategory;
import com.biit.form.submitted.ISubmittedForm;
import com.biit.form.submitted.ISubmittedGroup;
import com.biit.form.submitted.ISubmittedObject;
import com.biit.form.submitted.ISubmittedQuestion;
import com.biit.form.submitted.implementation.SubmittedForm;

import java.util.Set;

public class DroolsSubmittedFormCreatorFromSubmittedForm {

    private ISubmittedForm submittedForm;

    public DroolsSubmittedFormCreatorFromSubmittedForm(SubmittedForm submittedBaseForm) {
        createDroolsSubmittedForm(submittedBaseForm);
    }

    public void createDroolsSubmittedForm(SubmittedForm form) {
        setSubmittedForm(new DroolsSubmittedForm("", form.getTag()));
        createSubmittedFromStructure(form, getSubmittedForm());
    }

    private void createSubmittedFromStructure(ISubmittedObject submittedObject, ISubmittedObject parent) {
        for (ISubmittedObject child : submittedObject.getChildren()) {
            if (child instanceof DroolsSubmittedCategory) {
                final ISubmittedObject droolsCategory = createCategory(parent, child.getTag());
                createSubmittedFromStructure(child, droolsCategory);
            } else if (child instanceof DroolsSubmittedGroup) {
                final ISubmittedObject droolsGroup = createGroup(parent, child.getTag());
                createSubmittedFromStructure(child, droolsGroup);
            } else if (child instanceof DroolsSubmittedQuestion) {
                final Set<String> answers = ((DroolsSubmittedQuestion) child).getAnswers();
                answers.forEach(answer -> {
                    final ISubmittedQuestion question = (ISubmittedQuestion) createQuestion(parent, child.getTag());
                    question.addAnswer(answer);
                });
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
