package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.postsale.model.remote.order.PostsaleOrderInfoDTO;
import com.drstrong.health.postsale.model.request.DirectAddRequest;
import com.drstrong.health.postsale.model.request.InitiatePostsaleRequest;
import com.drstrong.health.postsale.model.result.BusinessException;
import com.drstrong.health.postsale.model.result.ResultVO;
import com.drstrong.health.postsale.remote.api.Postsale2OrderRemoteApi;
import com.drstrong.health.postsale.remote.api.PostsaleManageFacade;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName: PostsaleManagePlusService
 * @Author:fant
 * @Description: 售后管理远程接口二次封装
 * @Date:Create in 15:49 2022/1/5
 * @version: v1.0
 */
@Service
@Slf4j
public class PostSaleManagePlusService {

    @Resource
    private PostsaleManageFacade postsaleManageFacade;

    @Resource
    private Postsale2OrderRemoteApi postsale2OrderRemoteApi;

    /**
     * 系统自动发起售后
     * <p> 目前场景：支付回调时发现订单已经取消（订单超时自动取消了），需要自动生成售后单，售后单状态为 已收货待退款
     *
     *
     * @author liuqiuyi
     * @date 2024/4/16 10:52
     */
    public String systemInitiatePostSale(InitiatePostsaleRequest initiatePostsaleRequest) {
        log.info("invoke postsaleManageFacade.systemInitiatePostSale request:{}", JSONUtil.toJsonStr(initiatePostsaleRequest));
        try {
            ResultVO<String> resultVO = postsaleManageFacade.systemInitiatePostSale(initiatePostsaleRequest);
            if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
                log.error("invoke postsaleManageFacade.systemInitiatePostSale return null,result:{}", JSONUtil.toJsonStr(resultVO));
                return null;
            } else {
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("invoke postsaleManageFacade.systemInitiatePostSale error:", e);
            return null;
        }
    }

    /**
     * 取消订单
     */
    public ResultVO<String> directAdd(DirectAddRequest request){
        ResultVO<String> resultVO = null;
        log.info("invoke PostSaleManagePlusService.directAdd request:{}",request);
        try {
            resultVO = postsale2OrderRemoteApi.directAdd(request);
            Assert.isTrue(resultVO.isSuccess() && StringUtils.isNotBlank(resultVO.getData()), () -> new BusinessException("调取售后取消"));
        }catch (Exception e){
            log.error("invoke PostSaleManagePlusService.directAdd error:", e);
        }
        return resultVO;
    }


    public List<PostsaleOrderInfoDTO> getPostSaleOrderInfoByOrderSn(String orderSn){
        if (StringUtils.isBlank(orderSn)) {
            log.info("invoke PostSaleManagePlusService.getPostSaleOrderInfoByOrderSn param is empty orderSn:{}", orderSn);
            return Lists.newArrayList();
        }
        try {
            log.info("invoke StoreRemotePlusService.getStorePostageByIds param:{}", orderSn);
            ResultVO<List<PostsaleOrderInfoDTO>> postSaleOrderInfoListResult = postsaleManageFacade.getPostsaleOrderInfoByOrderSn(orderSn);
            log.info("invoke StoreRemotePlusService.getStorePostageByIds result:{}", JSON.toJSONString(postSaleOrderInfoListResult));
            if (null == postSaleOrderInfoListResult) {
                log.info("invoke StoreRemotePlusService.getStorePostageByIds return null,param:{}", orderSn);
                return Lists.newArrayList();
            }
            if (!Objects.equals(OrderConstant.SUCCEED, postSaleOrderInfoListResult.getCode())) {
                log.info("PostSaleManagePlusService.getPostSaleOrderInfoByOrderSn fail，orderSn:{},msg:{}", orderSn, postSaleOrderInfoListResult.getMsg());
                return Lists.newArrayList();
            }
            if(CollectionUtils.isEmpty(postSaleOrderInfoListResult.getData())){
                return Lists.newArrayList();
            }
            return postSaleOrderInfoListResult.getData();
        } catch (Exception e) {
            log.error("invoke PostSaleManagePlusService.getPostSaleOrderInfoByOrderSn an error occurred,param:{},{}", orderSn, e);
            throw e;
        }
    }
}
