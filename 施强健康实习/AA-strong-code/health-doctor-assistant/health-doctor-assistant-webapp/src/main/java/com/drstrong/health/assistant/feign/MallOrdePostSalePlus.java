package com.drstrong.health.assistant.feign;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.postsale.model.request.PostSaleQueryRequest;
import com.drstrong.health.postsale.model.response.PostSaleOrderDetailVO;
import com.drstrong.health.postsale.model.result.ResultVO;
import com.drstrong.health.postsale.remote.api.Postsale2OrderRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


@Service
@Slf4j
public class MallOrdePostSalePlus {

	@Resource
	Postsale2OrderRemoteApi postsale2OrderRemoteApi;

	/**
	 * 根据处方编号批量获取订单售后信息
	 * @param recommSnList
	 * @return
	 */
	public List<PostSaleOrderDetailVO> queryOrderPostSaleByRecommSn(List<String> recommSnList) {
		PostSaleQueryRequest postSaleQueryRequest = new PostSaleQueryRequest();
		postSaleQueryRequest.setBusinessSn(recommSnList);
		log.info("invoke postsale2OrderRemoteApi.queryOrderPostSaleByRecommSn() param;{}", JSON.toJSONString(recommSnList));
		try {
			ResultVO<List<PostSaleOrderDetailVO>> listResultVO = postsale2OrderRemoteApi.queryOrderPostSaleByRecommSn(postSaleQueryRequest);
			log.info("invoke postsale2OrderRemoteApi.queryOrderPostSaleByRecommSn() result;{}", JSON.toJSONString(listResultVO));
			if (listResultVO != null && listResultVO.isSuccess()) {
				return listResultVO.getData();
			}
		} catch (Exception e) {
			log.error("invoke postsale2OrderRemoteApi.queryOrderPostSaleByRecommSn() an error occurred!", e);
			throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
		}
		return new ArrayList<>();
	}


}
