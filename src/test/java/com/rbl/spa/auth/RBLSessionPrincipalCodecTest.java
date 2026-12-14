package com.rbl.spa.auth;

import com.xeoscript.spa.auth.models.AbstractSPAUser;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * P-267 phase 3: the RBL user is stored for Spring Uni Session and read back with every field the same; another user
 * type is refused.
 */
class RBLSessionPrincipalCodecTest {

    private final RBLSessionPrincipalCodec codec = new RBLSessionPrincipalCodec();

    @Test
    void anRBLUserRoundTripsWithEveryField() {
        RBLUser user = user();
        user.setGroups(Arrays.asList("TAX_MAKER", "TAX_CHECKER"));

        byte[] stored = codec.serialize(user);
        Object back = codec.deserialize(stored);

        assertInstanceOf(RBLUser.class, back);
        RBLUser read = (RBLUser) back;
        assertEquals("Anita", read.getGivenName());
        assertEquals("Rao", read.getSurName());
        assertEquals("anita.rao", read.getUsername());
        assertEquals("Anita Rao", read.getName());
        assertEquals("anita.rao@rblbank.com", read.getMail());
        assertEquals(Arrays.asList("TAX_MAKER", "TAX_CHECKER"), read.getGroups());
    }

    @Test
    void anRBLUserWithNoGroupsRoundTrips() {
        RBLUser user = user();

        byte[] stored = codec.serialize(user);
        RBLUser read = (RBLUser) codec.deserialize(stored);

        assertEquals("anita.rao", read.getUsername());
        assertNull(read.getGroups());
    }

    @Test
    void anotherUserTypeIsRefused() {
        assertNull(codec.serialize(new OtherUser()));
    }

    /** As the SAML login fills it ({@code RBLSAMLAuthProvider}). */
    private static RBLUser user() {
        RBLUser user = new RBLUser();
        user.setGivenName("Anita");
        user.setSurName("Rao");
        user.setUsername("anita.rao");
        user.setName("Anita Rao");
        user.setMail("anita.rao@rblbank.com");
        return user;
    }

    static class OtherUser extends AbstractSPAUser {

        @Override
        public String getUsername() {
            return "other";
        }

        @Override
        public String getName() {
            return "Other";
        }
    }
}
