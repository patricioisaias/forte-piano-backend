package cl.duoc.fortepiano.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtTokenService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    private SecretKey getSignInKey() {
        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("La variable de entorno JWT_SECRET (jwt.secret) es obligatoria.");
        }
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 bytes (256 bits) para HS256.");
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generarToken(String correo, String run, String nombre, String apellidos, Integer rolId) {
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("run", run);
        extraClaims.put("nombre", nombre);
        extraClaims.put("apellidos", apellidos);
        extraClaims.put("rolId", rolId != null ? rolId : 3);
        return generarToken(extraClaims, correo);
    }

    public String generarToken(Map<String, Object> extraClaims, String subject) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .claims(extraClaims)
                .subject(subject)
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + jwtExpirationMs))
                .signWith(getSignInKey())
                .compact();
    }

    public String extraerCorreo(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    public Integer extraerRolId(String token) {
        Claims claims = extraerTodosLosClaims(token);
        Object rolObj = claims.get("rolId");
        if (rolObj instanceof Number number) {
            return number.intValue();
        }
        return 3;
    }

    public String extraerRun(String token) {
        Claims claims = extraerTodosLosClaims(token);
        Object runObj = claims.get("run");
        return runObj != null ? runObj.toString() : null;
    }

    public String mapearAutoridadRol(Integer rolId) {
        return switch (rolId != null ? rolId : 3) {
            case 1 -> "ROLE_ADMIN";
            case 2 -> "ROLE_VENDEDOR";
            default -> "ROLE_CLIENTE";
        };
    }

    public <T> T extraerClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extraerTodosLosClaims(token);
        return claimsResolver.apply(claims);
    }

    public boolean esTokenValido(String token) {
        try {
            Claims claims = extraerTodosLosClaims(token);
            return claims.getSubject() != null && !claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    public boolean esTokenExpirado(String token) {
        return extraerClaim(token, Claims::getExpiration).before(new Date());
    }

    public Claims extraerTodosLosClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
