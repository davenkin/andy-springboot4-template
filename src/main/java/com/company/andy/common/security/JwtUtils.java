package com.company.andy.common.security;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

import static com.company.andy.common.utils.Constants.*;
import static org.apache.commons.lang3.StringUtils.isBlank;

public class JwtUtils {

    public static String getJwtUserName(Jwt jwt) {
        return getClaimAsString(jwt, JWT_CLAIM_PREFERRED_USERNAME);
    }

    public static String getJwtPrincipalType(Jwt jwt) {
        return getClaimAsString(jwt, JWT_CLAIM_PRINCIPAL_TYPE);
    }

    public static String getJwtClient(Jwt jwt) {
        return getClaimAsString(jwt, JWT_CLAIM_AZP);
    }

    public static String getJwtOrgId(Jwt jwt) {
        return getClaimAsString(jwt, JWT_CLAIM_ORG_ID);
    }

    public static String getJwtMemberId(Jwt jwt) {
        return getClaimAsString(jwt, JWT_CLAIM_MEMBER_ID);
    }

    public static String getJwtSupervisorId(Jwt jwt) {
        return getClaimAsString(jwt, JWT_CLAIM_SUPERVISOR_ID);
    }

    public static String getJwtDeviceId(Jwt jwt) {
        return getClaimAsString(jwt, JWT_CLAIM_DEVICE_ID);
    }

    private static String getClaimAsString(Jwt jwt, String claimKey) {
        String claimAsString = jwt.getClaimAsString(claimKey);
        if (isBlank(claimAsString)) {
            throw new InvalidBearerTokenException("Cannot obtain " + claimKey + " from JWT.");
        }
        return claimAsString;
    }

}
