package org.eclipse.dex.server.demo.services;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.transaction.Transactional;
import javax.ws.rs.core.Response.Status;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.db.models.UserLevel;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.UserLevelRepository;
import org.eclipse.dex.server.demo.repositories.UserPermissionRepository;
import org.eclipse.dex.server.demo.repositories.UserRepository;
import org.eclipse.dex.server.demo.utils.BCryptHelper;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.demo.utils.InMemoryUserDeviceMap;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserService {
	private static final Logger LOG = LoggerFactory.getLogger(UserService.class);

	private UserRepository repository;
	private UserPermissionRepository upRepository;
	private UserLevelRepository ulRepository;

	private HierarchyItemService hService = new HierarchyItemService();

	public BCryptHelper bCryptHelper = new BCryptHelper();

	private UserLevelService userLevelService = new UserLevelService();

	public UserService() {
		repository = RepositoryInterceptor.generateRepository(UserRepository.class);
		upRepository = RepositoryInterceptor.generateRepository(UserPermissionRepository.class);
		ulRepository = RepositoryInterceptor.generateRepository(UserLevelRepository.class);

	}

	public User findOneById(String id, LoginInfo loginInfo) {

		if (StringUtils.isBlank(id)) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		User find = repository.findOneById(id);

		if (find != null && loginInfo != null && find.getLevel() != null
				&& loginInfo.getUserLevelId() < find.getLevel().getId()) {
			throw new GwanakException(Status.FORBIDDEN, ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);
		}

		return find;
	}

	public User findOneBySeq(Long seq, Session session, LoginInfo loginInfo) {
		User find;

		if (seq == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		find = repository.findOneBySeq(seq, session);

		if (find != null && loginInfo != null && find.getLevel() != null
				&& loginInfo.getUserLevelId() < find.getLevel().getId()) {
			throw new GwanakException(Status.FORBIDDEN, ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);
		}

		return find;
	}

	public User findOneBySeq(Long seq, LoginInfo loginInfo) {
		User find;

		if (seq == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		find = repository.findOneBySeq(seq);

		if (find != null && loginInfo != null && find.getLevel() != null
				&& loginInfo.getUserLevelId() < find.getLevel().getId()) {
			throw new GwanakException(Status.FORBIDDEN, ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);
		}

		return find;
	}

	public ResultDataTable findAll(SearchParam searchParam, LoginInfo loginInfo) {
//		ResultDataTable temp = repository.findAll(searchParam, loginInfo, null);

//		List<User> userList = (List<User>) temp.getData();
//		List<UserDto> userDtoList = new ArrayList<User.UserDto>();
//		
//		for(int i = 0 ; i < userList.size(); i++) {
//			ModelMapper mapper = ModelMapperUtils.getModelMapper();
//
//			UserDto user = mapper.map(userList.get(i), UserDto.class);
//
//			user.setPermissions(userList.get(i).getPermissions());
//			userDtoList.add(user);
//		}

//		temp.setData(userDtoList);

		return repository.findAll(searchParam, loginInfo, null);
	}

	public User findOneByEmail(String email) {
		if (StringUtils.isBlank(email)) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		return repository.findOneByEmail(email);
	}

	public User findOneByIdAndEmail(String id, String email) {
		return repository.findOneByIdAndEmail(id, email);
	}

	public ResultDataTable findAllBySeqIn(List<Long> seqList) {
		return repository.findAllBySeqIn(seqList);
	}

	public ResultDataTable findAllByDomain(String groupId, String param, SearchParam searchParam, LoginInfo loginInfo) {
		List<Long> affectedSeqs;

		if (StringUtils.isNumeric(param)) {
			affectedSeqs = hService.getAllSeqs(Long.parseLong(param), null);
		} else {
			affectedSeqs = hService.getAllSeqsById(groupId, param, null);
		}

		return repository.findAllByIdOfHierarchyGroupOfDomainAndSeqOfDomainIn(groupId, affectedSeqs, searchParam,
				loginInfo);
	}

	public Long countById(String id) {
		return repository.countById(id);
	}

	public User insert(User insert, LoginInfo loginInfo) {

		if (insert == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		if (((insert.getName() == null || insert.getName().length() < 2)
				&& (insert.getName_en() == null || insert.getName_en().length() < 2))) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Name"));
		}

		if (insert.getPassword() == null || insert.getPassword().length() < 8) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_MISS_ATTR.setArgs("Password"));
		}

		if (insert.getPassword().length() < 8) {
			throw new GwanakException(Status.BAD_REQUEST,
					ApiErrorMessage.BAD_REQUEST_TARGET_INVALID_PARAMETER.setArgs("Password length"));
		}

//		insert.setLevel(userLevelService.findOneById(insert.getLevel().getId()));
		insert.setLevel(userLevelService.findOneBySeq(insert.getLevel().getSeq()));

		if (insert.getLevel() == null || insert.getLevel().getId() == null) {
			insert.setLevel(userLevelService.findOneById(1l));
		}

		// 로그인한 회원보다 등급이 높은 회원은 생성 할 수 없음
		if (loginInfo != null && loginInfo.getUserLevelId() < insert.getLevel().getId()) {
			throw new GwanakException(Status.FORBIDDEN, ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);
		}

		// 동일한 id 있는지 체크 후 있으면 등록 불가
		if (countById(insert.getId()) > 0) {
			throw new GwanakException(Status.BAD_REQUEST,
					ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Id"));
		}

		if (insert.getDomain() == null) {
			insert.setDomain(new HierarchyItem(hService.findDefault()));
		}

		bCryptHelper.SetUserPW(insert);

		User user = repository.insert(insert);

//		ModelMapper mapper = ModelMapperUtils.getModelMapper();
//		UserDto result = mapper.map(user, UserDto.class);
//		result.setPermissions(user.getPermissions());

		return user;
	}

	public ResultDataTable findAllByPermissions(String seq, SearchParam searchParam) {
//		List<User> userList = new ArrayList<>();
//		List<UserDto> userDtoList = new ArrayList<>();
		String id = upRepository.findOneBySeq(Long.parseLong(seq)).getId();
//		String[] columnSplit = id.trim().split("/");
//		ResultDataTable rdt = null;
//		if(columnSplit.length == 3) {
//			rdt = repository.findAllByPermissionLikeOrRightsOfLevelLike
//					(id,id,searchParam);
//		} else if(columnSplit.length == 2) {
//			rdt = repository.findAllByPermissionLikeOrPermissionLikeOrRightsOfLevelLikeOrRightsOfLevelLike
//					(columnSplit[0],columnSplit[1],columnSplit[0],columnSplit[1],searchParam);
//		} else {
//			rdt = repository.findAllByPermissionLikeOrPermissionLikeOrPermissionLikeOrRightsOfLevelLikeOrRightsOfLevelLikeOrRightsOfLevelLike
//					(columnSplit[0],columnSplit[1],columnSplit[2],columnSplit[0],columnSplit[1],columnSplit[2],searchParam);
//		}

//		userList = (List<User>) rdt.getData();
//		
//		for(int i = 0; i < userList.size(); i++) {
//			ModelMapper mapper = ModelMapperUtils.getModelMapper();
//			UserDto dto = mapper.map(userList.get(i), UserDto.class);
//			dto.setPermissions(userList.get(i).getPermissions());
//			userDtoList.add(dto);
//		}
//		
//		rdt.setData(userDtoList);

		return repository.findAllByPermissionLikeOrRightsOfLevelLike(id, id, searchParam);
	}

	@Transactional
	public User update(User update, LoginInfo loginInfo) {

		Session session = null;

		User origin = null, rtnUser = null;

		if (update == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		// 로그인한 회원보다 등급이 높은 회원은 생성 할 수 없음
		if (update.getLevel() != null) {
			Long levelId = ulRepository.findOneBySeq(update.getLevel().getSeq()).getId();
			if (loginInfo.getUserLevelId() < levelId) {
				throw new GwanakException(Status.FORBIDDEN, ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);
			}
		}

		try {
			session = HibernateUtil.getSession();
			session.beginTransaction();
			
			origin = findOneBySeq(update.getSeq(), session, loginInfo);

			// 동일한 id 있는지 체크 후 있으면 등록 불가
			if (!origin.getId().equals(update.getId()) && countById(update.getId()) > 0) {
				throw new GwanakException(Status.BAD_REQUEST,
						ApiErrorMessage.BAD_REQUEST_DUPLICATE_PARAMETER.setArgs("Id"));
			}

			if (loginInfo != null && !loginInfo.isFreePassUser()) {
				if (update.getId() != null && !update.getId().equals(origin.getId())) {
					throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);
				}
			}

			if (update.getPassword() != null && "".equals(update.getPassword())) {
				update.setPassword(null);
			}

			if (update.getDomain() != null) {
				if (update.getDomain().getSeq() != null
						&& (origin.getDomain().getSeq() != update.getDomain().getSeq())) {
					HierarchyItem hItem = hService.findOneBySeq(update.getDomain().getSeq());
					update.setDomain(hItem);
				}
			}

			if (update.getLevel() != null) {
				if (update.getLevel().getId() != null && (origin.getLevel().getId() != update.getLevel().getId())) {
					UserLevel level = userLevelService.findOneById(update.getLevel().getId());
					update.setLevel(level);
				}
			}

			update.setUpdated(new Date());
			
			MapStructMapper.INSTANCE.update(update, origin);
			
//			if(update.getPermissions() != null) {
//				origin.setPermissions(update.getPermissions());
//			}

			if (update.getPassword() != null) {
				origin.setPassword(update.getPassword());
				bCryptHelper.SetUserPW(origin);
			}

			rtnUser = repository.update(origin, session);

			session.getTransaction().commit();

		} catch (Exception e) {

			session.getTransaction().rollback();
			e.printStackTrace();

		} finally {
			session.close();
		}

		InMemoryUserDeviceMap.changeUserAreaAndRight(rtnUser);

//		ModelMapper mapper = ModelMapperUtils.getModelMapper();
//		UserDto result = mapper.map(rtnUser, UserDto.class);
//		result.setPermissions(rtnUser.getPermissions());

		return rtnUser;
	}

	public List<User> updateList(List<User> updateList, LoginInfo loginInfo) {

		List<User> beforeUpdate, exists;
		Map<Long, User> convertedMap = new HashMap<>();
		Date current = new Date();

		if (updateList == null || updateList.isEmpty()) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		exists = (List<User>) repository
				.findAllBySeqIn(updateList.stream().map(x -> x.getSeq()).collect(Collectors.toList()), loginInfo)
				.getData();

		if (exists == null || exists.isEmpty() || exists.size() != updateList.size()) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}

		beforeUpdate = new ArrayList<>();

		convertedMap = exists.stream().collect(Collectors.toMap(User::getSeq, x -> x));

		for (User p : updateList) {
			p.setUpdated(current);
			MapStructMapper.INSTANCE.update(p, convertedMap.get(p.getSeq()));
			beforeUpdate.add(convertedMap.get(p.getSeq()));
		}

		try {
			return repository.updateList(beforeUpdate);
		} catch (Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}
	}

	public void deleteUsers(List<Long> seqList, LoginInfo loginInfo) {

		List<User> fromDB = (List<User>) findAllBySeqIn(seqList).getData();

		if (seqList.size() != fromDB.size()) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}

		if (loginInfo != null) {
			List<Long> areaSeqList = hService.getAllSeqs(loginInfo.getUserDomainSeq(), null);

			for (User user : fromDB) {
				if (loginInfo != null && !loginInfo.isFreePassUser()) {
					if (!areaSeqList.contains(user.getDomain().getSeq())) {
						throw new GwanakException(Status.BAD_REQUEST,
								ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);
					}

					if (user.getLevel() != null && loginInfo.getUserLevelId() < user.getLevel().getId()) {
						throw new GwanakException(Status.BAD_REQUEST,
								ApiErrorMessage.BAD_REQUEST_AUTH_INSUFFICIENT_TARGET);
					}
				}
			}
		}

		repository.deleteBySeqIn(seqList);
	}

	public String getRamdomPassword(int len) {
		char[] charSet = new char[] { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F',
				'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z' };
		int idx = 0;

		StringBuffer sb = new StringBuffer();

		for (int i = 0; i < len; i++) {
			idx = (int) (charSet.length * Math.random());
			sb.append(charSet[idx]);
		}

		return sb.toString();
	}

}
