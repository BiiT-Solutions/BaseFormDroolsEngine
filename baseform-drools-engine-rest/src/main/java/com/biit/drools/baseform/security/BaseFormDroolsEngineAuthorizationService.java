package com.biit.drools.baseform.security;

import com.biit.drools.baseform.logger.BaseFormDroolsEngineLogger;
import com.biit.liferay.security.AuthenticationService;
import com.biit.liferay.security.BaseAuthenticationService;
import com.biit.usermanager.entity.IGroup;
import com.biit.usermanager.entity.IRole;
import com.biit.usermanager.entity.IUser;
import com.biit.usermanager.security.IActivity;
import com.biit.usermanager.security.exceptions.InvalidCredentialsException;
import com.biit.usermanager.security.exceptions.UserDoesNotExistException;
import com.biit.usermanager.security.exceptions.UserManagementException;
import com.biit.webservice.rest.RestServiceActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BaseFormDroolsEngineAuthorizationService extends BaseAuthenticationService {

	private static List<IActivity> webServiceUserPermissions = new ArrayList<IActivity>();
	private static BaseFormDroolsEngineAuthorizationService instance = new BaseFormDroolsEngineAuthorizationService();

	private static final RestServiceActivity[] WEB_SERVICES_PERMISSIONS = { RestServiceActivity.USE_WEB_SERVICE };

	static {
		for (RestServiceActivity activity : WEB_SERVICES_PERMISSIONS) {
			webServiceUserPermissions.add(activity);
		}
	}

	protected BaseFormDroolsEngineAuthorizationService() {
		super(new AuthenticationService());
		createBeans();
		getAuthenticationService().createBeans();
	}

	public static BaseFormDroolsEngineAuthorizationService getInstance() {
		return instance;
	}

	@Override
	public Set<IActivity> getRoleActivities(IRole<Long> role) {
		Set<IActivity> activities = new HashSet<IActivity>();
		BaseFormDroolsEngineRoles webServiceRole = BaseFormDroolsEngineRoles.parseTag(role.getUniqueName());
		switch (webServiceRole) {
		case NULL:
			break;
		case WEB_SERVICE_USER:
			activities.addAll(webServiceUserPermissions);
			break;
		}
		return activities;
	}

	public IGroup<Long> getDefaultGroup(IUser<Long> user) {
		try {
			return getAuthenticationService().getDefaultGroup(user);
		} catch (UserManagementException | UserDoesNotExistException | InvalidCredentialsException e) {
			BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), e);
		}
		return null;
	}
}
