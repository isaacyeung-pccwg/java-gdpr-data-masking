package com.pccw.schedule.service.impl;

import com.pccw.schedule.dao.InsightDao;
import com.pccw.schedule.dto.GenericCode;
import com.pccw.schedule.dto.StaffInfo;
import com.pccw.schedule.dto.email.EmailRequest;
import com.pccw.schedule.dto.email.Recipient;
import com.pccw.schedule.dto.email.RecipientGroup;
import com.pccw.schedule.dto.email.RecipientGroupType;
import com.pccw.schedule.dto.report.MaskingReport;
import com.pccw.schedule.service.EmailService;
import com.pccw.schedule.service.MaskingService;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.mail.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

@Service
public class MaskingServiceImpl implements MaskingService {

  private Logger log = LoggerFactory.getLogger(getClass());

  private final InsightDao insightDao;
  private final EmailService emailService;
  private final SpringTemplateEngine templateEngine;

  @Value("${mail.from}")
  private String from;

  @Value("${masking.job.name}")
  private String maskingJobName;

  @Value("${masking.job.cat.staff}")
  private String staffCat;

  @Autowired
  public MaskingServiceImpl(
      InsightDao insightDao, EmailService emailService, SpringTemplateEngine templateEngine) {
    this.insightDao = insightDao;
    this.emailService = emailService;
    this.templateEngine = templateEngine;
  }

  @Override
  public void sendEmailSuccess(MaskingReport report) {
    List<RecipientGroup> recipientGroup = insightDao.getRecipientGroupForJob(maskingJobName);

    Set<String> recipients =
        recipientGroup.stream()
            .filter(recipient -> recipient.getEmailType() == RecipientGroupType.SUCCESS)
            .map(recipient -> recipient.getEmailAddress())
            .collect(Collectors.toSet());
    sendReportToRecipientWhenSuccess(report, recipients);
  }

  @Override
  public void sendEmailError(MaskingReport report) {
    List<RecipientGroup> recipientGroup = insightDao.getRecipientGroupForJob(maskingJobName);

    Set<String> recipients =
        recipientGroup.stream()
            .filter(recipient -> recipient.getEmailType() == RecipientGroupType.ERROR)
            .map(recipient -> recipient.getEmailAddress())
            .collect(Collectors.toSet());
    sendReportToRecipientWhenError(report, recipients);
  }

  private void sendReportToRecipientWhenSuccess(MaskingReport report, Set<String> recipients) {

    Context context = new Context();
    context.setVariable("report", report);

    String content = templateEngine.process("MaskingReport", context);

    emailService.sendEmail(
        EmailRequest.EmailRequestBuilder.anEmailRequest()
            .withText(content)
            .withSubject("GDPR - Summary Report - Success") // goto constants
            .withFrom(from)
            .withRecipients(
                recipients.stream()
                    .map(email -> new Recipient(Message.RecipientType.TO, email))
                    .collect(Collectors.toList()))
            .build());
  }

  private void sendReportToRecipientWhenError(MaskingReport report, Set<String> recipients) {

    Context context = new Context();
    context.setVariable("report", report);

    String content = templateEngine.process("MaskingReport", context);

    emailService.sendEmail(
        EmailRequest.EmailRequestBuilder.anEmailRequest()
            .withText(content)
            .withSubject("GDPR - Summary Report - Error")
            .withFrom(from)
            .withRecipients(
                recipients.stream()
                    .map(email -> new Recipient(Message.RecipientType.TO, email))
                    .collect(Collectors.toList()))
            .build());
  }

  @Override
  public MaskingReport maskStaffInfo() {
    MaskingReport report = new MaskingReport();

    List<GenericCode> genericCodeGroup =
        insightDao.getGenericCodeByCodeCat(maskingJobName, staffCat);

    LocalDate dateQuit = LocalDate.now();
    dateQuit = dateQuit.minusMonths(Integer.parseInt(genericCodeGroup.get(0).getCodeValue()));
    // dateQuit = dateQuit.minusMonths(Integer.parseInt("1500"));
    log.info("dateQuit = " + dateQuit);

    List<StaffInfo> staffInfoList = insightDao.getStaffInfoByDateQuit(dateQuit);
    // List<StaffInfo> maskedStaffList = new ArrayList<StaffInfo>();

    report.setExecutionDateTime(ZonedDateTime.now(ZoneId.of("Asia/Hong_Kong")));
    report.setTotal(staffInfoList.size());
    report.setDateQuit(dateQuit);

    Period diff = Period.between(dateQuit.withDayOfMonth(1), LocalDate.now().withDayOfMonth(1));
    report.setPeriod(diff);

    for (StaffInfo staff : staffInfoList) {
      // String originalStaffNo = staff.getStaffNo();
      List<StaffInfo> maskedStaff =
          insightDao.updateStaffInfo(
              staff.getStaffNameFirst(),
              staff.getStaffNameLast(),
              staff.getStaffNickName(),
              staff.getLoginName());
      // maskedStaff.get(0).setOriginalStaffNo(originalStaffNo);
      // maskedStaffList.addAll(maskedStaff);
    }

    // return
    // MaskingReport.MaskingReportBuilder.aMaskingReport().withExecutionDate(LocalDate.now())
    // .withTotal(staffInfoList.size()).withDateQuit(dateQuit).build();
    return report;
  }
}
