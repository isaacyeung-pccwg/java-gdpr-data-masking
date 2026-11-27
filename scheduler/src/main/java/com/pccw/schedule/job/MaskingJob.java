package com.pccw.schedule.job;

import static com.pccw.schedule.dto.report.Constants.JOB_COMPLETED_MESSAGE;

import com.pccw.schedule.dto.report.MaskingReport;
import com.pccw.schedule.dto.report.ReportErrorVo;
import com.pccw.schedule.service.MaskingService;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MaskingJob implements Job {

  private Logger log = LoggerFactory.getLogger(getClass());

  @Autowired private MaskingService maskingService;
  MaskingReport report = new MaskingReport();

  @Override
  public void execute(JobExecutionContext context) throws JobExecutionException {
    log.info(
        "Job ** {} ** fired @ {}",
        context.getJobDetail().getKey().getName(),
        context.getFireTime());

    // http://www.quartz-scheduler.org/documentation/best-practices.html
    // A Job’s execute method should contain a try-catch block that handles all
    // possible exceptions.
    try {
      report = maskingService.maskStaffInfo();
      log.info("Masked Staff Information!");

      maskingService.sendEmailSuccess(report);

    } catch (Exception e) {
      if (report.getExecutionDateTime() == null) {
        report.setExecutionDateTime(ZonedDateTime.now(ZoneId.of("Asia/Hong_Kong")));
      }
      if (report.getTotal() == null) {
        report.setTotal(0);
      }

      ReportErrorVo errorVo = new ReportErrorVo();
      errorVo.setType("Staff");
      errorVo.setKey("N/A");
      errorVo.setReason(ExceptionUtils.getMessage(e));
      report.getErrors().add(errorVo);

      log.error("Unexpected error occurred while running report job {}", e.getMessage(), e);
      maskingService.sendEmailError(report);

      return;
    }

    log.info(JOB_COMPLETED_MESSAGE + " Next report job scheduled @ {}", context.getNextFireTime());
  }
}
