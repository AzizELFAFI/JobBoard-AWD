package com.awd.gateway;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!static-yaml")
class GatewayRoutes {
    record Target(String name, String baseUrl, String[] paths) {}

    @Bean
    RouteLocator jobBoardRoutes(RouteLocatorBuilder builder,
            @Value("${jobboard.routing-mode}") String mode,
            @Value("${jobboard.candidat-url}") String candidat,
            @Value("${jobboard.job-url}") String job,
            @Value("${jobboard.candidature-url}") String candidature,
            @Value("${jobboard.meeting-url}") String meeting,
            @Value("${jobboard.notification-url}") String notification) {
        var routes = builder.routes();
        var services = new Target[] {
            new Target("candidat", candidat, new String[]{"/mic1/**", "/candidat/**"}),
            new Target("job", job, new String[]{"/api/jobs", "/api/jobs/**", "/api/categories", "/api/categories/**"}),
            new Target("candidature", candidature, new String[]{"/mic3/**"}),
            new Target("meeting", meeting, new String[]{"/api/meetings/**"}),
            new Target("notification", notification, new String[]{"/api/notifications/**"})
        };
        for (var service : services) {
            String uri = "static".equals(mode) ? service.baseUrl() : "lb://" + service.name();
            routes.route(service.name() + "-docs", route -> route.path("/docs/" + service.name())
                    .filters(filter -> filter.setPath("/v3/api-docs")).uri(uri));
            routes.route(service.name(), route -> route.path(service.paths())
                    .filters(filter -> filter.rewritePath("^/candidat(?<rest>/.*)$", "/mic1${rest}"))
                    .uri(uri));
        }
        return routes.build();
    }
}
