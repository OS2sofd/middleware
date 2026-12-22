package dk.digitalidentity.service;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import dk.digitalidentity.config.NexusSyncConfiguration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {
	private final NexusSyncConfiguration configuration;

	public void sendMessage(String[] emails, String subject, String message) throws UnsupportedEncodingException, MessagingException {
		if (!configuration.isEmailEnabled()) {
			log.warn("Email is disabled - not sending email with subject '{}'", subject);
			return;
		}

		InternetAddress[] recipients = parseRecipients(emails);
		if (recipients.length == 0) {
			log.warn("No valid recipients given for email with subject '{}'", subject);
			return;
		}

		log.info("Sending email '{}' to '{}'", subject, Arrays.toString(recipients));

		Transport transport = null;
		try {
			Session session = Session.getInstance(buildProperties());

			MimeMessage msg = new MimeMessage(session);
			msg.setFrom(new InternetAddress(configuration.getEmailFrom(), resolveFromName()));
			msg.setRecipients(Message.RecipientType.TO, recipients);
			msg.setSubject(subject, "UTF-8");
			msg.setContent(message, "text/html; charset=UTF-8");
			// Keeps very long lines (e.g. pasted base64 images) within the 998 character SMTP limit
			msg.setHeader("Content-Transfer-Encoding", "quoted-printable");

			transport = session.getTransport();
			transport.connect(configuration.getEmailHost(), configuration.getEmailUsername(), configuration.getEmailPassword());
			transport.addTransportListener(new TransportErrorHandler());
			transport.sendMessage(msg, msg.getAllRecipients());
		}
		finally {
			try {
				if (transport != null) {
					transport.close();
				}
			}
			catch (Exception ex) {
				log.warn("Error occurred while trying to terminate connection", ex);
			}
		}
	}

	private Properties buildProperties() {
		String protocol = configuration.getEmailProtocol();
		String prefix = "mail." + protocol + ".";

		Properties props = new Properties();
		props.setProperty("mail.transport.protocol", protocol);
		props.setProperty(prefix + "port", configuration.getEmailPort());
		props.setProperty(prefix + "auth", String.valueOf(configuration.isEmailAuth()));
		props.setProperty(prefix + "starttls.enable", String.valueOf(configuration.isEmailStartTlsEnabled()));
		props.setProperty(prefix + "starttls.required", String.valueOf(configuration.isEmailStartTlsRequired()));

		return props;
	}

	private String resolveFromName() {
		return StringUtils.hasText(configuration.getEmailFromName()) ? configuration.getEmailFromName() : configuration.getEmailFrom();
	}

	private InternetAddress[] parseRecipients(String[] emails) {
		List<InternetAddress> result = new ArrayList<>();

		if (emails == null) {
			return new InternetAddress[0];
		}

		for (String email : emails) {
			if (!StringUtils.hasText(email)) {
				continue;
			}

			try {
				// InternetAddress.parse understands commas, so normalize semicolons first
				result.addAll(Arrays.asList(InternetAddress.parse(email.replaceAll("\\s*;\\s*", ","))));
			}
			catch (AddressException ex) {
				log.warn("Unable to parse recipient: {}", email);
			}
		}

		return result.toArray(new InternetAddress[0]);
	}
}