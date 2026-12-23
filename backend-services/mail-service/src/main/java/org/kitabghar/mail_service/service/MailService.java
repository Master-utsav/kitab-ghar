package org.kitabghar.mail_service.service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.kitabghar.mail_service.dto.NewBookNotificationRequest;
import org.kitabghar.mail_service.dto.OtpMailRequest;
import org.kitabghar.mail_service.dto.WelcomeMailRequest;
import org.kitabghar.mail_service.entity.MailLog;
import org.kitabghar.mail_service.enums.MailStatus;
import org.kitabghar.mail_service.enums.MailType;
import org.kitabghar.mail_service.exception.MailSendException;
import org.kitabghar.mail_service.repository.MailLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class MailService implements IMailService {

	private static final Logger log = LoggerFactory.getLogger(MailService.class);

	private final JavaMailSender mailSender;
	private final MailLogRepository mailLogRepository;
	private final String fromAddress;
	private final String brandName;

	public MailService(
			JavaMailSender mailSender,
			MailLogRepository mailLogRepository,
			@Value("${app.mail.from:noreply@kitabghar.org}") String fromAddress,
			@Value("${app.mail.brand-name:Kitab Ghar}") String brandName) {
		this.mailSender = mailSender;
		this.mailLogRepository = mailLogRepository;
		this.fromAddress = fromAddress;
		this.brandName = brandName;
	}

	@Override
	public void sendOtpEmail(OtpMailRequest request) {
		String subject = (request.getSubject() != null && !request.getSubject().isBlank())
				? request.getSubject()
				: brandName + " - Email Verification OTP";

		String html;
		if (request.getHtml() != null && !request.getHtml().isBlank()) {
			html = request.getHtml();
		} else if (request.getOtp() != null && !request.getOtp().isBlank()) {
			String greetingName = (request.getUserName() != null && !request.getUserName().isBlank())
					? escapeHtml(request.getUserName().trim())
					: "Reader";
			html = """
					<div style="font-family: Arial, sans-serif; max-width: 560px; margin: 0 auto; padding: 24px; border: 1px solid #e5e7eb; border-radius: 8px;">
					  <h2 style="color: #1f2937; margin-top: 0;">%s - Email Verification</h2>
					  <p style="color: #374151;">Hello %s,</p>
					  <p style="color: #374151;">Your One-Time Password (OTP) for email verification is:</p>
					  <div style="background: #f3f4f6; padding: 16px; text-align: center; border-radius: 6px; margin: 20px 0;">
					    <span style="font-size: 32px; font-weight: bold; letter-spacing: 6px; color: #111827;">%s</span>
					  </div>
					  <p style="color: #6b7280; font-size: 14px;">This OTP expires in 10 minutes. If you did not request this code, please ignore this email.</p>
					</div>
					""".formatted(escapeHtml(brandName), greetingName, escapeHtml(request.getOtp().trim()));
		} else {
			throw new IllegalArgumentException("Either 'otp' or 'html' must be provided");
		}

		sendHtmlMail(request.getTo().trim(), subject, html, MailType.OTP);
	}

	@Override
	public void sendWelcomeEmail(WelcomeMailRequest request) {
		String safeName = escapeHtml(request.getUserName().trim());
		String safeBrand = escapeHtml(brandName);
		String subject = "Welcome to " + brandName + "!";

		String html = """
				<div style="font-family: Arial, sans-serif; max-width: 560px; margin: 0 auto; padding: 24px; border: 1px solid #e5e7eb; border-radius: 8px;">
				  <h2 style="color: #1f2937; margin-top: 0;">Welcome to %s, %s!</h2>
				  <p style="color: #374151;">We're thrilled to have you join our community of book lovers.</p>
				  <p style="color: #374151;">You can now explore our catalog, save your favorite books, and place orders seamlessly.</p>
				  <p style="color: #6b7280; font-size: 14px; margin-top: 24px;">Happy reading,<br/>The %s Team</p>
				</div>
				""".formatted(safeBrand, safeName, safeBrand);

		sendHtmlMail(request.getTo().trim(), subject, html, MailType.WELCOME);
	}

	@Override
	public void sendNewBookNotification(NewBookNotificationRequest request) {
		List<String> targets = resolveRecipients(request);
		if (targets.isEmpty()) {
			throw new IllegalArgumentException("At least one recipient email ('to' or 'recipients') is required");
		}

		String subject = brandName + " - New Book Added: " + request.getBookTitle().trim();
		StringBuilder details = new StringBuilder();
		details.append("<li><strong>Title:</strong> ").append(escapeHtml(request.getBookTitle())).append("</li>");
		details.append("<li><strong>Author:</strong> ").append(escapeHtml(request.getAuthor())).append("</li>");
		if (request.getCategory() != null && !request.getCategory().isBlank()) {
			details.append("<li><strong>Category:</strong> ").append(escapeHtml(request.getCategory())).append("</li>");
		}
		if (request.getIsbn() != null && !request.getIsbn().isBlank()) {
			details.append("<li><strong>ISBN:</strong> ").append(escapeHtml(request.getIsbn())).append("</li>");
		}
		if (request.getPrice() != null) {
			details.append("<li><strong>Price:</strong> ").append(escapeHtml(request.getPrice().toPlainString())).append("</li>");
		}
		if (request.getAddedBy() != null && !request.getAddedBy().isBlank()) {
			details.append("<li><strong>Added By:</strong> ").append(escapeHtml(request.getAddedBy())).append("</li>");
		}

		String html = """
				<div style="font-family: Arial, sans-serif; max-width: 560px; margin: 0 auto; padding: 24px; border: 1px solid #e5e7eb; border-radius: 8px;">
				  <h2 style="color: #1f2937; margin-top: 0;">%s - New Book Notification</h2>
				  <p style="color: #374151;">A new book has been added to the catalog:</p>
				  <ul style="color: #374151; line-height: 1.8;">
				    %s
				  </ul>
				  <p style="color: #6b7280; font-size: 14px; margin-top: 24px;">This is an automated notification from %s.</p>
				</div>
				""".formatted(escapeHtml(brandName), details.toString(), escapeHtml(brandName));

		for (String recipient : targets) {
			sendHtmlMail(recipient, subject, html, MailType.NEW_BOOK_NOTIFICATION);
		}
	}

	private List<String> resolveRecipients(NewBookNotificationRequest request) {
		Set<String> unique = new LinkedHashSet<>();
		if (request.getTo() != null && !request.getTo().isBlank()) {
			unique.add(request.getTo().trim());
		}
		if (request.getRecipients() != null) {
			for (String email : request.getRecipients()) {
				if (email != null && !email.isBlank()) {
					unique.add(email.trim());
				}
			}
		}
		return new ArrayList<>(unique);
	}

	private void sendHtmlMail(String to, String subject, String html, MailType mailType) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(
					message,
					MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
					StandardCharsets.UTF_8.name()
			);
			helper.setFrom(fromAddress);
			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(html, true);

			mailSender.send(message);
			mailLogRepository.save(new MailLog(to, subject, mailType, MailStatus.SENT, null));
			log.info("Sent {} email to {}", mailType, to);
		} catch (Exception ex) {
			String error = ex.getMessage();
			if (error != null && error.length() > 1000) {
				error = error.substring(0, 1000);
			}
			saveFailureLogSafely(to, subject, mailType, error);
			log.error("Failed to send {} email to {}: {}", mailType, to, ex.getMessage());
			throw new MailSendException("Failed to send email to " + to, ex);
		}
	}

	private void saveFailureLogSafely(String to, String subject, MailType mailType, String error) {
		try {
			mailLogRepository.save(new MailLog(to, subject, mailType, MailStatus.FAILED, error));
		} catch (Exception dbEx) {
			log.warn("Could not persist failed mail log: {}", dbEx.getMessage());
		}
	}

	private String escapeHtml(String input) {
		if (input == null) {
			return "";
		}
		return input
				.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;")
				.replace("\"", "&quot;")
				.replace("'", "&#39;");
	}
}
