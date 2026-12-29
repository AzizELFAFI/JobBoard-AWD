package com.awd.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.ReactiveLoadBalancerClientFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR;

@Component
class RouteTrace implements GlobalFilter, Ordered {
    private static final Logger log = LoggerFactory.getLogger(RouteTrace.class);

    @Override
    public int getOrder() {
        return ReactiveLoadBalancerClientFilter.LOAD_BALANCER_CLIENT_FILTER_ORDER + 1;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        org.springframework.cloud.gateway.route.Route route = exchange.getRequiredAttribute(GATEWAY_ROUTE_ATTR);
        java.net.URI upstream = exchange.getRequiredAttribute(GATEWAY_REQUEST_URL_ATTR);
        log.debug("Route {} → {}:{}", route.getId(),
                upstream.getHost(), upstream.getPort());
        return chain.filter(exchange);
    }
}
