package org.eclipse.dex.server.demo.repositories;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.persistence.criteria.*;
import org.eclipse.dex.server.demo.db.models.TemporaryFile;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface TemporaryFileRepository extends DefaultQuery<TemporaryFile>, SessionFactoryAccessable {
	
	public static final Logger LOG = LoggerFactory.getLogger(TemporaryFileRepository.class);	

	public TemporaryFile findOneByKey(String key);	
	
	public TemporaryFile findOneByKey(String key, Session sharedSession);		
	
	public Long countByKey(String key);
	
	public ResultDataTable findAll(SearchParam searchParam);
	
	public ResultDataTable findAllByKeyIn(List<String> keyList);
	
	public TemporaryFile insert(TemporaryFile insert, Session sharedSession);
	
	public void deleteByKey(String key, Session sharedSession);
	
	//Multi Delete FileTemporary	
	public default void deleteFileTemporaryPeriod(String sd, String ed) throws Exception{
	    
		Session session = getSessionFactory().openSession();		
		session.beginTransaction();	
	
		SimpleDateFormat transMilliFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.KOREA);
		
		try {				
			
			//기간내 임시 파일 제거 - DB
			CriteriaBuilder builder = session.getCriteriaBuilder();	
			CriteriaDelete<TemporaryFile> cq = builder.createCriteriaDelete(TemporaryFile.class);
			Root<TemporaryFile> root = cq.from(TemporaryFile.class);			
		
			List<Predicate> andPredicates = new ArrayList<Predicate>();
			if(sd != null && !"".equals(sd)) {
				Date dt = transMilliFormat.parse(sd);
				Long sdUnixTime = dt.getTime();
			    LOG.info("sdUnixTime : " + sdUnixTime);
				Expression<Long> expressionDate = root.get("fileDate").as(Long.class);

				andPredicates.add(
						builder.greaterThanOrEqualTo(expressionDate, sdUnixTime));

			}
			if(ed != null && !"".equals(ed)) {
				Date dt = transMilliFormat.parse(ed);
				Long edUnixTime = dt.getTime();

				Expression<Long> expressionDate = root.get("fileDate").as(Long.class);
			    LOG.info("edUnixTime : " + edUnixTime);
				LOG.info("filedata: " + root.get("fileDate"));
			    andPredicates.add(
						builder.lessThan(expressionDate, edUnixTime));
			}			
			if(andPredicates.size()>0 ) {
				cq.where(builder.and(andPredicates.toArray(new Predicate[] {})));
			}

			session.createQuery(cq).executeUpdate();			
			session.getTransaction().commit();				
			
		} catch (Exception e) {
			session.getTransaction().rollback();
			throw e;		
		} finally {
			session.close();
		}	
	}		
}
