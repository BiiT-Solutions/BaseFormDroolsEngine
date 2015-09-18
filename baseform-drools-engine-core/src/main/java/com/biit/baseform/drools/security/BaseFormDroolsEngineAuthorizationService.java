package com.biit.baseform.drools.security;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.biit.baseform.drools.logger.BaseFormDroolsEngineLogger;
import com.biit.liferay.security.AuthenticationService;
import com.biit.liferay.security.AuthorizationService;
import com.biit.usermanager.entity.IGroup;
import com.biit.usermanager.entity.IRole;
import com.biit.usermanager.entity.IUser;
import com.biit.usermanager.security.IActivity;
import com.biit.usermanager.security.IAuthenticationService;
import com.biit.usermanager.security.exceptions.AuthenticationRequired;
import com.biit.usermanager.security.exceptions.UserManagementException;
import com.biit.webservice.rest.RestServiceActivity;
import com.liferay.portal.model.Role;

public class BaseFormDroolsEngineAuthorizationService extends AuthorizationService {

	private static List<IActivity> webServiceUserPermissions = new ArrayList<IActivity>();
	private static BaseFormDroolsEngineAuthorizationService instance = new BaseFormDroolsEngineAuthorizationService();
	private IAuthenticationService<Long, Long> authenticationService;

	private static final RestServiceActivity[] WEB_SERVICES_PERMISSIONS = { RestServiceActivity.USE_WEB_SERVICE };

	static {
		for (RestServiceActivity activity : WEB_SERVICES_PERMISSIONS) {
			webServiceUserPermissions.add(activity);
		}
	}

	protected BaseFormDroolsEngineAuthorizationService() {
		super();
		authenticationService = new AuthenticationService();
	}

	public static BaseFormDroolsEngineAuthorizationService getInstance() {
		return instance;
	}

	public IAuthenticationService<Long, Long> getAuthenticationService() {
		return authenticationService;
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
			return authenticationService.getDefaultGroup(user);
		} catch (UserManagementException e) {
			BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), e);
		}
		return null;
	}

	public Set<IActivity> getActivitiesOfRoles(List<Role> roles) {
		Set<IActivity> activities = new HashSet<>();
		for (Role role : roles) {
			activities.addAll(getRoleActivities(role));
		}
		return activities;
	}

	public boolean isUserAuthorizedInAnyOrganization(IUser<Long> user, IActivity activity)
			throws IOException, AuthenticationRequired, UserManagementException {

		// Check isUserAuthorizedActivity (own permissions)
		if (isAuthorizedActivity(user, activity)) {
			return true;
		}
		// Get all organizations of user
		Set<IGroup<Long>> organizations = getUserOrganizations(user);
		for (IGroup<Long> organization : organizations) {
			if (isAuthorizedActivity(user, organization, activity)) {
				return true;
			}
		}
		return false;
	}

	public boolean isAuthorizedActivity(IUser<Long> user, Long organizationId, IActivity activity) {
		if (organizationId == null) {
			return false;
		}
		IGroup<Long> organization = getOrganization(user, organizationId);
		if (organization == null) {
			return false;
		}
		try {
			return isAuthorizedActivity(user, organization, activity);
		} catch (UserManagementException e) {
			BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), e);
			// For security
			return false;
		}
	}

	private IGroup<Long> getOrganization(IUser<Long> user, Long organizationId) {
		try {
			Set<IGroup<Long>> organizations = getUserOrganizations(user);
			for (IGroup<Long> organization : organizations) {
				if (organization.getId().equals(organizationId)) {
					return organization;
				}
			}
		} catch (UserManagementException e) {
			BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), e);
		}

		return null;
	}

	public Set<IGroup<Long>> getUserOrganizationsWhereIsAuthorized(IUser<Long> user, IActivity activity) {
		Set<IGroup<Long>> organizations = new HashSet<>();
		try {
			organizations = getUserOrganizations(user);
			Iterator<IGroup<Long>> itr = organizations.iterator();
			while (itr.hasNext()) {
				IGroup<Long> organization = itr.next();
				if (!isAuthorizedActivity(user, organization, activity)) {
					itr.remove();
				}
			}
		} catch (UserManagementException e) {
			BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), e);
		}
		return organizations;
	}
}
