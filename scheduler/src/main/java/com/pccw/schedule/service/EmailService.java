package com.pccw.schedule.service;

import com.pccw.schedule.dto.email.EmailRequest;

public interface EmailService {
  void sendEmail(EmailRequest emailRequest);
}
