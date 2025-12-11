package freemo.tontine.servicegateway.filter;
import com.auth0.jwt.exceptions.JWTDecodeException;
import com.auth0.jwt.exceptions.SignatureGenerationException;
import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import freemo.tontine.servicegateway.Exception.CustomException.NotFindIdOrAnotherException;
import freemo.tontine.servicegateway.jwt.JwtControl;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class GlobalPreFilter implements GlobalFilter { //creation d'un filtre global pour toutes les requettes

    @Autowired
    private RouteValidator validator;
    @Autowired
    private JwtControl jwtUtil;


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        log.info("Global Pre Filter executed");
        String PATH = exchange.getRequest().getPath().toString();

        log.info("Pah::"+PATH);


        if(validator.isSecured.test(exchange.getRequest())) { //si uri ne fait pas partie des route valide alors verifeier son et le valide

            if (!PATH.contains("pdf"))
            {
                String authHeader = exchange.getRequest().getHeaders().get(HttpHeaders.AUTHORIZATION).get(0); //si le header contient le champs authorisation

                if (authHeader != null && authHeader.startsWith("Bearer ")) {

                    authHeader = authHeader.substring(7); //on extraire le token en enlevenat le prefix Bearer

                    log.info("token only : "+authHeader);


                    try {
                        jwtUtil.validateToken(authHeader);

                    }catch (JWTDecodeException e)
                    {
                        log.error(e.getMessage());
                        throw new RuntimeException(e.getMessage());
                    }
                    catch (SignatureGenerationException e)
                    {
                        log.error(e.getMessage());
                    }
                    catch (SignatureVerificationException e)
                    {
                        log.error(e.getMessage());
                        throw new RuntimeException(e.getMessage());

                    }
                    catch (TokenExpiredException e)
                    {
                        log.error(e.getMessage());
                        throw new RuntimeException(e.getMessage());

                    }

                }
                else { //si le header est absent

                    //remplacer et ecrire une exception personnalisee ecrire
                    throw new NotFindIdOrAnotherException("{\"errorMessage\" : \"header authorisation is null\" }");
                }
            }



        }

        return chain.filter(exchange); //envoi de la requette au microservice
    }
}
