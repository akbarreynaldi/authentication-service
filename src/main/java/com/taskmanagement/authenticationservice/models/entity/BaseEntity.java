package com.taskmanagement.authenticationservice.models.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public class BaseEntity {
	@Column(name = "created_by", nullable = false, updatable = false)
	@CreatedBy
	protected String createdBy;

	@Column(name = "created_at", nullable = false, updatable = false)
	@CreatedDate()
	@Temporal(TemporalType.TIMESTAMP)
	protected Date createdDate;

	@Column(name = "updated_by")
	@LastModifiedBy
	protected String modifiedBy;

	@Column(name = "updated_at")
	@LastModifiedDate
	@Temporal(TemporalType.TIMESTAMP)
	protected Date modifiedDate;
}
