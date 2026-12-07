package org.eclipse.dex.server.demo.scheduler;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;

import org.eclipse.dex.server.demo.services.TemporaryFileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

public class ScheduleJobProcess {
	
	private static final Logger LOG = LoggerFactory.getLogger(ScheduleJobProcess.class);
	private ScheduleConfig scheduleConfig;	
	private ObjectMapper mapper = new ObjectMapper();
	public ScheduleJobProcess(ScheduleConfig scheduleConfig) {
		this.scheduleConfig = scheduleConfig;
	}
		
	//스케줄링 Minutes
	public void jobProcessFileDelete(Date fireTime) {
		TemporaryFileService fileTemporaryService = new TemporaryFileService();
		
		SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.KOREA);  
		SimpleDateFormat fmtMilli = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.KOREA); 
    	LOG.info("jobProcessFileDelete fireTime : " + fmt.format(fireTime));
    	
		ExecutorService executorService = Executors.newFixedThreadPool(10);

		Runnable runnable = new Runnable() {
			
			@Override
			public void run() {
				
				//스레드에게 시킬 작업 내용
				ThreadPoolExecutor threadPoolExecutor = (ThreadPoolExecutor) executorService;				
				int poolSize = threadPoolExecutor.getPoolSize();//스레드 풀 사이즈 얻기
				
				//하루 전 날짜로 삭제 처리
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(fireTime);
				LOG.info("calendar fireTime : " + calendar.getTime().toString() );
				calendar.add(Calendar.DATE, -1);		//1 일 전
				LOG.info("calendar endTime : " + calendar.getTime().toString() );
				String ed = fmtMilli.format(calendar.getTime());
				LOG.info("ed : " + ed);
				
				String rtnMessage ="";
				
				try {					
					fileTemporaryService.deleteFileTemporaryPeriod(null, ed);
					rtnMessage="FileDelete Scheduler Success!!!";
					LOG.info(rtnMessage);	
					
				} catch (Exception e) {					
					e.printStackTrace();
					rtnMessage="FileDelete scheduler error : " + e.getMessage();
					LOG.error(rtnMessage);							
				}
			}
		};
            
		Future future = executorService.submit(runnable);                
        try {
            future.get();                                        
        } catch (InterruptedException e) {
        	LOG.error("InterruptedException : " + e.getMessage());
        	e.printStackTrace();
        } catch (ExecutionException e) {
        	LOG.error("ExecutionException : " + e.getMessage());
        	e.printStackTrace();
        }
        
		//콘솔 출력 시간을 주기 위해 메인스레드 0.01초 sleep을 걸어둠.
		try {
			Thread.sleep(10);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}     
		 //스레드풀 종료
	    executorService.shutdown();
	    LOG.info("+++++ Schedule FileDelete End +++++");
    

	}
}
