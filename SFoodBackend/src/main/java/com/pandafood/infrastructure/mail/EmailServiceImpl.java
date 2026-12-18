package com.pandafood.infrastructure.mail;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pandafood.common.AppException;
import com.pandafood.common.ErrorCode;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${app.mail.from-name:SFood}")
    private String mailFromName;

    @Value("${app.mail.brevo-api-key:}")
    private String brevoApiKey;

    @Override
    @Async
    public void sendSimpleEmail(String to, String subject, String body) {
        try {
            if (isBrevoConfigured()) {
                sendViaBrevoApi(to, subject, body, null);
                log.info("Sent simple email via Brevo API to {}", to);
                return;
            }
            ensureMailConfigured();
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailUsername.trim());
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Sent simple email via SMTP to {}", to);
        } catch (Exception e) {
            log.error("Failed to send simple email to {}: {}", to, e.getMessage(), e);
        }
    }

    @Override
    @Async
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        try {
            if (isBrevoConfigured()) {
                sendViaBrevoApi(to, subject, null, htmlContent);
                log.info("Sent HTML email via Brevo API to {}", to);
                return;
            }
            sendMimeEmailSync(to, subject, null, htmlContent);
        } catch (Exception e) {
            log.error("Failed to send HTML email to {}: {}", to, e.getMessage(), e);
        }
    }

    /**
     * Gửi email OTP đồng bộ (ưu tiên Brevo HTTPS API khi chạy trên Render Free; fallback SMTP khi chạy local).
     */
    @Override
    public void sendOtpEmail(String to, String otp) {
        String subject = "[SFood] Mã xác thực OTP của bạn: " + otp;
        String plainText = "Chào bạn,\n\n"
                + "Mã OTP xác thực của bạn trên SFood là: " + otp + "\n"
                + "Mã có hiệu lực trong vòng 5 phút. Vui lòng không chia sẻ mã này cho bất kỳ ai.\n\n"
                + "Trân trọng,\nĐội ngũ SFood.";
        String htmlContent = buildOtpHtml(otp);

        try {
            if (isBrevoConfigured()) {
                sendViaBrevoApi(to, subject, plainText, htmlContent);
                log.info("Sent OTP email via Brevo HTTPS API to {}", to);
            } else {
                ensureMailConfigured();
                sendMimeEmailSync(to, subject, plainText, htmlContent);
                log.info("Sent OTP email via SMTP to {}", to);
            }
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to send OTP email to {}: {}", to, e.getMessage(), e);
            throw new AppException(
                    ErrorCode.EMAIL_SERVICE_UNAVAILABLE,
                    "Không thể gửi email OTP lúc này. Vui lòng kiểm tra cấu hình email (BREVO_API_KEY / SMTP) hoặc thử lại sau."
            );
        }
    }

    private boolean isBrevoConfigured() {
        return brevoApiKey != null && !brevoApiKey.trim().isEmpty()
                && mailUsername != null && !mailUsername.trim().isEmpty();
    }

    private void sendViaBrevoApi(String to, String subject, String plainText, String htmlContent) throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        Map<String, String> sender = new LinkedHashMap<>();
        sender.put("name", mailFromName != null && !mailFromName.isBlank() ? mailFromName.trim() : "SFood");
        sender.put("email", mailUsername.trim());
        payload.put("sender", sender);
        payload.put("to", List.of(Map.of("email", to.trim())));
        payload.put("subject", subject);
        if (htmlContent != null && !htmlContent.isBlank()) {
            payload.put("htmlContent", htmlContent);
        }
        if (plainText != null && !plainText.isBlank()) {
            payload.put("textContent", plainText);
        }

        String json = objectMapper.writeValueAsString(payload);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BREVO_API_URL))
                .timeout(Duration.ofSeconds(15))
                .header("api-key", brevoApiKey.trim())
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IllegalStateException("Brevo API HTTP " + resp.statusCode() + ": " + resp.body());
        }
    }

    private void sendMimeEmailSync(String to, String subject, String plainText, String htmlContent) throws Exception {
        ensureMailConfigured();
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        boolean multipart = plainText != null && !plainText.isBlank();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, multipart, StandardCharsets.UTF_8.name());
        helper.setFrom(new InternetAddress(mailUsername.trim(), mailFromName, StandardCharsets.UTF_8.name()));
        helper.setTo(to);
        helper.setSubject(subject);
        if (multipart) {
            helper.setText(plainText, htmlContent);
        } else {
            helper.setText(htmlContent, true);
        }
        mailSender.send(mimeMessage);
    }

    private void ensureMailConfigured() {
        if (mailSender == null
                || mailUsername == null || mailUsername.isBlank()
                || mailPassword == null || mailPassword.isBlank()) {
            log.error("SMTP chua duoc cau hinh! Vui long dien MAIL_USERNAME va MAIL_PASSWORD trong PandaFoodBackend/.env");
            throw new AppException(
                    ErrorCode.EMAIL_SERVICE_UNAVAILABLE,
                    "Hệ thống gửi email chưa được cấu hình SMTP (MAIL_USERNAME / MAIL_PASSWORD)."
            );
        }
    }

    private String buildOtpHtml(String otp) {
        return """
                <!DOCTYPE html>
                <html lang="vi">
                <head><meta charset="UTF-8"></head>
                <body style="margin:0;padding:0;background-color:#F4F6F4;font-family:Arial,Helvetica,sans-serif;color:#161816;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="padding:28px 16px;">
                    <tr>
                      <td align="center">
                        <table width="100%%" cellpadding="0" cellspacing="0" style="max-width:480px;background:#FFFFFF;border-radius:16px;border:1px solid #E2E7E0;overflow:hidden;">
                          <tr>
                            <td style="background:#43A018;padding:22px 24px;text-align:center;">
                              <div style="font-size:26px;font-weight:800;color:#FFFFFF;letter-spacing:-0.5px;">SFood</div>
                              <div style="font-size:13px;color:#E4F4DA;margin-top:4px;">Xác thực tài khoản sinh viên</div>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:28px 24px;">
                              <p style="margin:0 0 12px 0;font-size:15px;">Chào bạn,</p>
                              <p style="margin:0 0 20px 0;font-size:14px;line-height:1.6;color:#4A4E4A;">
                                Dưới đây là mã xác thực OTP dùng để xác nhận địa chỉ email của bạn trên ứng dụng <strong>SFood</strong>:
                              </p>
                              <div style="background:#EAF6E2;border:1px dashed #43A018;border-radius:12px;padding:18px;text-align:center;margin:0 0 20px 0;">
                                <span style="font-size:32px;font-weight:800;letter-spacing:8px;color:#2F7D12;">%s</span>
                              </div>
                              <p style="margin:0 0 8px 0;font-size:13px;color:#4A4E4A;">
                                • Mã OTP có hiệu lực trong vòng <strong>5 phút</strong>.
                              </p>
                              <p style="margin:0 0 18px 0;font-size:13px;color:#4A4E4A;">
                                • Tuyệt đối không chia sẻ mã này cho bất kỳ ai để bảo vệ tài khoản của bạn.
                              </p>
                              <hr style="border:none;border-top:1px solid #E2E7E0;margin:20px 0;">
                              <p style="margin:0;font-size:12px;color:#7A807A;text-align:center;">
                                Nếu bạn không yêu cầu mã này, vui lòng bỏ qua email.<br>
                                © SFood — Ứng dụng ẩm thực sinh viên
                              </p>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(otp);
    }
}
