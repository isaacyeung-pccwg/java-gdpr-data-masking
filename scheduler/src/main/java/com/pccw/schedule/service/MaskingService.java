package com.pccw.schedule.service;

import com.pccw.schedule.dto.report.MaskingReport;

public interface MaskingService {
  void sendEmailSuccess(MaskingReport report);

  void sendEmailError(MaskingReport report);

  MaskingReport maskStaffInfo();
}
