package com.pccw.schedule.dao;

import com.pccw.schedule.dto.GenericCode;
import com.pccw.schedule.dto.StaffInfo;
import com.pccw.schedule.dto.email.RecipientGroup;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface InsightDao {

  Set<String> getRecipientAddressForJob(String jobName);

  List<RecipientGroup> getRecipientGroupForJob(String jobName);

  List<StaffInfo> getStaffInfoByStaffNo(String staffNo);

  List<GenericCode> getGenericCodeByCodeCat(String codeType, String codeCat);

  List<StaffInfo> getStaffInfoByDateQuit(LocalDate dateQuit);

  List<StaffInfo> updateStaffInfo(
      String staffNameFirst, String staffNameLast, String staffNickName, String loginName);
}
