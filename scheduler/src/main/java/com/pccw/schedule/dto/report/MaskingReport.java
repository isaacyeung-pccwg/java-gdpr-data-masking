package com.pccw.schedule.dto.report;

import com.pccw.schedule.dto.StaffInfo;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class MaskingReport {
  private ZonedDateTime executionDateTime;
  private Integer total;
  private LocalDate dateQuit;
  private Period period;
  private List<StaffInfo> staffInfoList;
  private List<ReportErrorVo> errors = new ArrayList<>();

  public ZonedDateTime getExecutionDateTime() {
    return executionDateTime;
  }

  public void setExecutionDateTime(ZonedDateTime executionDateTime) {
    this.executionDateTime = executionDateTime;
  }

  public Integer getTotal() {
    return total;
  }

  public void setTotal(Integer total) {
    this.total = total;
  }

  public LocalDate getDateQuit() {
    return dateQuit;
  }

  public void setDateQuit(LocalDate dateQuit) {
    this.dateQuit = dateQuit;
  }

  public Period getPeriod() {
    return period;
  }

  public void setPeriod(Period period) {
    this.period = period;
  }

  public List<StaffInfo> getStaffInfoList() {
    return staffInfoList;
  }

  public void setStaffInfoList(List<StaffInfo> staffInfoList) {
    this.staffInfoList = staffInfoList;
  }

  public List<ReportErrorVo> getErrors() {
    return errors;
  }

  public void setErrors(List<ReportErrorVo> errors) {
    this.errors = errors;
  }

  // public static final class MaskingReportBuilder {
  // private LocalDate executionDate;
  // private Integer total;
  // private LocalDate dateQuit;
  // private List<StaffInfo> staffInfoList;
  //
  // private MaskingReportBuilder() {
  // }
  //
  // public static MaskingReportBuilder aMaskingReport() {
  // return new MaskingReportBuilder();
  // }
  //
  // public MaskingReportBuilder withExecutionDate(LocalDate executionDate) {
  // this.executionDate = executionDate;
  // return this;
  // }
  //
  // public MaskingReportBuilder withTotal(Integer total) {
  // this.total = total;
  // return this;
  // }
  //
  // public MaskingReportBuilder withDateQuit(LocalDate dateQuit) {
  // this.dateQuit = dateQuit;
  // return this;
  // }
  //
  // public MaskingReportBuilder withStaffInfoList(List<StaffInfo> staffInfoList)
  // {
  // this.staffInfoList = staffInfoList;
  // return this;
  // }
  //
  // public MaskingReport build() {
  // MaskingReport maskingReport = new MaskingReport();
  // maskingReport.executionDate = this.executionDate;
  // maskingReport.total = this.total;
  // maskingReport.dateQuit = this.dateQuit;
  // maskingReport.staffInfoList = this.staffInfoList;
  // return maskingReport;
  // }
  // }
}
