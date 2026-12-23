package org.kitabghar.user_service.dto;

import org.kitabghar.user_service.enums.UserRole;

import jakarta.validation.constraints.NotNull;

public class UpdateRoleRequest {

	@NotNull(message = "Role is required")
	private UserRole role;

	public UpdateRoleRequest() {
	}

	public UpdateRoleRequest(UserRole role) {
		this.role = role;
	}

	public UserRole getRole() {
		return role;
	}

	public void setRole(UserRole role) {
		this.role = role;
	}
}
