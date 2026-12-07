package org.eclipse.dex.server.demo.services;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.core.Response.Status;

import org.apache.commons.lang3.ArrayUtils;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.HierarchyGroup;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.IntegratedFile;
import org.eclipse.dex.server.demo.db.models.TemporaryFile;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.HierarchyItemRepository;
import org.eclipse.dex.server.demo.utils.FileUtil;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.demo.utils.HierarchyItemUtil;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HierarchyItemService {

	private static final Logger LOG = LoggerFactory.getLogger(HierarchyItemService.class);

	private static HierarchyItemRepository repository;

	private HierarchyItemUtil hItemUtil = new HierarchyItemUtil();

	TemporaryFileService temporaryFileService = new TemporaryFileService();
	HierarchyGroupService gService = new HierarchyGroupService();

	String tempDirectory = AppConfig.getProperties().getProperty("tempDirectory");
	String uploadDirectory = AppConfig.getProperties().getProperty("uploadDirectory");

	public HierarchyItemService() {
		repository = RepositoryInterceptor.generateRepository(HierarchyItemRepository.class);
	}

	public HierarchyItemService(HierarchyItemRepository repository) {
		this.repository = repository;
	}

	public static HierarchyItem findOneBySeq(Long seq) {
		return repository.findOneBySeq(seq, null);
	}

	public Long findDefault() {
		Long result = null;
		HierarchyItem defaultItem = repository.findOneByIdOfHierarchyGroupAndRootOrder("domains", 0l, null);

		if (defaultItem != null) {
			result = defaultItem.getSeq();
		}

		return result;
	}

	public Long findTypeDefault() {
		Long result = null;
		HierarchyItem defaultItem = repository.findOneByIdOfHierarchyGroupAndRootOrder("lwm2m-device-types", 0l, null);

		if (defaultItem != null) {
			result = defaultItem.getSeq();
		}

		return result;
	}

	public HierarchyItem findChildBySeq(String groupId, Long seq, LoginInfo loginInfo) throws GwanakException {

		Session session = HibernateUtil.getSession();
		HierarchyItem result = null;

		try {
			if (loginInfo != null && !loginInfo.isFreePassUser()) {

				HierarchyItem origin = repository.findOneBySeq(loginInfo.getUserDomainSeq(), session);

				if (origin == null) {
					throw new GwanakException(Status.NOT_FOUND, "Item not exist.");
				}

				List<Long> exists = repository.getAffectedSeqs(origin, session, session.getCriteriaBuilder());

//				if (!exists.contains(seq)) {
//					throw new GwanakException(Status.UNAUTHORIZED, "Inaccessible target.");
//				}
			}

			result = repository.findOneByIdOfHierarchyGroupAndSeq(groupId, seq, session, loginInfo);

		} finally {
			session.close();
		}

		return result;
	}

	public HierarchyItem findChildById(String groupId, String id) {
		return repository.findOneByIdOfHierarchyGroupAndId(groupId, id, null);
	}

	public Object findAllRootByHierarchyGroupId(String groupId, SearchParam searchParam, LoginInfo loginInfo) {
		Object rtnValue = null;

		if (loginInfo == null || loginInfo.isFreePassUser()) {
			rtnValue = repository.findAllByIdOfHierarchyGroupAndDepth(groupId, 0l, searchParam);
		} else {
			rtnValue = findChildBySeq(groupId, loginInfo.getUserDomainSeq(), loginInfo);
		}
		
		rtnValue = repository.findAllByIdOfHierarchyGroupAndDepth(groupId,  0l, searchParam);

		return rtnValue;
	}
	
	//스마트 시티용 조회 권한 제거
	public Object findAllRootByHierarchyGroupIdForSmartCity(String groupId, SearchParam searchParam, LoginInfo loginInfo) {
		Object rtnValue = null;
		
		rtnValue = repository.findAllByIdOfHierarchyGroupAndDepth(groupId,  0l, searchParam);

		return rtnValue;
	}

	public List<HierarchyItem> findAllContainsName(String groupId, String name, SearchParam searchParam) {
		ResultDataTable tmp = repository.findAllByIdOfHierarchyGroupAndNameLike(groupId, name, searchParam, null);
		return hItemUtil.createSearchResult((List<HierarchyItem>) tmp.getData());
	}

	public Object findOneWithItemBySeq(String groupId, Long seq, Class<?> type, LoginInfo loginInfo) {
		try {
			if(seq != null) {
				return repository.findOneWithItemBySeq(groupId, seq, type, loginInfo);
			} else {
				return repository.findAllWithItem(groupId, type, loginInfo);
			}
		} catch (Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}
	}

	public HierarchyItem insert(String groupId, HierarchyItem insertItem, Long targetSeq) {

		String position;
		Date now = new Date();
		HierarchyItem result, targetItem = null;

		Session session = HibernateUtil.getSession();
		session.beginTransaction();

		try {

			if (insertItem.getPosition() == null) {
				insertItem.setPosition("child");
			}

			position = insertItem.getPosition().toLowerCase();

			insertItem.setHierarchyGroup(HierarchyGroupService.findOneById(groupId));

			if (targetSeq != null) {

				targetItem = new HierarchyItem(targetSeq);
				targetItem.setHierarchyGroup(new HierarchyGroup(groupId));

				targetItem = repository.findOneBySeq(targetItem.getSeq(), session);

				if (!hItemUtil.checkValidTarget(targetItem)) {
					throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_IMPOSSIBLE);
				}

				if ("child".equals(insertItem.getPosition())) {
					insertItem.setParent(targetItem);
				} else {
					insertItem.setParent(targetItem.getParent());
				}
			}

			insertItem.setInserted(now);
			insertItem.setUpdated(now);

			List<HierarchyItem> updatableList = new ArrayList<>();

			long startOrder = repository.calculateStartOrder(position, targetItem,
					insertItem.getHierarchyGroup().getId(), session);

			if (targetItem != null) {

				hItemUtil.flatten(position, startOrder, insertItem, targetItem, updatableList);

				if (!"after".equals(position)) {
					startOrder--;
				}

				repository.alignAfterMove(position, 1, targetItem, startOrder,
						Arrays.asList(new HierarchyItem[] { insertItem }), session);
			} else {
				insertItem.setRootOrder(startOrder + 1);
				insertItem.setChildOrder(0l);
				insertItem.setDepth(0l);
			}

			if (!repository.checkValidName(insertItem, session)) {
				throw new GwanakException(Status.BAD_REQUEST,
						ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Name"));
			}

			result = repository.insert(insertItem, session);

			session.getTransaction().commit();

		} catch (GwanakException e) {
			session.getTransaction().rollback();
			throw e;
		} catch (Exception e) {
			session.getTransaction().rollback();
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		} finally {
			session.close();
		}

		return result;
	}

	public HierarchyItem insertRoot(String hierarchyGroupId, HierarchyItem insertItem) {
		insertItem.setDepth(0l);
		insertItem.setPosition("root");

		return insert(hierarchyGroupId, insertItem, null);
	}

	public List<HierarchyItem> moveItems(HierarchyItem hierarchyItem, Map<String, Object> param) {
		String position = (String) param.get("position");
		List<Long> moveTargets = ((List<Integer>) param.get("items")).stream().mapToLong(Integer::longValue).boxed()
				.collect(Collectors.toList());

		Long targetSeq = hierarchyItem.getSeq();

		///////////////////////////

		Session session = repository.getSessionFactory().openSession();
		session.beginTransaction();

		List<HierarchyItem> findResult, updatableList;

		SearchParam params = new SearchParam();
		Map<String, String> orders = new HashMap<>();

		HierarchyItem targetItem;

		orders.put("rootOrder", "asc");
		orders.put("childOrder", "asc");

		params.setSort(orders);

		List<Long> totalAffectedSeqs = new ArrayList<>();

		try {

			findResult = (List<HierarchyItem>) repository.findAllBySeqIn(moveTargets, params, session).getData();

			long startOrder = 0;

			position = position.toLowerCase();

			updatableList = new ArrayList<HierarchyItem>();

			if (targetSeq != null) {
				targetItem = repository.findOneBySeq(targetSeq, session);

				if (!hItemUtil.checkValidTarget(targetItem)) {
					throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_IMPOSSIBLE);
				}

				if (findResult.stream().filter(x -> findResult.get(0).getDepth() != x.getDepth())
						.toArray().length > 0) {
					throw new GwanakException(Status.BAD_REQUEST, "The depth of the items must all be the same.");
				}

				for (HierarchyItem it : findResult) {
					totalAffectedSeqs.addAll(repository.getAffectedSeqs(it, session, null));
				}

				if (totalAffectedSeqs.contains(targetSeq)) {
					throw new GwanakException(Status.BAD_REQUEST,
							"The target cannot be a moving item or a child of a moving item.");
				}

				startOrder = repository.calculateStartOrder(position, targetItem,
						targetItem.getHierarchyGroup().getId(), session);

				for (HierarchyItem item : findResult) {

					if (position.equals("child")) {
						item.setParent(new HierarchyItem(targetSeq));
					}

					hItemUtil.flatten(position, startOrder, item, targetItem, updatableList);

					if (!repository.checkValidName(item, session)) {
						throw new GwanakException(Status.BAD_REQUEST,
								ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Name"));
					}
				}

				repository.alignAfterMove(position, findResult.size(), targetItem, startOrder, updatableList, session);
			}

			for (HierarchyItem item : updatableList) {
				session.update(item);
			}

			session.getTransaction().commit();

		} catch (GwanakException e) {
			session.getTransaction().rollback();
			throw e;
		} catch (Exception e) {
			session.getTransaction().rollback();
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		} finally {
			session.close();
		}

		return updatableList;
	}

	public HierarchyItem update(String groupId, Long targetSeq, HierarchyItem updateItem) {

		HierarchyItem result, origin = null;

		Session session = HibernateUtil.getSession();
		session.beginTransaction();

		try {

			updateItem.setHierarchyGroup(new HierarchyGroup(groupId));
			updateItem.setSeq(targetSeq);

			if (updateItem.getDepth() != null && !gService.isAvailableDepth(updateItem.getHierarchyGroup().getId(),
					updateItem.getDepth(), session)) {
				throw new GwanakException(Status.BAD_REQUEST, "Max Depth Exceed.");
			}

			origin = repository.findOneByIdOfHierarchyGroupAndSeq(groupId, updateItem.getSeq(), session);

			if (origin == null) {
				throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
			}

			updateItem.setDepth(origin.getDepth());

			if (!repository.checkValidName(updateItem, session)) {
				throw new GwanakException(Status.BAD_REQUEST,
						ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Name"));
			}

			updateItem.setUpdated(new Date());

			MapStructMapper.INSTANCE.update(updateItem, origin);

			if (updateItem != null && updateItem.getTemporaryFileKeys() != null) {
				origin.setFiles(new HashSet<IntegratedFile>(
						temporaryFileService.getAllFilesFromKeys(origin.getSeq(), updateItem.getTemporaryFileKeys())));

				for (IntegratedFile t : origin.getFiles()) {
					FileUtil.fileCopy(Paths.get(tempDirectory, t.getFileDate() + "_" + t.getName()),
							t.getFileFullPath());
				}

				List<TemporaryFile> tfList = origin.getFiles().stream().map(x -> new TemporaryFile(x.getSetKey()))
						.collect(Collectors.toList());
				for (TemporaryFile tf : tfList) {
					session.delete(tf);
				}
			}

			result = repository.update(origin, session);
			session.getTransaction().commit();

		} catch (GwanakException e) {
			session.getTransaction().rollback();
			throw e;
		} catch (Exception e) {
			session.getTransaction().rollback();
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		} finally {
			session.close();
		}

		return result;
	}

	public void delete(HierarchyItem hierarchyItem) {

		List<Long> searchTarget;
		HierarchyItem defaultItem;

		Session session = HibernateUtil.getSession();
		session.beginTransaction();

		try {
			HierarchyItem delete = repository.findOneByIdOfHierarchyGroupAndSeq(
					hierarchyItem.getHierarchyGroup().getId(), hierarchyItem.getSeq(), session);
			if (delete == null) {
				throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
			}

			if (!hItemUtil.checkValidTarget(delete)) {
				throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_IMPOSSIBLE);
			}

			searchTarget = repository.getAffectedSeqs(delete, session, session.getCriteriaBuilder());

			Map<String, List> items = repository.getAffectedItems(searchTarget, session, session.getCriteriaBuilder());

			defaultItem = repository.findOneByIdOfHierarchyGroupAndName("domains", "Unallocated", session);

			for (User u : (List<User>) items.get("users")) {
				u.setDomain(defaultItem);
				session.update(u);
			}

			for (Device d : (List<Device>) items.get("devices")) {
				d.setDomain(defaultItem);
				session.update(d);
			}

			repository.delete(delete, session);
			session.getTransaction().commit();

		} catch (GwanakException e) {
			session.getTransaction().rollback();
			throw e;
		} catch (Exception e) {
			session.getTransaction().rollback();
			throw e;
		} finally {
			session.close();
		}
	}

	public boolean checkByIdAndName(HierarchyGroup hierarchyGroup, String name, HierarchyItem parentItem) {
		boolean result = false;

		HierarchyItem check = new HierarchyItem(hierarchyGroup, name);
		HierarchyItem parent = null;

		Session session = HibernateUtil.getSession();

		try {
			if (parentItem == null || parentItem.getSeq() == null) {
				check.setDepth(0l);
			} else {

				parent = repository.findOneByIdOfHierarchyGroupAndSeq(check.getHierarchyGroup().getId(),
						parentItem.getSeq(), session);

				if (parent == null) {
					throw new GwanakException(Status.NOT_FOUND,
							ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST.setArgs("Parent"));
				}

				check.setRootOrder(parent.getRootOrder());
				check.setDepth(parent.getDepth() + 1);
			}

			result = repository.checkValidName(check, session);

		} finally {
			session.close();
		}

		return result;
	}

	public boolean checkByGroupIdAndItemId(String groupId, String hierarchyItemId) {
		return repository.countByIdOfHierarchyGroupAndId(groupId, hierarchyItemId) != 0;
	}

	public List<Long> getAllSeqs(Long seq, Session session) {
		HierarchyItem find = repository.findOneBySeq(seq, session);
		if (find == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}

		return repository.getAffectedSeqs(find, session, null);
	}

	public List<Long> getAllSeqsById(String group, String id, Session session) {
		HierarchyItem find = repository.findOneByIdOfHierarchyGroupAndId(group, id, session);
		if (find == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}

		return repository.getAffectedSeqs(find, session, null);
	}

	public Long getExistCount(List<Long> targets) {
		return repository.countBySeqIn(targets);
	}

	public ResultDataTable findAllByIdOfHierarchyGroupAndDepthIn(String id, List<Long> depth, SearchParam searchParam) {
		// TODO Auto-generated method stub
		return repository.findAllByIdOfHierarchyGroupAndDepthIn(id, depth, searchParam);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		// TODO Auto-generated method stub
		return repository.findAll(searchParam);
	}
	
	// event 목록 조회용 (스마트시티)
	public Map<String, Object> findAllAddress(HttpServletRequest req, String id, SearchParam searchParam) {
		
		ResultDataTable result = null;

		Map<String, String> address;

		Map<Long, String> map = new LinkedHashMap<Long, String>();
		Map<String, Object> doubleMap = new LinkedHashMap<>();
		Map<String, Object> tempMap = new LinkedHashMap<>();
		
		Map<Long, String> downDir = new HashMap<Long, String>();

		List<Long> depth = Arrays.asList(ArrayUtils.toObject(new long[] { 0, 1, 2 }));

		result = findAllByIdOfHierarchyGroupAndDepthIn(id, depth, searchParam);

		List<HierarchyItem> hItem = (List<HierarchyItem>) result.data;

		if (nonNull(hItem)) {
			for (int i = 0; i < hItem.size(); i++) {
				if (nonNull(hItem.get(i).getAddress()))
					if (isNull(hItem.get(i).getParent())) {
						map.put(hItem.get(i).getSeq(), hItem.get(i).getAddress());
					}
			}
			
			String title = null;

			for (Long key : map.keySet()) {
				address = new LinkedHashMap<>();
				for (int i = 0; i < hItem.size(); i++) {
					if ((isNull(hItem.get(i).getParent()) ? null : hItem.get(i).getParent().getSeq()) == key) {
						title = map.get(key);
						if (nonNull(hItem.get(i).getId()) && hItem.get(i).getId().contains("DUC")) {
							downDir.put(hItem.get(i).getSeq(), hItem.get(i).getId());
						} else {
							address.put(hItem.get(i).getAddress(), hItem.get(i).getName());
						}
					}
				}
				if (!map.get(key).contains("DUC")) {					
					doubleMap.put(title, address);
				}
			}

			for (Long keyDir : downDir.keySet()) {
				address = new LinkedHashMap<>();
				for (int j = 0; j < hItem.size(); j++) {
					if ((isNull(hItem.get(j).getParent()) ? null : hItem.get(j).getParent().getSeq()) == keyDir) {
						title = downDir.get(keyDir);
						address.put(hItem.get(j).getAddress(), hItem.get(j).getName());
					}
				}
				tempMap.put(downDir.get(keyDir), address);
				doubleMap.put("DUC", tempMap);
			}
		}		
		
		return doubleMap;
		
	}

}
