package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.order.feign.ICmsFeignClient;
import com.drstrong.health.order.model.old.UserVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * cms 远程调用封装
 *
 * @author liuqiuyi
 * @date 2022/10/12 15:44
 */
@Slf4j
@Service
public class CmsRemotePlusService {
	@Resource
	private ICmsFeignClient cmsFeignClient;

	/**
	 * 根据 cms 用户 id 获取用户信息
	 *
	 * @author liuqiuyi
	 * @date 2022/10/12 15:49
	 */
	public UserVO getCmsUserById(Long userId) {
		List<UserVO> userVOList = getCmsUserByIds(Lists.newArrayList(userId));
		return CollectionUtils.isEmpty(userVOList) ? null : userVOList.get(0);
	}

	public List<UserVO> getCmsUserByIds(List<Long> userIds) {
		if (CollectionUtils.isEmpty(userIds)) {
			return Lists.newArrayList();
		}
		try {
			log.info("invoke cmsFeignClient.userList() param:{}", JSONUtil.toJsonStr(userIds));
			List<UserVO> userVOS = cmsFeignClient.userList(userIds);
			if (CollectionUtils.isEmpty(userVOS)) {
				log.error("invoke cmsFeignClient.userList() return is null!!!");
				return Lists.newArrayList();
			}
			return userVOS;
		} catch (Exception e) {
			log.error("invoke cmsFeignClient.userList() an exception occurred !!!", e);
			return Lists.newArrayList();
		}
	}
}
