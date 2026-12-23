package org.kitabghar.mail_service.service;

import org.kitabghar.mail_service.dto.NewBookNotificationRequest;
import org.kitabghar.mail_service.dto.OtpMailRequest;
import org.kitabghar.mail_service.dto.WelcomeMailRequest;

public interface IMailService {
	void sendOtpEmail(OtpMailRequest request);
	void sendWelcomeEmail(WelcomeMailRequest request);
	void sendNewBookNotification(NewBookNotificationRequest request);
}
