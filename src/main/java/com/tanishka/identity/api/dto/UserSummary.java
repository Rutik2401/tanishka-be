package com.tanishka.identity.api.dto;

import com.tanishka.identity.domain.Role;
import com.tanishka.identity.domain.User;

import java.util.List;
import java.util.Set;

/** Public projection of a user for auth responses (never exposes password hash). */
public record UserSummary(
        String id,
        String fullName,
        String email,
        String mobile,
        String userType,
        String locale,
        Long schoolId,
        List<String> roles,
        List<String> permissions
) {
    public static UserSummary from(User user) {
        List<String> roleCodes = user.getRoles().stream().map(Role::getCode).sorted().toList();
        List<String> perms = user.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(p -> p.getCode())
                .distinct().sorted().toList();
        return new UserSummary(
                user.getId().toString(),
                user.getFullName(),
                user.getEmail(),
                user.getMobile(),
                user.getUserType(),
                user.getLocale(),
                user.getSchoolId(),
                roleCodes,
                perms);
    }

    public Set<String> roleSet() { return Set.copyOf(roles); }
    public Set<String> permissionSet() { return Set.copyOf(permissions); }
}
