package org.kitabghar.mail_service.entity;

import java.time.LocalDateTime;

import org.kitabghar.mail_service.enums.MailStatus;
import org.kitabghar.mail_service.enums.MailType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "mail_logs")
public class MailLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "mail_log_id")
	private Long mailLogId;

	@Column(name = "recipient", nullable = false, length = 255)
	private String recipient;

	@Column(name = "subject", nullable = false, length = 255)
	private String subject;

	@Enumerated(EnumType.STRING)
	@Column(name = "mail_type", nullable = false, length = 40)
	private MailType mailType;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private MailStatus status;

	@Column(name = "error_message", length = 1000)
	private String errorMessage;

	@Column(name = "sent_at", nullable = false, updatable = false)
	private LocalDateTime sentAt;

	@PrePersist
	protected void onCreate() {
		if (this.sentAt == null) {
			this.sentAt = LocalDateTime.now();
		}
	}

	public MailLog() {
	}

	public MailLog(String recipient, String subject, MailType mailType, MailStatus status, String errorMessage) {
		this.recipient = recipient;
		this.subject = subject;
		this.mailType = mailType;
		this.status = status;
		this.errorMessage = errorMessage;
	}

	public Long getMailLogId() {
		return mailLogId;
	}

	public void setMailLogId(Long mailLogId) {
		this.mailLogId = mailLogId;
	}

	public String getRecipient() {
		return recipient;
	}

	public void setRecipient(String recipient) {
		this.recipient = recipient;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public MailType getMailType() {
		return mailType;
	}

	public void setMailType(MailType mailType) {
		this.mailType = mailType;
	}

	public MailStatus getStatus() {
		return status;
	}

	public void setStatus(MailStatus status) {
		this.status = status;
	}

	public String getErrorMessage() {
		return errorMessage;
	}

	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	public LocalDateTime getSentAt() {
		return sentAt;
	}

	public void setSentAt(LocalDateTime sentAt) {
		this.sentAt = sentAt;
	}
}
