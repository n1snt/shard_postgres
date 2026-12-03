package com.shard.postgres.shard_postgres;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ShardConfiguration {

	@Bean(defaultCandidate = false)
	@ConfigurationProperties("app.shard-1.datasource")
	HikariDataSource shardOneDataSource() {
		return new HikariDataSource();
	}

	@Bean
	FlywayMigrationStrategy migrateShards(@Qualifier("shardOneDataSource") DataSource shardOne) {
		return flyway -> {
			flyway.migrate();
			Flyway.configure()
					.configuration(flyway.getConfiguration())
					.dataSource(shardOne)
					.load()
					.migrate();
		};
	}
}
