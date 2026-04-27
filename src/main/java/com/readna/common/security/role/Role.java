package com.readna.common.security.role;

import com.readna.common.security.permission.Permission;

import java.util.List;

public enum Role {

    ADMIN(List.of(Permission.USER_WRITE, Permission.USER_READ, Permission.USER_DELETE)),
    USER(List.of(Permission.USER_READ));

    private final List<Permission> permissions;

    Role(List<Permission> permissions) {
        this.permissions = permissions;
    }

    public List<Permission> getPermissions() {
        return permissions;
    }
}
