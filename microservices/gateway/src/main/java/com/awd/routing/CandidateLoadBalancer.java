package com.awd.routing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.RandomLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ReactorLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.annotation.Bean;

public class CandidateLoadBalancer {
    @Bean
    ReactorLoadBalancer<ServiceInstance> candidateBalancer(
            LoadBalancerClientFactory factory,
            @Value("${jobboard.candidate-balancer:round-robin}") String algorithm) {
        var instances = factory.getLazyProvider("candidat", ServiceInstanceListSupplier.class);
        return "random".equalsIgnoreCase(algorithm)
                ? new RandomLoadBalancer(instances, "candidat")
                : new RoundRobinLoadBalancer(instances, "candidat");
    }
}
