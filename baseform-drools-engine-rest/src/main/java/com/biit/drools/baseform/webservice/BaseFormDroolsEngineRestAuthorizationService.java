package com.biit.drools.baseform.webservice;

import java.io.IOException;

import com.biit.drools.baseform.core.BaseFormDroolsRulesManager;
import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.drools.baseform.security.BaseFormDroolsEngineAuthorizationService;
import com.biit.usermanager.entity.IUser;
import com.biit.usermanager.security.IAuthenticationService;
import com.biit.usermanager.security.exceptions.AuthenticationRequired;
import com.biit.usermanager.security.exceptions.UserManagementException;
import com.biit.webservice.rest.RestAuthorizationService;
import com.biit.webservice.rest.RestServiceActivity;
import org.springframework.stereotype.Component;

@Component
public class BaseFormDroolsEngineRestAuthorizationService extends RestAuthorizationService {

	@Override
	public Boolean checkSpecificAuthorization(IUser<Long> user) {
		try {
			return BaseFormDroolsEngineAuthorizationService.getInstance().isUserAuthorizedInAnyOrganization(user,
					RestServiceActivity.USE_WEB_SERVICE);
		} catch (IOException | AuthenticationRequired | UserManagementException e) {
			BaseFormDroolsEngineLogger.errorMessage(BaseFormDroolsRulesManager.class.getName(), e);
			return false;
		}
	}

	@Override
	public IAuthenticationService<Long, Long> getAuthenticationService() {
		return BaseFormDroolsEngineAuthorizationService.getInstance().getAuthenticationService();
	}
}
