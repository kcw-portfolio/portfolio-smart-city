package org.eclipse.dex.server.demo.interceptors;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.persistence.NoResultException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaDelete;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Join;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;
import javax.ws.rs.core.Response.Status;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.demo.enums.QueryType;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.HierarchyItemService;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.modeshape.common.text.Inflector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class QueryBase {

	private static final Logger LOG = LoggerFactory.getLogger(QueryBase.class);

	private HierarchyItemService hService = new HierarchyItemService();

	private static final String AND_DELIMITER = "And";

	private static final String OR_DELIMITER = "Or";

	private static final String IN_DELIMITER = "In";

	private static final String LIKE_DELIMITER = "Like";

	private static final String OF_DELIMITER = "Of";

	// isnotnull and not null
	private static final String IS_NOT_NULL_DELIMITER = "IsNotNull";

	private static final String IS_NULL_DELIMITER = "ISNull";
	// end

	private static final Inflector inflector = new Inflector();

	private QueryType queryType;

	private Class<?> targetEntityType;

	private boolean multipleResult;

	private boolean transactionQuery;

	private Session sharedSession;

	private Method sourceMethod;

	private Object[] sourceArguments;

	private Object methodOwnerInstance;

	private SearchParam searchParam;

	private SessionFactory sessionFactory;

	private ComparisionValueExtractionService extractService;

	private CustomWhereClause customWhereClause;

	private boolean needJoin;

	public QueryBase() {

	}

	public QueryBase(Method method, Object[] arguments, Object self, SessionFactory sessionFactory) {
		this(method, arguments, self);
		this.sessionFactory = sessionFactory;

		this.customWhereClause = method.getAnnotation(CustomWhereClause.class);
	}

	public QueryBase(Method method, Object[] arguments, Object self) {
		this.sourceMethod = method;
		this.sourceArguments = arguments;
		this.methodOwnerInstance = self;

		this.queryType = analysisQueryType(method.getName());
		this.targetEntityType = findRepositoryTargetEntity(self.getClass());
		this.transactionQuery = needTransaction(queryType);
		this.multipleResult = isMultipleResult(method);

		initArguments(arguments);
	}

	private void initArguments(Object[] arguments) {
		for (Object arg : arguments) {
			if (arg instanceof Session) {
				sharedSession = (Session) arg;
				break;
			} else if (arg instanceof ComparisionValueExtractionService) {
				extractService = (ComparisionValueExtractionService) arg;
			} else if (arg instanceof SearchParam) {
				searchParam = (SearchParam) arg;
			}
		}
	}

	public boolean executable() {
		return targetEntityType != null;
	}

	public Object executeQuery() throws Exception {

		Object returnValue = null;
		Object tempValue = null;
		String[] columns = null;
		String[] splitedMethodName = null;
		String findDelimiter = null;

		Session session = sharedSession == null ? sessionFactory.openSession() : sharedSession;
		boolean useSharedSession = sharedSession != null;

		if (!useSharedSession && transactionQuery) {
			session.beginTransaction();
		}

		try {
			CriteriaBuilder builder = session.getCriteriaBuilder();

			CriteriaQuery<?> query = builder.createQuery(targetEntityType);
			Root root = query.from(targetEntityType);

			CriteriaQuery<Long> countQuery = builder.createQuery(Long.class);
			Root<?> countRoot = countQuery.from(targetEntityType);

			processFetchAnnotation(root);

			splitedMethodName = sourceMethod.getName().split("By");

			if (splitedMethodName.length > 1) {
				findDelimiter = exportDelimiter(splitedMethodName[splitedMethodName.length - 1]);
				columns = exportColumnNames(splitedMethodName[splitedMethodName.length - 1], findDelimiter);
			}

			switch (queryType) {
			case READ:

				Query<?> q;
				query.select(root).where(generateWhereClause(builder, root, findDelimiter, columns));

				if (multipleResult) {
					ResultDataTable rd = new ResultDataTable();
					addOrderQuery(query, builder, root);

					q = session.createQuery(query);

					if (searchParam != null && searchParam.getPage() != null) {
						countQuery.select(builder.count(countRoot)).where(generateWhereClause(builder, countRoot, findDelimiter, columns));
						rd.setTotal(session.createQuery(countQuery).getSingleResult());

						int offset = (Integer.parseInt(searchParam.getPage()) - 1) * Integer.parseInt(searchParam.getLimit());

						q.setFirstResult(offset).setMaxResults(Integer.parseInt(searchParam.getLimit()));
					}

					rd.setData(q.getResultList());
					tempValue = rd;
				} else {
					q = session.createQuery(query);
					tempValue = q.getSingleResult();
				}

				break;
			case CREATE:
				session.save(sourceArguments[0]);
				tempValue = sourceArguments[0];
				break;
			case UPDATE:
				session.update(sourceArguments[0]);
				tempValue = sourceArguments[0];
				break;
			case DELETE:
				if (sourceArguments[0].getClass() == targetEntityType) {
					session.delete(sourceArguments[0]);
				} else {
					/*
					 * Delete 조건에 Join 된 다른 엔티티가 포함된 경우 Postgresql에서 잘못된 crossjoin 구문 생성 오류가 있음
					 * https://docs.jboss.org/hibernate/orm/5.2/userguide/html_single/
					 * Hibernate_User_Guide.html#batch-bulk-hql-update-delete Joins, either implicit
					 * or explicit, are prohibited in a bulk HQL query. You can use sub-queries in
					 * the WHERE clause, and the sub-queries themselves can contain joins.
					 * 
					 * https://stackoverflow.com/questions/22070249/how-to-delete-entities-from-a-
					 * joined-table-with-jpa-2-1-criteriadelete 참고
					 */

					/*
					 * CriteriaDelete 같은 Where 조건 포함 쿼리 실행시 Cascade가 적용되지 않아 외래키 참조 제약조건 등 에러가 발생함
					 * 하이버네이트는 내부적으로 cascade를 처리함
					 * 
					 * session.delete 처럼 하나씩 하거나 자식부터 지우고 삭제하는 처리가 필요함
					 */

					CriteriaDelete cq = builder.createCriteriaDelete(targetEntityType);
					Root deleteRoot = cq.from(targetEntityType);

					Subquery delteSubquery = null;
					Root deleteSubRoot = null;

					if (needJoin) {
						delteSubquery = cq.subquery(targetEntityType);
						deleteSubRoot = delteSubquery.from(targetEntityType);
						delteSubquery.select(deleteSubRoot).where(generateWhereClause(builder, deleteSubRoot, findDelimiter, columns));

						cq.where(deleteRoot.in(delteSubquery));
					} else {
						cq.where(generateWhereClause(builder, deleteRoot, findDelimiter, columns));
					}

					session.createQuery(cq).executeUpdate();
				}

				break;
			case SAVE_OR_UPDATE:
				session.saveOrUpdate(sourceArguments[0]);
				break;
			case MATCH:
				List<Predicate> orPredicates = new ArrayList<Predicate>();
				String[] searchValues = (String[]) sourceArguments[1];
				String column = (String) sourceArguments[0];

				List<Object> converted = paramsToColumnTypeValue(column, searchValues);

				for (Object parameter : converted) {
					orPredicates.add(builder.equal(parameter instanceof String ? builder.lower((Expression<String>) columnNameToRootPath(root, column)) : columnNameToRootPath(root, column), parameter));
				}

				if (!orPredicates.isEmpty()) {
					query.where(builder.or(orPredicates.toArray(new Predicate[] {})));
				}

				tempValue = session.createQuery(query).getResultList();
				break;
			case MAX:
				query.select(builder.max(root.get(generateMaxClause()))).where(generateWhereClause(builder, root, findDelimiter, columns));

				tempValue = session.createQuery(query).getSingleResult();
				break;
			case COUNT:
				countQuery.select(builder.count(countRoot)).where(generateWhereClause(builder, countRoot, findDelimiter, columns));

				tempValue = session.createQuery(countQuery).getSingleResult();

				break;
			default:
				LOG.info("Unknown query type.");
			}

			if (!useSharedSession && transactionQuery) {
				session.getTransaction().commit();
			}

			returnValue = tempValue;

		} catch (NoResultException ne) {
			LOG.debug("No result.");
		} catch (Exception e) {
			if (!useSharedSession && transactionQuery) {
				session.getTransaction().rollback();
			}
			throw e;
		} finally {
			if (!useSharedSession) {
				session.close();
			}
		}

		return returnValue;
	}

	private void processFetchAnnotation(Root<?> root) {

		CustomFetch fetch = sourceMethod.getAnnotation(CustomFetch.class);
		String joinType;

		if (fetch != null) {
			for (String column : fetch.value()) {
				if (column.contains(":")) {
					joinType = column.split(":")[1];
					column = column.split(":")[0];
					switch (joinType) {
					case "left-outer-join":
						root.fetch(column, javax.persistence.criteria.JoinType.LEFT);
						break;
					default:
						LOG.info("Unknown Join Type.");
					}
				} else {
					root.fetch(column);
				}
			}
		}
	}

	private QueryType analysisQueryType(String methodName) {

		QueryType result = null;

		if (methodName.startsWith("insert") || methodName.startsWith("create")) {
			result = QueryType.CREATE;
		} else if (methodName.startsWith("update")) {
			result = QueryType.UPDATE;
		} else if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
			result = QueryType.DELETE;
		} else if (methodName.contains("saveOrUpdate")) {
			result = QueryType.SAVE_OR_UPDATE;
		} else if (methodName.toLowerCase().contains("match")) {
			result = QueryType.MATCH;
		} else if (methodName.startsWith("getMax")) {
			result = QueryType.MAX;
		} else if (methodName.startsWith("count")) {
			result = QueryType.COUNT;
		} else {
			result = QueryType.READ;
		}

		return result;
	}

	private Class<?> findRepositoryTargetEntity(Class<?> instanceType) {

		Class<?>[] directInterfaces = instanceType.getInterfaces();

		Class<?> targetEntityType = null;

		FindTargetEntity: for (Class<?> direct : directInterfaces) {
			for (Type t : direct.getGenericInterfaces()) {
				if (t instanceof ParameterizedType && t.getTypeName().contains("DefaultQuery")) {
					targetEntityType = (Class<?>) ((ParameterizedType) t).getActualTypeArguments()[0];
					break FindTargetEntity;
				}
			}
		}
		return targetEntityType;
	}

	private boolean isMultipleResult(Method method) {
		return Collection.class.isAssignableFrom(method.getReturnType()) || ResultDataTable.class == method.getReturnType();
	}

	private boolean needTransaction(QueryType type) {
		return type != QueryType.READ && type != QueryType.MATCH && type != QueryType.MAX && type != QueryType.COUNT ? true : false;
	}

	private String generateMaxClause() {
		String methodName = sourceMethod.getName();

		Pattern pattern = Pattern.compile("getMax(.*?)By");
		Matcher matcher = pattern.matcher(methodName);

		String result = null;

		if (matcher.find()) {
			result = lowerCaseAtFirst(matcher.group(1));
		}

		return result;
	}

	private String exportDelimiter(String source) throws GwanakException {
		String delimiter = " ";

		if (source == null) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "Export delimiter failed.");
		}

		if (source.contains(AND_DELIMITER)) {
			delimiter = AND_DELIMITER;
		} else if (source.contains(OR_DELIMITER)) {
			delimiter = OR_DELIMITER;
		}

		return delimiter;
	}

	private String[] exportColumnNames(String source, String delimiter) throws GwanakException {

		String existDelimiter = null;

		String[] columnNames, tmpVar;
		String[] convertedColumNames = null;

		if (source == null) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "Export column name failed.");
		}

		columnNames = source.split(delimiter);

		for (int outerIdx = 0; outerIdx < columnNames.length; outerIdx++) {
			existDelimiter = null;

			if (columnNames[outerIdx].endsWith(IN_DELIMITER)) {
				columnNames[outerIdx] = columnNames[outerIdx].substring(0, columnNames[outerIdx].length() - IN_DELIMITER.length());
				existDelimiter = IN_DELIMITER;
			} else if (columnNames[outerIdx].endsWith(LIKE_DELIMITER)) {
				columnNames[outerIdx] = columnNames[outerIdx].substring(0, columnNames[outerIdx].length() - LIKE_DELIMITER.length());
				existDelimiter = LIKE_DELIMITER;
			}
			// null & not null
			else if (columnNames[outerIdx].endsWith(IS_NOT_NULL_DELIMITER)) {
				columnNames[outerIdx] = columnNames[outerIdx].substring(0, columnNames[outerIdx].length() - IS_NOT_NULL_DELIMITER.length());
				existDelimiter = IS_NOT_NULL_DELIMITER;
			} else if (columnNames[outerIdx].endsWith(IS_NULL_DELIMITER)) {
				columnNames[outerIdx] = columnNames[outerIdx].substring(0, columnNames[outerIdx].length() - IS_NULL_DELIMITER.length());
				existDelimiter = IS_NULL_DELIMITER;
			}

			tmpVar = columnNames[outerIdx].split(OF_DELIMITER);

			if (tmpVar.length > 1) {
				needJoin = true;
			}

			convertedColumNames = new String[tmpVar.length];

			for (int i = tmpVar.length; i > 0; i--) {
				convertedColumNames[tmpVar.length - i] = lowerCaseAtFirst(tmpVar[i - 1]);
			}

			columnNames[outerIdx] = String.join(".", convertedColumNames);

			if (existDelimiter != null) {
				columnNames[outerIdx] += ":" + existDelimiter;
			}
		}

		return columnNames;
	}

	private void addCondition(String delimiter, String[] columns, CriteriaBuilder builder, Root<?> root, List<Predicate> whereClause, Object[] arguments) {

		String operator;
		int operatorIdx;

		Path path;

		for (int i = 0; i < columns.length; i++) {

			operatorIdx = columns[i].indexOf(":");
			operator = operatorIdx != -1 ? columns[i].substring(operatorIdx + 1) : "";

			path = columnNameToRootPath(root, operatorIdx == -1 ? columns[i] : columns[i].substring(0, operatorIdx));

			switch (operator) {
			case IN_DELIMITER:
				whereClause.add(builder.in(path).value(arguments[i]));
				break;
			case LIKE_DELIMITER:
				whereClause.add(builder.like(builder.lower(path), "%" + ((String) arguments[i]).toLowerCase() + "%"));
				break;

			// isnull and isnotnull
			case IS_NULL_DELIMITER:
				whereClause.add(builder.isNull(path));
				break;
			case IS_NOT_NULL_DELIMITER:
				whereClause.add(builder.isNotNull(path));
				break;
			default:
				whereClause.add(builder.equal(path, arguments[i]));
				break;
			}
		}

		if (customWhereClause != null && extractService != null) {
			path = columnNameToRootPath(root, customWhereClause.src());

			switch (customWhereClause.compareType().toLowerCase()) {
			case "le":
				whereClause.add(builder.le(path, extractService.extractByName(customWhereClause.target())));
				break;
			default:
				LOG.info("CompareType not found.");
			}
		}

		//		tempClause = builder.equal(root.get(WordUtils.uncapitalize(splitedName[1])), sourceArguments[0]);
	}

	private Predicate[] generateWhereClause(CriteriaBuilder builder, Root<?> root, String delimiter, String[] columns) {

		List<Predicate> whereClause = new ArrayList<Predicate>();

		Predicate[] result = whereClause.toArray(new Predicate[] {});

		Predicate tempClause = null;

		if (columns != null) {
			addCondition(delimiter, columns, builder, root, whereClause, sourceArguments);

			if (AND_DELIMITER.equals(delimiter)) {
				tempClause = builder.and(whereClause.toArray(new Predicate[] {}));
			} else if (OR_DELIMITER.equals(delimiter)) {
				tempClause = builder.or(whereClause.toArray(new Predicate[] {}));
			} else {
				tempClause = whereClause.get(0);
			}
		}

		if (multipleResult) {
			List<Predicate> orPredicates = new ArrayList<Predicate>();
			List<Predicate> andPredicates = new ArrayList<Predicate>();

			if (searchParam != null && searchParam.getTarget() != null && searchParam.getKeyword() != null) {
				String target;
				String keyword;
				String[] conditions;

				for (int i = 0; i < searchParam.getTarget().length; i++) {
					target = searchParam.getTarget()[i];
					keyword = searchParam.getKeyword().length > i ? searchParam.getKeyword()[i] : searchParam.getKeyword()[i - 1];

					if (target.trim().contains("^")) {
						if (!target.trim().contains(".")) {
							target = target.substring(1).trim();
							orPredicates.add(builder.like(builder.lower(root.get(target).as(String.class)), "%" + keyword.toLowerCase() + "%"));
						} else {
							target = target.substring(1).trim();
							orPredicates.add(builder.like(builder.lower(columnNameToJoinPath(root, target).as(String.class)), "%" + keyword.toLowerCase() + "%"));
						}
					} else {
						if (!target.trim().contains(".")) {
							andPredicates.add(builder.like(builder.lower(root.get(target.trim()).as(String.class)), "%" + keyword.toLowerCase() + "%"));
						} else {
							andPredicates.add(builder.like(builder.lower(columnNameToJoinPath(root, target.trim()).as(String.class)), "%" + keyword.toLowerCase() + "%"));
						}
					}
				}
			}

			if (searchParam != null && searchParam.getFlatted() != null) {
				List<Long> affectedSeqs;
				String[] list = searchParam.getRawFlatted().split(";");
				String[] temp = new String[2];
				for (int j = 0; j < list.length; j++) {
					temp = list[j].split(":");
					String param = temp[1];
					String groupId = temp[0];
					String column = getFieldNameFromGroupId(groupId);

					if (StringUtils.isNumeric(param)) {
						affectedSeqs = hService.getAllSeqs(Long.parseLong(param), null);
					} else {
						affectedSeqs = hService.getAllSeqsById(groupId, param, null);
					}
					switch (column) {
					case "department":
						andPredicates.add(builder.equal(builder.lower(root.get("hierarchyGroup").get("id").as(String.class)), "domains"));
						andPredicates.add(builder.in(root.get("seq")).value(affectedSeqs));
						break;
					case "type":
						andPredicates.add(builder.equal(builder.lower(root.get("type").get("hierarchyGroup").get("id").as(String.class)), groupId.trim()));
						andPredicates.add(builder.in(root.get("type").get("seq")).value(affectedSeqs));
						break;
					default:
						andPredicates.add(builder.equal(builder.lower(root.get("domain").get("hierarchyGroup").get("id").as(String.class)), groupId.trim()));
						andPredicates.add(builder.in(root.get("domain").get("seq")).value(affectedSeqs));
						break;
					}
				}
			}

			// distance
			//			if (searchParam != null && searchParam.getPosition() != null && searchParam.getRadius() != null) {
			//				String[] position = searchParam.getPosition().split(",");
			//				Double[] position2 = new Double[2];
			//				position2[0] = Double.parseDouble(position[0]);
			//				position2[1] = Double.parseDouble(position[1]);
			//
			//				Long radius = Long.parseLong(searchParam.getRadius());
			//
			//				Expression<Double> function1 = builder.function("ll_to_earth", Double.class, root.get("latitude"), root.get("longitude"));
			//				Expression<Double> function2 = builder.function("ll_to_earth", Double.class, builder.literal(position2[0]), builder.literal(position2[1]));
			//				Expression<Double> function3 = builder.function("earth_distance", Double.class, function1, function2);
			//
			//				andPredicates.add(builder.le(function3, builder.literal(radius)));
			//
			//			}

			//mysql distance
			if (searchParam != null && searchParam.getPosition() != null && searchParam.getRadius() != null) {
				String[] position = searchParam.getPosition().split(",");
				Double[] position2 = new Double[2];
				position2[0] = Double.parseDouble(position[0]);
				position2[1] = Double.parseDouble(position[1]);

				Long radius = Long.parseLong(searchParam.getRadius());

				Expression<Double> function1 = builder.function("point", Double.class, root.get("longitude"), root.get("latitude"));
				Expression<Double> function2 = builder.function("point", Double.class, builder.literal(position2[1]), builder.literal(position2[0]));
				Expression<Double> function3 = builder.function("st_distance_sphere", Double.class, function1, function2);

				andPredicates.add(builder.le(function3, builder.literal(radius)));

			}

			if (searchParam != null) {
				if (orPredicates.size() != 0) {
					tempClause = tempClause != null ? builder.or(tempClause, builder.or(orPredicates.toArray((new Predicate[] {})))) : builder.or(orPredicates.toArray((new Predicate[] {})));
				}
				if (andPredicates.size() != 0) {
					tempClause = tempClause != null ? builder.and(tempClause, builder.and(andPredicates.toArray((new Predicate[] {})))) : builder.and(andPredicates.toArray((new Predicate[] {})));
				}
			}
		}

		if (tempClause != null) {
			result = new Predicate[] { tempClause };
		}

		return result;
	}

	private String getFieldNameFromGroupId(String hierarchyGroupId) {
		String[] splitedHierarchyGroupId = hierarchyGroupId != null ? hierarchyGroupId.split("-") : new String[] { "domains" };
		int lastIndex = splitedHierarchyGroupId.length - 1;
		return splitedHierarchyGroupId[lastIndex].substring(0, splitedHierarchyGroupId[lastIndex].length());

	}

	private void addOrderQuery(CriteriaQuery<?> query, CriteriaBuilder builder, Root<?> root) throws GwanakException {

		List<Order> orderList = new ArrayList<Order>();

		if (searchParam != null && searchParam.getSort() != null) {
			for (Map.Entry<String, String> es : searchParam.getSort().entrySet()) {
				if (es.getValue().equals("asc")) {
					orderList.add(builder.asc(columnNameToRootPath(root, es.getKey())));
				} else if (es.getValue().equals("desc")) {
					orderList.add(builder.desc(columnNameToRootPath(root, es.getKey())));
				} else {
					throw new GwanakException(Status.BAD_REQUEST, "Invalid sort parameter.");
				}
			}
		}

		if (orderList.isEmpty()) {

			Field defaultOrderField = null;
			String defaultOrderStr = null;
			String[] defaultOrders = new String[] {};

			try {
				defaultOrderField = targetEntityType.getField("DEFAULT_ORDER_STRING");
				defaultOrderStr = (String) defaultOrderField.get(null);
				defaultOrders = defaultOrderStr.split(",");
			} catch (Exception e) {
				LOG.debug("Default order not exist : {}", e.getMessage());
			}

			LOG.debug("defaultOrder : " + defaultOrderStr);

			String[] orderArr;
			String[] keyArray;
			Path<?> path;

			for (String order : defaultOrders) {

				orderArr = order.trim().split(":");

				keyArray = orderArr[0].trim().split("\\.");

				path = root.get(keyArray[0]);

				if (keyArray.length > 1) {
					for (int i = 1; i < keyArray.length; i++) {
						path = path.get(keyArray[i]);
					}
				}

				if (orderArr.length == 2) {
					switch (orderArr[1].toLowerCase()) {
					case "desc":
						orderList.add(builder.desc(path));
						break;
					case "asc":
						orderList.add(builder.asc(path));
						break;
					default:
						throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "Invalid order type.");
					}
				} else if (orderArr.length == 1) {
					orderList.add(builder.asc(path));
				} else {
					throw new GwanakException(Status.BAD_REQUEST, "Invalid order.");
				}
			}
		}

		if (orderList.size() != 0) {
			query.orderBy(orderList);
		}
	}

	private String lowerCaseAtFirst(String str) {
		return str.substring(0, 1).toLowerCase() + str.substring(1);
	}

	private Path<?> columnNameToRootPath(Root<?> root, String nestedColumnName) {

		final String nestedDelimiter = "\\.";

		String[] splitedColumn = nestedColumnName.split(nestedDelimiter);

		Path<?> path;

		path = root.get(lowerCaseAtFirst(splitedColumn[0]));

		for (int i = 1; i < splitedColumn.length; i++) {
			path = path.get(lowerCaseAtFirst(splitedColumn[i]));
		}
		return path;
	}

	/*
	 * Fetch vs Join?
	 */
	private Path<?> columnNameToJoinPath(Root<?> root, String nestedColumnName) {
		final String nestedDelimiter = "\\.";

		String[] splitedColumn = nestedColumnName.split(nestedDelimiter);

		Path<?> path;

		path = root.join(lowerCaseAtFirst(splitedColumn[0]));

		for (int i = 1; i < splitedColumn.length; i++) {
			if (i == splitedColumn.length - 1) {
				path = path.get(lowerCaseAtFirst(splitedColumn[i]));
			} else {
				path = ((Join) path).join(lowerCaseAtFirst(splitedColumn[i]));
			}
		}

		return path;
	}

	private List<Object> paramsToColumnTypeValue(String column, String[] parameters) throws NoSuchFieldException, SecurityException {

		//		Class<T> genericType = (Class<T>)
		//				   ((ParameterizedType)getClass().getGenericSuperclass())
		//				      .getActualTypeArguments()[0];

		List<Object> result = new ArrayList<>();

		Field tmpField = null;

		String[] splitedColumn = column.split("\\.");

		for (String s : splitedColumn) {
			if (tmpField == null) {
				tmpField = targetEntityType.getDeclaredField(s);
			} else {
				tmpField = tmpField.getType().getDeclaredField(s);
			}
			tmpField.setAccessible(true);
		}

		column = inflector.singularize(splitedColumn[splitedColumn.length - 1]);

		Class<?> fieldType = tmpField.getType();

		for (String p : parameters) {
			if (fieldType == boolean.class || fieldType == Boolean.class) {
				result.add(Boolean.parseBoolean(p));
			} else if (fieldType == int.class || fieldType == Integer.class) {
				result.add(Integer.parseInt(p));
			} else if (fieldType == long.class || fieldType == Long.class) {
				result.add(Long.parseLong(p));
			} else if (fieldType == float.class || fieldType == Float.class) {
				result.add(Float.parseFloat(p));
			} else if (fieldType == double.class || fieldType == Double.class) {
				result.add(Double.parseDouble(p));
			} else if (fieldType == byte.class || fieldType == Byte.class) {
				result.add(Byte.parseByte(p));
			} else if (fieldType == short.class || fieldType == Short.class) {
				result.add(Short.parseShort(p));
			} else {
				result.add(p.toLowerCase());
			}
		}

		return result;
	}

}
