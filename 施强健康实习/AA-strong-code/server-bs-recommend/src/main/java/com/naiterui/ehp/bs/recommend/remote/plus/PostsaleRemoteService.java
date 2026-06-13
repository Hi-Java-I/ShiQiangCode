package com.naiterui.ehp.bs.recommend.remote.plus;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.postsale.constants.PostsaleStatusEnum;
import com.drstrong.health.postsale.model.result.ResultVO;
import com.drstrong.health.postsale.remote.api.Postsale2OrderRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * @author huangpeng
 * @description PostsaleRemoteService
 * @since 2024/7/22
 */
@Service
@Slf4j
public class PostsaleRemoteService {

    @Resource
    private Postsale2OrderRemoteApi postsale2OrderRemoteApi;

    public Map<String, Integer> getAllCountByOrderSns(Collection<String> var1, Collection<Integer> var2) {
        try {
            ResultVO<Map<String, Integer>> resultVO = postsale2OrderRemoteApi.getCountByOrderSns(var1, var2);
            Map<String, Integer> data = resultVO.getData();
            return null != data ? data : new HashMap<>();
        } catch (Exception e) {
            log.error("远程调用出现异常", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 判断订单是否存在未取消的售后单
     *
     * @param orderSn
     * @return
     */
    public Boolean checkOrderHasUnfinishedPostSale(String orderSn) {
        Map<String, Integer> allCountByOrderSnsMap = getAllCountByOrderSns(Lists.newArrayList(orderSn), Lists.newArrayList(PostsaleStatusEnum.NO_RECEIVED_NO_REFUND.getCode(),
                PostsaleStatusEnum.RECEIVED_NO_REFUND.getCode(),
                PostsaleStatusEnum.RECEIVED_REFUND.getCode(),
                PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode()));
        return MapUtils.isNotEmpty(allCountByOrderSnsMap);
    }
}
