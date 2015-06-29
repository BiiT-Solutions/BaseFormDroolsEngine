package com.biit.baseform.drools.security;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.biit.baseform.drools.logger.BaseFormDroolsEngineLogger;
import com.biit.liferay.access.exceptions.AuthenticationRequired;
import com.biit.liferay.access.exceptions.NotConnectedToWebServiceException;
import com.biit.liferay.security.AuthenticationService;
import com.biit.liferay.security.AuthorizationService;
import com.biit.liferay.security.IActivity;
import com.biit.webservice.rest.RestServiceActivity;
import com.liferay.portal.model.Organization;
import com.liferay.portal.model.Role;
import com.liferay.portal.model.User;
import com.liferay.portal.model.UserGroup;

public class BaseFormDroolsEngineAuthorizationService extends AuthorizationService {

	private static final RestServiceActivity[] WEB_SERVICES_PERMISSIONS = {

		RestServiceActivity.USE_WEB_SERVICE

	};

	private static List<IActivity> webServiceUserPermissions = new ArrayList<IActivity>();

	private static BaseFormDroolsEngineAuthorizationService instance = new BaseFormDroolsEngineAuthorizationService();

	static {
		for (RestServiceActivity activity : WEB_SERVICES_PERMISSIONS) {
			webServiceUserPermissions.add(activity);
		}
	}

	protected BaseFormDroolsEngineAuthorizationService() {
		super();
	}

	public static BaseFormDroolsEngineAuthorizationService getInstance() {
		return instance;
	}

	@Override
	public Set<IActivity> getRoleActivities(Role role) {
		Set<IActivity> activities = new HashSet<IActivity>();
		BaseFormDroolsEngineRoles webServiceRole = BaseFormDroolsEngineRoles.parseTag(role.getName());
		switch (webServiceRole) {
		case NULL:
			break;
		case WEB_SERVICE_USER:
			activities.addAll(webServiceUserPermissions);
			break;
		}
		return activities;
	}

	public UserGroup getDefaultGroup(User user) {
		try {
			return AuthenticationService.getInstance().getDefaultGroup(user);
		} catch (RemoteException e) {
			e.printStackTrace();
		} catch (NotConnectedToWebServiceException e) {
			e.printStackTrace();
		} catch (IOException | AuthenticationRequired e) {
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

	public boolean isUserAuthorizedInAnyOrganization(User user, IActivity activity) throws IOException,
			AuthenticationRequired {

		// Check isUserAuthorizedActivity (own permissions)
		if (isAuthorizedActivity(user, activity)) {
			return true;
		}
		// Get all organizations of user
		Set<Organization> organizations = getUserOrganizations(user);
		for (Organization organization : organizations) {
			if (isAuthorizedActivity(user, organization, activity)) {
				return true;
			}
		}
		return false;
	}

	public boolean isAuthorizedActivity(User user, Long organizationId, IActivity activity) {
		if (organizationId == null) {
			return false;
		}
		Organization organization = getOrganization(user, organizationId);
		if (organization == null) {
			return false;
		}
		try {
			return isAuthorizedActivity(user, organization, activity);
		} catch (IOException | AuthenticationRequired e) {
			BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), e);
			// For security
			return false;
		}
	}

	private Organization getOrganization(User user, Long organizationId) {
		try {
			Set<Organization> organizations = getUserOrganizations(user);
			for (Organization organization : organizations) {
				if (organization.getOrganizationId() == organizationId) {
					return organization;
				}
			}
		} catch (IOException | AuthenticationRequired e) {
			BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), e);
		}

		return null;
	}

	public Set<Organization> getUserOrganizationsWhereIsAuthorized(User user, IActivity activity) {
		Set<Organization> organizations = new HashSet<>();
		try {
			organizations = getUserOrganizations(user);
			Iterator<Organization> itr = organizations.iterator();
			while (itr.hasNext()) {
				Organization organization = itr.next();
				if (!isAuthorizedActivity(user, organization, activity)) {
					itr.remove();
				}
			}
		} catch (IOException | AuthenticationRequired e) {
			BaseFormDroolsEngineLogger.errorMessage(this.getClass().getName(), e);
		}
		return organizations;
	}
}
