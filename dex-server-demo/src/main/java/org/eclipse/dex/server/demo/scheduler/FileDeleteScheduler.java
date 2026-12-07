package org.eclipse.dex.server.demo.scheduler;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.TriggerBuilder;
import org.quartz.impl.StdSchedulerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class FileDeleteScheduler {

	private static final Logger LOG = LoggerFactory.getLogger(FileDeleteScheduler.class);

	private static Scheduler scheduler = null;

	public static ScheduleConfig scheduleConfig;

	public FileDeleteScheduler() {

	}

	public FileDeleteScheduler(ScheduleConfig scheduleConfig) {
		super();
		this.scheduleConfig = scheduleConfig;
	}

	public static Scheduler getScheduler() {
		return scheduler;
	}

	public static void setScheduler(Scheduler scheduler) {
		FileDeleteScheduler.scheduler = scheduler;
	}

	public static void start() {

		// LOG.info("DataSchedulerSet : " + scheduleConfig.getExpression());
		/*
		LOG.debug("DataScheduler startDate : " + scheduleConfig.getStartDate() + ", endate : "
				+ scheduleConfig.getEndDate() + ", startDateTime : " + scheduleConfig.getStartDateTime()
				+ ", endDateTime : " + scheduleConfig.getEndDateTime());
		*/
		try {

			if (scheduler != null)
				destroy();
			scheduler = StdSchedulerFactory.getDefaultScheduler();
			Scheduler sched = StdSchedulerFactory.getDefaultScheduler();

		
			// 3)File Delete Scheduler--------------------------------------------
			JobDetail jobDetailFile = JobBuilder.newJob(JobFileDelete.class)
					.withIdentity("deleteFileJob", "filetemporary").build();
			jobDetailFile.getJobDataMap().put(JobFileDelete.class.getName(), scheduleConfig);
			String cronExpressionFile = scheduleConfig.getSchedulingExpressionDeleteFile();
			LOG.info("cronExpressionFile >>>> : " + cronExpressionFile);
					
			CronTrigger crontriggerFile = TriggerBuilder.newTrigger().forJob(jobDetailFile)
					.withSchedule(CronScheduleBuilder.cronSchedule(cronExpressionFile)).build();

			JobKey jobKeyFile = jobDetailFile.getKey();
			sched.scheduleJob(jobDetailFile, crontriggerFile);
			// ------------------------------------------------------------
			
			scheduler.getContext().put("context", scheduleConfig);
			scheduler.start();
			SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.KOREA);

			Date date = new Date();
			Calendar cal = Calendar.getInstance();
			cal.setTime(date);
			LOG.info("##### Scheduler Start : " + fmt.format(cal.getTime()) + " #####" );

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void destroy() {
		if (scheduler == null)
			return;

		try {
			scheduler.shutdown();
		} catch (SchedulerException e) {
			e.printStackTrace();
		}
	}

	private static void ErrorMessage(String msg) {
		LOG.error("DataReadScheduler Scheduler Error Message : " + msg);
	}
}
