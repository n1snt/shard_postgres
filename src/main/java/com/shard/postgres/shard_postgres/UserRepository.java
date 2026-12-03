package com.shard.postgres.shard_postgres;

import java.util.Optional;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class UserRepository {

	private final JdbcClient shardZero;
	private final JdbcClient shardOne;

	UserRepository(JdbcClient shardZero, @Qualifier("shardOneDataSource") DataSource shardOne) {
		this.shardZero = shardZero;
		this.shardOne = JdbcClient.create(shardOne);
	}

	boolean create(User user) {
		return shardFor(user.id()).sql("""
				INSERT INTO users (id, name) VALUES (:id, :name)
				ON CONFLICT (id) DO NOTHING
				""")
				.param("id", user.id())
				.param("name", user.name())
				.update() == 1;
	}

	Optional<User> findById(long id) {
		return shardFor(id).sql("SELECT id, name FROM users WHERE id = :id")
				.param("id", id)
				.query(User.class)
				.optional();
	}

	private JdbcClient shardFor(long id) {
		return id % 2 == 0 ? shardZero : shardOne;
	}
}
