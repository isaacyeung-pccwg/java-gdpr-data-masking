package com.pccw.schedule.config;

import static com.pccw.common.service.CommonConstant.TIMEZONE_ID;

import com.pccw.schedule.job.MaskingJob;
import java.util.Objects;
import java.util.TimeZone;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.quartz.SchedulerFactoryBeanCustomizer;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.CronTriggerFactoryBean;
import org.springframework.scheduling.quartz.JobDetailFactoryBean;

@Configuration
public class QuartzConfig {

  // @Value("${report.job.cron.expression}")
  // private String cronExpression;

  @Value("${masking.job.cron.expression}")
  private String maskingJobCronExpression;

  @Value("${masking.job.name}")
  private String maskingJobName;

  @Bean
  public SchedulerFactoryBeanCustomizer schedulerFactoryBeanCustomizer(
      DataSource dataSource, ApplicationContext applicationContext) {
    return bean -> {
      bean.setDataSource(dataSource);
      bean.setOverwriteExistingJobs(true);
      bean.setTriggers(maskingJobTriggerFactory().getObject());
      AutoWiringSpringBeanJobFactory jobFactory = new AutoWiringSpringBeanJobFactory();
      jobFactory.setApplicationContext(applicationContext);
      bean.setJobFactory(jobFactory);
    };
  }

  @Bean
  public JobDetailFactoryBean maskingJobFactory() {
    JobDetailFactoryBean jobDetailFactory = new JobDetailFactoryBean();
    jobDetailFactory.setJobClass(MaskingJob.class);
    jobDetailFactory.setName(maskingJobName);
    jobDetailFactory.setDurability(true);
    jobDetailFactory.setRequestsRecovery(true);
    return jobDetailFactory;
  }

  @Bean
  public CronTriggerFactoryBean maskingJobTriggerFactory() {
    CronTriggerFactoryBean cronTriggerFactoryBean = new CronTriggerFactoryBean();
    cronTriggerFactoryBean.setName(maskingJobName);
    cronTriggerFactoryBean.setJobDetail(
        Objects.requireNonNull(
            maskingJobFactory().getObject(), "maskingJobFactory instance shouldn't be null"));
    cronTriggerFactoryBean.setTimeZone(TimeZone.getTimeZone(TIMEZONE_ID));
    cronTriggerFactoryBean.setCronExpression(maskingJobCronExpression);

    return cronTriggerFactoryBean;
  }
}
