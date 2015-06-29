package com.biit.baseform.drools.webservice;

import java.io.IOException;

import com.biit.baseform.drools.security.BaseFormDroolsEngineAuthorizationService;
import com.biit.liferay.access.exceptions.AuthenticationRequired;
import com.biit.webservice.rest.RestAuthorizationService;
import com.biit.webservice.rest.RestServiceActivity;
import com.liferay.portal.model.User;

public class BaseFormDroolsEngineRestAuthorizationService extends RestAuthorizationService {

	@Override
	public Boolean checkSpecificAuthorization(User user) {
		try {
			return BaseFormDroolsEngineAuthorizationService.getInstance().isUserAuthorizedInAnyOrganization(user,
					RestServiceActivity.USE_WEB_SERVICE);
		} catch (IOException | AuthenticationRequired e) {
			return false;
		}
	}
}
