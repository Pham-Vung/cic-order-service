package vn.gov.cic.cicorderservice.wire.security.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @author thanhnt
 */

@Data
@NoArgsConstructor
@Configuration
public class JwtConfiguration {

    @Value("${security.jwt.header:Authorization}")
    private String header;

    @Value("${security.jwt.prefix:Bearer }")
    private String prefix;

    @Value("${security.jwt.access-token-expiration:#{30 * 60 * 1000}}")
    private long accessKeyExpiration;

    @Value("${security.jwt.refresh-token-expiration:#{1 * 60 * 60 * 1000}}")
    private long refreshKeyExpiration;

    @Value("${security.jwt.secret:M786946903t21349708jWtSeCurITyKeY}")
    private String secret;

    @Value("${security.jwt.claim-key.authorities:cn}")
    private String authoritiesClaimKey;

    @Value("${security.jwt.claim-key.uid:uid}")
    private String uid;

    @Value("${sso.oauth2.code-header:code}")
    private String oAuth2CodeHeader;

    private static final String TOKEN_FILLER = "=";

    public String trimToken(String token) {
        return token.replace(TOKEN_FILLER, "").replace(this.prefix, "");
    }

    /**
     * Get username from authorization token
     *
     * @param token JWT token
     *
     * @return Username
     */
    public String getUsernameFromToken(final String token) {
        String username = "";
        if (!StringUtils.isBlank(token))
        {
            username = JWT.require(Algorithm.HMAC512(this.secret))
                    .build()
                    .verify(this.trimToken(token))
                    .getSubject();
        }
        return username;
    }

    /**
     * Get JWT token claims from token
     *
     * @param token    - JWT Token
     * @param claimKey - Key to store claims
     *
     * @return List of claims
     */
    public List<String> getClaimsFromToken(final String token, final String claimKey) {
        return JWT.require(Algorithm.HMAC512(this.secret))
                .build()
                .verify(this.trimToken(token))
                .getClaim(claimKey)
                .asList(String.class);
    }
}
