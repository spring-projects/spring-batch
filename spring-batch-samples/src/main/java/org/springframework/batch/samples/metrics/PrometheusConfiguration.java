/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */
package org.springframework.batch.samples.metrics;

import io.micrometer.core.instrument.Clock;
import io.micrometer.core.instrument.observation.DefaultMeterObservationHandler;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import io.prometheus.metrics.exporter.pushgateway.PushGateway;
import io.prometheus.metrics.model.registry.PrometheusRegistry;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PrometheusConfiguration {

	@Value("${prometheus.job.name}")
	private String prometheusJobName;

	@Value("${prometheus.grouping.key}")
	private String prometheusGroupingKey;

	@Value("${prometheus.pushgateway.url}")
	private String prometheusPushGatewayUrl;

	@Bean
	public PrometheusRegistry prometheusRegistry() {
		return new PrometheusRegistry();
	}

	@Bean
	public PrometheusMeterRegistry meterRegistry(PrometheusRegistry prometheusRegistry) {
		return new PrometheusMeterRegistry(PrometheusConfig.DEFAULT, prometheusRegistry, Clock.SYSTEM);
	}

	@Bean
	public PushGateway pushGateway(PrometheusRegistry prometheusRegistry) {
		return PushGateway.builder()
			.address(prometheusPushGatewayUrl)
			.groupingKey(prometheusGroupingKey, prometheusJobName)
			.registry(prometheusRegistry)
			.build();
	}

	@Bean
	public ObservationRegistry observationRegistry(PrometheusMeterRegistry meterRegistry) {
		ObservationRegistry observationRegistry = ObservationRegistry.create();
		observationRegistry.observationConfig().observationHandler(new DefaultMeterObservationHandler(meterRegistry));
		return observationRegistry;
	}

}
