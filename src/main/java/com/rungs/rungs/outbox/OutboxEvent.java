package com.rungs.rungs.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Written in the same transaction as the state change it describes. Publishing to Kafka is
 * a separate concern handled by a later milestone; until then rows simply accumulate
 * unpublished.
 */
@Entity
@Table(name = "outbox")
public class OutboxEvent {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "aggregate_type", nullable = false)
	private String aggregateType;

	@Column(name = "aggregate_id", nullable = false)
	private UUID aggregateId;

	@Column(nullable = false)
	private String topic;

	@Column(name = "message_key", nullable = false)
	private String messageKey;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(nullable = false)
	private String payload;

	@Column(name = "trace_id")
	private String traceId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "published_at")
	private Instant publishedAt;

	protected OutboxEvent() {
	}

	public OutboxEvent(String aggregateType, UUID aggregateId, String topic, String messageKey, String payload,
			String traceId, Instant now) {
		this.aggregateType = aggregateType;
		this.aggregateId = aggregateId;
		this.topic = topic;
		this.messageKey = messageKey;
		this.payload = payload;
		this.traceId = traceId;
		this.createdAt = now;
	}

	public Long getId() {
		return id;
	}
}
