package com.pccw.schedule.controller;

import com.pccw.schedule.dto.report.MaskingReport;
import com.pccw.schedule.dto.report.ReportErrorVo;
import com.pccw.schedule.service.MaskingService;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EmailTestController {

  @Autowired MaskingService maskingService;

  // maps to HTTP GET http://localhost:8080/sendEmail
  @GetMapping("sendEmailSuccess")
  public ResponseEntity testEmail() {

    try {
      // maskingSvc.sendEmailSuccess();
    } catch (Exception e) {
      String errStr = ExceptionUtils.getStackTrace(e);
      return new ResponseEntity<String>(errStr, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return ResponseEntity.ok().build();
  }

  @GetMapping("sendEmailError")
  public ResponseEntity testEmailError() {

    try {
      // maskingSvc.sendEmailError();
    } catch (Exception e) {
      String errStr = ExceptionUtils.getStackTrace(e);
      return new ResponseEntity<String>(errStr, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return ResponseEntity.ok().build();
  }

  @GetMapping("masking")
  public ResponseEntity testMasking() {
    MaskingReport report = new MaskingReport();
    try {
      report = maskingService.maskStaffInfo();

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

      maskingService.sendEmailError(report);

      String errStr = ExceptionUtils.getStackTrace(e);
      return new ResponseEntity<String>(errStr, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return ResponseEntity.ok().build();
  }
}
