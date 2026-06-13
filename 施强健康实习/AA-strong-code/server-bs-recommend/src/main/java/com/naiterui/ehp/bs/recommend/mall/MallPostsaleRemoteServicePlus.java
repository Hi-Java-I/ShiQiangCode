package com.naiterui.ehp.bs.recommend.mall;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.postsale.model.remote.order.PostsaleOrderInfoDTO;
import com.drstrong.health.postsale.model.response.PostsaleDetailResponse;
import com.drstrong.health.postsale.model.result.ResultVO;
import com.drstrong.health.postsale.remote.api.Postsale2AdAssistantRemoteApi;
import com.drstrong.health.postsale.remote.api.PostsaleManageFacade;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * 售后的远程接口封装
 *
 * @author liuqiuyi
 * @date 2022/09/02 16:33
 */
@Slf4j
@Service
public class MallPostsaleRemoteServicePlus {
	@Resource
	Postsale2AdAssistantRemoteApi postsale2AdAssistantRemoteApi;

	@Resource
	PostsaleManageFacade postsaleManageFacade;

	/**
	 * 根据订单 sn 查询售后信息
	 *
	 * @author liuqiuyi
	 * @date 2022/8/23 16:37
	 */
	public List<PostsaleOrderInfoDTO> getPostsaleOrderInfoByOrderSnList(Set<String> orderSnList) {
		if (CollectionUtils.isEmpty(orderSnList)) {
			return Lists.newArrayList();
		}
		log.info("invoke postsale2AdAssistantRemoteApi.getPostsaleOrderInfoByOrderSnList() param:{}", JSONUtil.toJsonStr(orderSnList));
		try {
			ResultVO<List<PostsaleOrderInfoDTO>> listResultVO = postsale2AdAssistantRemoteApi.getPostsaleOrderInfoByOrderSnList(orderSnList);
			if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
				log.error("invoke postsale2AdAssistantRemoteApi.getPostsaleOrderInfoByOrderSnList() result is error!,result:{}", JSONUtil.toJsonStr(listResultVO));
			} else {
				return listResultVO.getData();
			}
		} catch (Exception e) {
			log.error("invoke postsale2AdAssistantRemoteApi.getPostsaleOrderInfoByOrderSnList() an error occurred!!", e);
		}
		return Lists.newArrayList();
	}

	/**
	 * 获取售后单详情
	 *
	 * @author liuqiuyi
	 * @date 2022/9/2 14:53
	 */
	public PostsaleDetailResponse getDetailByPostsaleSn(String postsaleSn) {
		if (StringUtils.isBlank(postsaleSn)) {
			return null;
		}
		log.info("invoke postsaleManageFacade.getDetail() param:{}", postsaleSn);
		try {
			ResultVO<PostsaleDetailResponse> detailResponseResultVO = postsaleManageFacade.getDetail(postsaleSn);
			if (Objects.isNull(detailResponseResultVO) || !detailResponseResultVO.isSuccess()) {
				log.error("invoke postsaleManageFacade.getDetail() result is error!,result:{}", JSONUtil.toJsonStr(detailResponseResultVO));
			} else {
				return detailResponseResultVO.getData();
			}
		} catch (Exception e) {
			log.error("invoke postsaleManageFacade.getDetail() an error occurred!!", e);
		}
		return null;
	}
}
