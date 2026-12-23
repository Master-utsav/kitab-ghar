package org.kitabghar.mail_service.repository;

import java.util.List;

import org.kitabghar.mail_service.entity.MailLog;
import org.kitabghar.mail_service.enums.MailStatus;
import org.kitabghar.mail_service.enums.MailType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MailLogRepository extends JpaRepository<MailLog, Long> {
	List<MailLog> findByRecipient(String recipient);
	List<MailLog> findByMailType(MailType mailType);
	List<MailLog> findByStatus(MailStatus status);
}
