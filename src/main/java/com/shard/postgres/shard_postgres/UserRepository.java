package com.shard.postgres.shard_postgres;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class UserRepository {

	private final JdbcClient jdbc;

	UserRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	boolean create(User user) {
		return jdbc.sql("""
				INSERT INTO users (id, name) VALUES (:id, :name)
				ON CONFLICT (id) DO NOTHING
				""")
				.param("id", user.id())
				.param("name", user.name())
				.update() == 1;
	}

	Optional<User> findById(long id) {
		return jdbc.sql("SELECT id, name FROM users WHERE id = :id")
				.param("id", id)
				.query(User.class)
				.optional();
	}
}
