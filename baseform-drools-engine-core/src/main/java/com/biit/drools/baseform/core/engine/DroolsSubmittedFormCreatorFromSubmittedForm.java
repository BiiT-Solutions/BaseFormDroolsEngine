package com.biit.drools.baseform.core.engine;

import com.biit.drools.form.DroolsSubmittedCategory;
import com.biit.drools.form.DroolsSubmittedForm;
import com.biit.drools.form.DroolsSubmittedGroup;
import com.biit.drools.form.DroolsSubmittedQuestion;
import com.biit.form.submitted.ISubmittedQuestion;
import com.biit.form.submitted.implementation.SubmittedCategory;
import com.biit.form.submitted.implementation.SubmittedForm;
import com.biit.form.submitted.implementation.SubmittedGroup;
import com.biit.form.submitted.implementation.SubmittedObject;
import com.biit.form.submitted.implementation.SubmittedQuestion;

import java.util.Set;

public class DroolsSubmittedFormCreatorFromSubmittedForm {

    private SubmittedForm submittedForm;

    public DroolsSubmittedFormCreatorFromSubmittedForm(SubmittedForm submittedBaseForm) {
        createDroolsSubmittedForm(submittedBaseForm);
    }

    public void createDroolsSubmittedForm(SubmittedForm form) {
        setSubmittedForm(new DroolsSubmittedForm("", form.getTag()));
        createSubmittedFromStructure(form, getSubmittedForm());
        getSubmittedForm().setSubmittedBy(form.getSubmittedBy());
    }

    private void createSubmittedFromStructure(SubmittedObject submittedObject, SubmittedObject parent) {
        for (SubmittedObject child : submittedObject.getChildren()) {
            if (child instanceof DroolsSubmittedCategory) {
                final SubmittedObject droolsCategory = createCategory(parent, child.getTag());
                createSubmittedFromStructure(child, droolsCategory);
            } else if (child instanceof DroolsSubmittedGroup) {
                final SubmittedObject droolsGroup = createGroup(parent, child.getTag());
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
