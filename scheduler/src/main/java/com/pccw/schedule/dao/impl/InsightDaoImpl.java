package com.pccw.schedule.dao.impl;

import com.pccw.schedule.dao.InsightDao;
import com.pccw.schedule.dto.GenericCode;
import com.pccw.schedule.dto.StaffInfo;
import com.pccw.schedule.dto.email.RecipientGroup;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InsightDaoImpl implements InsightDao {

  private Logger log = LoggerFactory.getLogger(getClass());

  private final NamedParameterJdbcTemplate insightJdbcTemplate;

  @Autowired
  public InsightDaoImpl(NamedParameterJdbcTemplate insightJdbcTemplate) {
    this.insightJdbcTemplate = insightJdbcTemplate;
  }

  @Override
  public Set<String> getRecipientAddressForJob(String jobName) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("jobName", jobName);

    return new HashSet<>(
        insightJdbcTemplate.query(
            "SELECT email "
                + " FROM tblScheduleJobs job "
                + " JOIN tblJobsRecipients recipients ON job.id = recipients.jobid "
                + " WHERE jobname = :jobName",
            parameters,
            (rs, rowNum) -> rs.getString("email")));
  }

  @Override
  public List<RecipientGroup> getRecipientGroupForJob(String jobName) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("jobName", jobName);

    return insightJdbcTemplate.query(
        "SELECT r.loginname, r.emailtype, r.email, s.email "
            + " FROM tblScheduleJobs j "
            + " LEFT JOIN tblJobsRecipients r ON j.id = r.jobid "
            + " LEFT JOIN tblStaffInfo s ON r.loginName = s.loginName "
            + " WHERE j.jobname = :jobName ",
        parameters,
        (rs, rowNum) -> {
          if (rs.getString("s.email") != null && !"".equals(rs.getString("s.email"))) {
            return new RecipientGroup(rs.getString("r.emailtype"), rs.getString("s.email"));
          } else {
            return new RecipientGroup(rs.getString("r.emailtype"), rs.getString("r.email"));
          }
        });
  }

  @Override
  public List<StaffInfo> getStaffInfoByStaffNo(String staffNo) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("staffNo", staffNo);

    String query =
        "SELECT StaffNo, LoginName "
            + " FROM tblStaffInfo"
            + " WHERE StaffNo = :staffNo and DateQuit is NULL";
    return insightJdbcTemplate.query(query, parameters, new BeanPropertyRowMapper(StaffInfo.class));
  }

  @Override
  public List<GenericCode> getGenericCodeByCodeCat(String codeType, String codeCat) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("codeType", codeType);
    parameters.addValue("codeCat", codeCat);

    String query =
        "SELECT * " + " FROM tblGenericCode" + " WHERE CodeType = :codeType and CodeCat = :codeCat";
    return insightJdbcTemplate.query(
        query, parameters, new BeanPropertyRowMapper(GenericCode.class));
  }

  @Override
  public List<StaffInfo> getStaffInfoByDateQuit(LocalDate dateQuit) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("dateQuit", dateQuit);

    String query =
        "SELECT * FROM tblStaffInfo WHERE DateQuit < :dateQuit and StaffNameFirst not like '%***'";
    return insightJdbcTemplate.query(query, parameters, new BeanPropertyRowMapper(StaffInfo.class));
  }

  @Override
  public List<StaffInfo> updateStaffInfo(
      String staffNameFirst, String staffNameLast, String staffNickName, String loginName) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("staffNameFirst", staffNameFirst);
    parameters.addValue("staffNameLast", staffNameLast);
    parameters.addValue("staffNickName", staffNickName);
    parameters.addValue("loginName", loginName);

    String sql =
        "UPDATE tblStaffInfo SET StaffNameFirst = CONCAT(SUBSTR(:staffNameFirst, 1, 3), REPEAT('*', CHAR_LENGTH(:staffNameFirst) + 3)), StaffNameLast = CONCAT(SUBSTR(:staffNameLast, 1, 3), REPEAT('*', CHAR_LENGTH(:staffNameLast) + 3)), StaffNickName = CONCAT(SUBSTR(:staffNickName, 1, 3), REPEAT('*', CHAR_LENGTH(:staffNickName) + 3)) WHERE LoginName = :loginName";
    insightJdbcTemplate.update(sql, parameters);

    MapSqlParameterSource parameters2 = new MapSqlParameterSource();
    parameters2.addValue("loginName", loginName);
    String sql2 =
        "UPDATE tblStaffInfo SET StaffNameChinese = CONCAT(SUBSTR(StaffNameChinese, 1, 3), REPEAT('*', CHAR_LENGTH(StaffNameChinese) + 3)) WHERE LoginName = :loginName";
    insightJdbcTemplate.update(sql2, parameters2);

    log.info("Update Staff Info Successfully!");

    MapSqlParameterSource para = new MapSqlParameterSource();
    para.addValue("loginName", loginName);
    String query = "SELECT * " + " FROM tblStaffInfo WHERE LoginName = :loginName";
    return insightJdbcTemplate.query(query, para, new BeanPropertyRowMapper(StaffInfo.class));
  }
}
