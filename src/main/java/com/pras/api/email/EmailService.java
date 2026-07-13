package com.pras.api.email;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendOtp(String to, String otp) {

        try {

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);

            helper.setFrom(
                    "solidy789@gmail.com",
                    "PRAS Security"
            );

            helper.setSubject("PRAS Password Recovery Code");

            helper.setText("""
                    <div style="
                        font-family:Arial,sans-serif;
                        background:#F5F1EA;
                        padding:30px;
                    ">

                        <div style="
                            max-width:600px;
                            margin:auto;
                            background:#FFFFFF;
                            border:1px solid #DDD7CF;
                            border-radius:18px;
                            overflow:hidden;
                            box-shadow:0 15px 35px rgba(43,43,43,.08);
                        ">

                            <div style="
                                background:linear-gradient(135deg,#4E4C44,#2B2B2B);
                                color:#FFFFFF;
                                padding:28px;
                                text-align:center;
                            ">

                                <h2 style="
                                    margin:0;
                                    font-size:28px;
                                    letter-spacing:1px;
                                ">
                                    PRAS Security
                                </h2>

                            </div>

                            <div style="
                                padding:40px;
                                background:#FFFFFF;
                            ">

                                <h3 style="
                                    margin-top:0;
                                    color:#2B2B2B;
                                ">
                                    Hello,
                                </h3>

                                <p style="
                                    color:#6E6B65;
                                    line-height:1.8;
                                ">
                                    We received a request to reset your password.
                                </p>

                                <p style="
                                    color:#6E6B65;
                                    line-height:1.8;
                                ">
                                    Use the verification code below:
                                </p>

                                <div style="
                                    background:#FAF8F4;
                                    border:2px dashed #C6A15B;
                                    border-radius:16px;
                                    padding:15px;
                                    text-align:center;
                                    margin:35px 0;
                                ">

                                    <span style="
                                        font-size:38px;
                                        font-weight:700;
                                        letter-spacing:10px;
                                        color:#C6A15B;
                                    ">
                                        %s
                                    </span>

                                </div>

                                <div style="
                                    background:#FAF8F4;
                                    border-left:5px solid #C6A15B;
                                    padding:18px;
                                    border-radius:12px;
                                    margin-bottom:25px;
                                ">

                                    <p style="
                                        margin:0;
                                        color:#4E4C44;
                                        line-height:1.8;
                                    ">
                                        This verification code will expire in
                                        <strong style="color:#2B2B2B;">
                                            10 minutes
                                        </strong>.
                                    </p>

                                </div>

                                <p style="
                                    color:#6E6B65;
                                    line-height:1.8;
                                ">
                                    If you didn't request a password reset,
                                    you can safely ignore this email.
                                </p>

                                <hr style="
                                    border:none;
                                    border-top:1px solid #DDD7CF;
                                    margin:35px 0 20px;
                                ">

                                <p style="
                                    text-align:center;
                                    color:#8C8478;
                                    font-size:13px;
                                    margin:0;
                                ">
                                    © PRAS API Platform
                                </p>

                            </div>

                        </div>

                    </div>
                    """.formatted(otp), true);

            mailSender.send(message);

        } catch (Exception ex) {

            throw new RuntimeException(ex);

        }

    }

}