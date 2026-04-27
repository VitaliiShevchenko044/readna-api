package com.readna.common.security.principal;

import com.readna.common.security.role.Role;

public record AuthUserPrincipal(long id, Role role) {
}
