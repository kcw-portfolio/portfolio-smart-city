package org.eclipse.dex.server.demo.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.ws.rs.core.Response.Status;

import org.apache.commons.lang3.math.NumberUtils;
import org.eclipse.dex.server.demo.db.models.DataRecordCurrentNumber;
import org.eclipse.dex.server.demo.db.models.DataRecordCurrentStr;
import org.eclipse.dex.server.demo.db.models.DataRecordNumber;
import org.eclipse.dex.server.demo.db.models.DataRecordStr;
import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.DataRecordCurrentNumberRepository;
import org.eclipse.dex.server.demo.repositories.DataRecordCurrentStrRepository;
import org.eclipse.dex.server.demo.repositories.DataRecordNumberRepository;
import org.eclipse.dex.server.demo.repositories.DataRecordStrRepository;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DashboardService {

	private static final Logger LOG = LoggerFactory.getLogger(DashboardService.class);	

	private HierarchyItemService itemService = new HierarchyItemService();
	private DeviceService deviceService = new DeviceService();
	
	private DataRecordCurrentNumberRepository currentNumberRepository = RepositoryInterceptor.generateRepository(DataRecordCurrentNumberRepository.class);		
	private DataRecordCurrentStrRepository currentStrRepository = RepositoryInterceptor.generateRepository(DataRecordCurrentStrRepository.class);	
	private DataRecordNumberRepository numberRepository = RepositoryInterceptor.generateRepository(DataRecordNumberRepository.class);		
	private DataRecordStrRepository strRepository = RepositoryInterceptor.generateRepository(DataRecordStrRepository.class);	
	
	private Executor commandExecutor = Executors.newFixedThreadPool(30);

	public Map<String, Float> findLastNumberValue(List<String> resourceList) {
		Map<String, Float> result;	
		List<DataRecordCurrentNumber> totalCurrentNumbers = new ArrayList<>();
		List<DataRecordCurrentNumber> temp;
		String[] splited;
		
		Map<String, List<String>> convert = resourceList.stream().map(x -> x.split("/", 2)).collect(
				Collectors.groupingBy(z -> z[1], Collectors.mapping(z -> z[0], Collectors.toList())));
		
		for(String k : convert.keySet()) {
			splited = k.split("/");
			temp = (List<DataRecordCurrentNumber>) currentNumberRepository
					.findAllByObjectIdAndObjectInstanceIdAndResourceIdAndEndpointIn(Integer.parseInt(splited[0]),
							Integer.parseInt(splited[1]), Integer.parseInt(splited[2]), convert.get(k))
					.getData();
			
			if(temp != null) {
				totalCurrentNumbers.addAll(temp);
			}
		}
		
		result = totalCurrentNumbers.stream()
				.collect(Collectors.toMap(
						z -> String.format("%s/%d/%d/%d", z.getEndpoint(), z.getObjectId(), z.getObjectInstanceId(), z.getResourceId()),
						y -> y.getValue()));	
			    
	    return result;	    
	}
	
	public Map<String, String> findLastStringValue(List<String> resourceList) {
		Map<String, String> result;	
		List<DataRecordCurrentStr> totalCurrentNumbers = new ArrayList<>();
		List<DataRecordCurrentStr> temp;
		String[] splited;
		
		Map<String, List<String>> convert = resourceList.stream().map(x -> x.split("/", 2)).collect(
				Collectors.groupingBy(z -> z[1], Collectors.mapping(z -> z[0], Collectors.toList())));
		
		for(String k : convert.keySet()) {
			splited = k.split("/");
			temp = (List<DataRecordCurrentStr>) currentStrRepository
					.findAllByObjectIdAndObjectInstanceIdAndResourceIdAndEndpointIn(Integer.parseInt(splited[0]),
							Integer.parseInt(splited[1]), Integer.parseInt(splited[2]), convert.get(k))
					.getData();
			
			if(temp != null) {
				totalCurrentNumbers.addAll(temp);
			}
		}
		
		result = totalCurrentNumbers.stream()
				.collect(Collectors.toMap(
						z -> String.format("%s/%d/%d/%d", z.getEndpoint(), z.getObjectId(), z.getObjectInstanceId(), z.getResourceId()),
						y -> y.getValue()));	
			    
	    return result;	    
	}	
	
	public Map<String, List<Object>> findValueInPeriod(Date from, Date to, List<String> parameters, boolean isString) {
		
		List<DataRecordNumber> nb = new ArrayList<>();
		List<DataRecordStr> str = new ArrayList<>();
		
		Map<String, List<Object>> result;	
		
		String[] splited;
		
		Map<String, List<String>> convert = parameters.stream().map(x -> x.split("/", 2)).collect(
				Collectors.groupingBy(z -> z[1], Collectors.mapping(z -> z[0], Collectors.toList())));
		
		for(String k : convert.keySet()) {
			splited = k.split("/");			
			
			if(isString) {
				str.addAll(strRepository.findAllInPeriod(from, to, Integer.parseInt(splited[0]), Integer.parseInt(splited[1]), Integer.parseInt(splited[2]), convert.get(k)));
			}else {
				nb.addAll(numberRepository.findAllInPeriod(from, to, Integer.parseInt(splited[0]), Integer.parseInt(splited[1]), Integer.parseInt(splited[2]), convert.get(k)));
			}						
		}		
		
		if(isString) {	
			result = str.stream().collect(
					Collectors.groupingBy(z -> String.format("%s/%d/%d/%d", z.getEndpoint(), z.getObjectId(), z.getObjectInstanceId(), z.getResourceId()),
							Collectors.mapping(x -> new Object[] {x.getInserted(), x.getValue()}, Collectors.toList())));		
		}else {
			result = nb.stream().collect(
					Collectors.groupingBy(z -> String.format("%s/%d/%d/%d", z.getEndpoint(), z.getObjectId(), z.getObjectInstanceId(), z.getResourceId()),
							Collectors.mapping(x -> new Object[] {x.getInserted(), x.getValue()}, Collectors.toList())));			
		}
		
		return result;
	}
	
	public Map<String, Object> summary(Map<String, Object> reqMap) {	
		List<String> dataSet = (List<String>) reqMap.get("dataset");		
		List<Long> seqs = dataSet.stream().map(x -> Long.parseLong(x.split("/")[0])).distinct().collect(Collectors.toList());		
		
		if(seqs.size() != itemService.getExistCount(seqs)) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST.setArgs("HierarchyItem"));
		}
		
		return summaryRequest(reqMap); 		  
	}		
	
	private Map<String, Object> summaryRequest(Map<String, Object> reqMap) {
		/*
		 * resultset statement 등은 conenction에 종속
		 */	
		
		Map<String, Object> result = new HashMap<String, Object>();
		Map<String, Object> inner = new HashMap<String, Object>();

		Map<Long, List<Device>> hierarchyDeviceCacheMap = new HashMap<Long, List<Device>>();

		result.put("dataset", inner);

		try {		

			List<String> commandList = ((List<String>) reqMap.get("dataset"));
			String[] commands = commandList.toArray(new String[commandList.size()]);		
			
			List<CompletableFuture<Void>> commandResults = new ArrayList<CompletableFuture<Void>>();			
			Map<Long, String> combinedConnectionCommand = new HashMap<Long,String>();

			String[] tempSplited;
			
			for (String command : commands) {
				
				tempSplited = command.split("/");
				
				if(tempSplited.length == 2 && command.contains("connect")) {
					long extractSeq = Long.parseLong(tempSplited[0]);					
					combinedConnectionCommand.put(extractSeq, combinedConnectionCommand.containsKey(extractSeq) ? "all" : tempSplited[1]);		
					
				}else if(command.contains("=")) {
					
					commandResults.add(CompletableFuture.runAsync(() -> {
						String[] splitedTemp;					
						
						if (command.contains("=")) {							
							
							splitedTemp = command.split("=");

							String[] innerArray = splitedTemp[0].split("/");
							String method = splitedTemp[1];

							long seq = Long.parseLong(innerArray[0]);
							int objectId = Integer.parseInt(innerArray[1]);
							int objectInstanceId = Integer.parseInt(innerArray[2]);
							int resourceId = Integer.parseInt(innerArray[3]);										
								

							List<Device> deviceList = null;
							
							try {
								deviceList = hierarchyDeviceCacheMap.containsKey(seq)
										? hierarchyDeviceCacheMap.get(seq)
										: (List<Device>)deviceService.findAllByDomain("domains", String.valueOf(seq), null, null).getData();
										
							} catch (Exception e1) {						
								e1.printStackTrace();
							}
									
							if(!hierarchyDeviceCacheMap.containsKey(seq)) {
								hierarchyDeviceCacheMap.put(seq, deviceList);
							}										
							
							if(deviceList.size() != 0) {
								Object commandResult = 0;								
								
								Session session = HibernateUtil.getSession();
								
								try {
									
									CriteriaBuilder builder = session.getCriteriaBuilder();
									CriteriaQuery<Object> query = builder.createQuery(Object.class);	
									Root<DataRecordCurrentNumber> root = query.from(DataRecordCurrentNumber.class);			
									
									List<Predicate> predicates = new ArrayList<Predicate>();							
									
									predicates.add(
											builder.in(root.get("endpoint")).value(deviceList.stream().map(dv -> dv.getId()).collect(Collectors.toList())));
									
									predicates.add(
											builder.equal(root.get("objectId"), objectId));
									
									predicates.add(
											builder.equal(root.get("objectInstanceId"), objectInstanceId));
									
									predicates.add(
											builder.equal(root.get("resourceId"), resourceId));
									

									switch (method.toLowerCase()) {
									case "sum":		
										query.select(builder.sum(root.get("value"))).where(predicates.toArray(new Predicate[]{}));
										break;
									case "avg":
										query.select(builder.avg(root.get("value"))).where(predicates.toArray(new Predicate[]{}));									
										break;
									default:
										
										predicates.add(
												builder.equal(root.get("value"), NumberUtils.isParsable(method) ? Double.parseDouble(method) : method));
										query.select(builder.count(root)).where(predicates.toArray(new Predicate[]{}));									
										break;														
									}
									
									Query<Object> q = session.createQuery(query);	
									
									commandResult = q.getSingleResult();								

									inner.put(command, commandResult);
									
								}finally {
									session.close();
								}		
								
							}			
						} 									
					}, commandExecutor));	
				}								
			}
			
			commandResults.add(CompletableFuture.runAsync(() -> {
				Map<String, Long> cResult =  deviceService.getCountByConnectionState(combinedConnectionCommand, null);
				
				cResult.forEach((key,value)->{
					inner.put(key, value);
				});				
																	
			}));
			
			CompletableFuture.allOf(commandResults.toArray(new CompletableFuture[commandResults.size()])).exceptionally((ex) -> {
					LOG.info("Summary error : {}",ex.getMessage());
					ex.printStackTrace();
					return null;
				}).join();

		} catch(NumberFormatException ne){
			throw new GwanakException(Status.BAD_REQUEST, ne.getMessage());
		}
		
		return result;
	}
}
