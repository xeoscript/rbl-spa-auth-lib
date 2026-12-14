package com.rbl.spa.auth;

import com.xeoscript.spa.auth.unisessions.AbstractSPAUserSessionPrincipalCodec;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Component;

/**
 * Stores the RBL user for Spring Uni Session as JSON (P-267, phase 3). Switched on only when Spring Uni Session is in
 * the application's build, as {@link RBLAuthenticationTokenFactory}.
 */
@Component
@ConditionalOnClass(name = "com.xeoscript.unisessions.codecs.SessionPrincipalCodec")
public class RBLSessionPrincipalCodec extends AbstractSPAUserSessionPrincipalCodec<RBLUser> {

    @Override
    protected Class<RBLUser> getUserClass() {
        return RBLUser.class;
    }
}
