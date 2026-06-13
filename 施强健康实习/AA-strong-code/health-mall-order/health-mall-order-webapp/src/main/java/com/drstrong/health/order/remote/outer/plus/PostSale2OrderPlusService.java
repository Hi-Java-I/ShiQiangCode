package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.postsale.constants.PostsaleStatusEnum;
import com.drstrong.health.postsale.model.response.PostsaleDetailResponse;
import com.drstrong.health.postsale.model.result.ResultVO;
import com.drstrong.health.postsale.remote.api.Postsale2OrderRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

import static java.util.stream.Collectors.toMap;

@Service
@Slf4j
public class PostSale2OrderPlusService {
    /**
     * 未完成的售后单状态
     */
    private static final List<Integer> UNFINISHED_SALE_STATUS_LIST = Lists.newArrayList(PostsaleStatusEnum.NO_RECEIVED_NO_REFUND.getCode(), PostsaleStatusEnum.RECEIVED_NO_REFUND.getCode(), PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode());

    @Autowired
    private Postsale2OrderRemoteApi postsale2OrderRemoteApi;

    public List<PostsaleDetailResponse> getPostSaleOrderInfoByOrderSn(String orderSn) {
        try {
            ResultVO<List<PostsaleDetailResponse>> resultVO = postsale2OrderRemoteApi.getPostsaleDetailByOrderSn(orderSn);
            return resultVO.getData();
        } catch (Exception e) {
            log.error("远程调用出现异常", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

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

    /**
     * 校验订单是否存在未完成的售后单
     * <p>
     * 缺少未完成状态
     *
     * @author liuqiuyi
     * @date 2024/3/6 11:20
     */
    public Boolean checkOrderHasUnfinishedSale(String orderSn) {
        Map<String, Integer> allCountByOrderSnsMap = getAllCountByOrderSns(Lists.newArrayList(orderSn), UNFINISHED_SALE_STATUS_LIST);
        return MapUtils.isNotEmpty(allCountByOrderSnsMap);
    }

    /**
     * 获取退款信息,并转成 map
     *
     * @author liuqiuyi
     * @date 2022/8/18 09:30
     */
    public Map<String, PostsaleDetailResponse> getPostSaleDetailToMap(List<String> orderSnList) {
        List<PostsaleDetailResponse> allPostSaleDetailList = Lists.newArrayListWithCapacity(orderSnList.size());
        // 分批查询,每次查询 200 条
        List<List<String>> partitionList = Lists.partition(orderSnList, OrderConstant.TWO_HUNDRED);
        partitionList.forEach(list -> allPostSaleDetailList.addAll(getPostSaleDetailByOrderSnList(list)));
        return allPostSaleDetailList.stream().collect(toMap(PostsaleDetailResponse::getOrderSn, dto -> dto, (v1, v2) -> v1));
    }

    /**
     * 获取退款详情
     *
     * @author liuqiuyi
     * @date 2022/8/18 09:28
     */
    public List<PostsaleDetailResponse> getPostSaleDetailByOrderSnList(List<String> orderSnList) {
        if (CollectionUtils.isEmpty(orderSnList)) {
            return Lists.newArrayList();
        }
        try {
            ResultVO<List<PostsaleDetailResponse>> listResultVO = postsale2OrderRemoteApi.getPostsaleDetailByOrderSnList(orderSnList);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke postsale2OrderRemoteApi.getPostsaleDetailByOrderSnList() return error! result:{}", JSONUtil.toJsonStr(listResultVO));
            } else {
                return listResultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke postsale2OrderRemoteApi.getPostsaleDetailByOrderSnList() an exception occurred !!!", e);
        }
        return Lists.newArrayList();
    }

    /**
     * 根据订单号查询最新的售后信息
     *
     * @param orderSnList
     * @return
     */
    public List<PostsaleDetailResponse> getLastPostsaleDetailByOrderSnList(List<String> orderSnList) {
        if (CollectionUtils.isEmpty(orderSnList)) {
            return Lists.newArrayList();
        }
        try {
            ResultVO<List<PostsaleDetailResponse>> listResultVO = postsale2OrderRemoteApi.getLastPostsaleDetailByOrderSnList(orderSnList);
            if (Objects.isNull(listResultVO) || !listResultVO.isSuccess()) {
                log.error("invoke postsale2OrderRemoteApi.getLastPostsaleDetailByOrderSnList() return error! result:{}", JSONUtil.toJsonStr(listResultVO));
            } else {
                return listResultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke postsale2OrderRemoteApi.getLastPostsaleDetailByOrderSnList() an exception occurred !!!", e);
        }
        return Lists.newArrayList();
    }


}
