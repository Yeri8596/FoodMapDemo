package com.ispan.foodmap_final.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class MailService {
	
	@Autowired
    private JavaMailSender mailSender;
	
	//店家審核成功
    public void sendApprovalEmail(String text, String storeName) {
    	try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(msg, "UTF-8");
            helper.setFrom("eeit150test@gmail.com", "食時相伴"); // 和 spring.mail.username 對齊
            helper.setTo(text);
            helper.setSubject("店家審核通過通知");
            helper.setText("您好，您的店家「" + storeName + "」已審核通過！", false);
            mailSender.send(msg);
        } catch (Exception e) {
            // log 並向上拋出給 Controller 轉人話
            throw new IllegalStateException("寄信失敗：" + e.getMessage(), e);
        }
    }
    
    
    //店家審核失敗
    public void sendRejectEmail(String text, String storeName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(text);
        message.setSubject("店家審核未通過通知");
        message.setText("親愛的 " + storeName + " 店家您好，\n\n" +
                        "很抱歉，您的店家審核未通過。\n" +
                        "若有疑問，請聯繫我們的管理員。\n\n感謝！");
        mailSender.send(message);
    }
}
