package freemo.tontine.servicegateway.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class JwtControl {

    public  String SECRET = "freemosecret09f26e402586e2faa8da4c98a35f1b20d6b033c6";


    public void validateToken(final String token) {

        log.warn("debut de l'authentification");
        JWTVerifier verifier = JWT.require(Algorithm.HMAC256(SECRET)).build(); // on donne le secret pour
        DecodedJWT decodedJWT = verifier.verify(token);// on signe le token

    }


}
