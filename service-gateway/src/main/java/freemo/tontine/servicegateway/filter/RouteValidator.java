package freemo.tontine.servicegateway.filter;
import org.springframework.stereotype.Component;
import org.springframework.http.server.reactive.ServerHttpRequest;
import java.util.*;
import java.util.function.Predicate;

@Component
public class RouteValidator {

    //definition des routes valides qui n'ont pas besion d'authentification
    public static final List<String> openApiEndpoints = List.of(
            "/api/depot/confirmed",
            "/eureka",
            "/greeting",
            "/api/user/mobile/version",
            "/api/retrait/confirmed",
            "/api/retrait/collecte/confirmed"

    );

    public Predicate<ServerHttpRequest> isSecured =
            request -> openApiEndpoints
                    .stream()
                    .noneMatch(uri -> request.getURI().getPath().contains(uri));

}
