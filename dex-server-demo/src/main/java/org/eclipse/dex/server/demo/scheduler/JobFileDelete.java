package org.eclipse.dex.server.demo.scheduler;

import java.util.Date;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.PersistJobDataAfterExecution;
import org.quartz.SchedulerContext;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@PersistJobDataAfterExecution
@DisallowConcurrentExecution
public class JobFileDelete implements Job {

	private static final Logger LOG = LoggerFactory.getLogger(JobFileDelete.class);

	ScheduleJobProcess scheduleJobProcess;
	
	@Override
	public void execute(JobExecutionContext context) throws JobExecutionException {
		SchedulerContext schedulerContext = null;
		ScheduleConfig scheduleConfig = null;
		Date fireTime =context.getFireTime();		
		LOG.debug("FileDelete context fireTime : "+ fireTime);
		try {
			schedulerContext = context.getScheduler().getContext();
			scheduleConfig = (ScheduleConfig) schedulerContext.get("context");
			
			if (scheduleJobProcess == null) {
				scheduleJobProcess = new ScheduleJobProcess(scheduleConfig);
			}
			
			scheduleJobProcess.jobProcessFileDelete(fireTime);

		} catch (SchedulerException e1) {
			LOG.error("execute error : " + e1.getMessage());
			e1.printStackTrace();
		}
	}
}
