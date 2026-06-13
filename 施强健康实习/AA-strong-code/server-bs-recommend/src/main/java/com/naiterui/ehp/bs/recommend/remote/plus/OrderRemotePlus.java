package com.naiterui.ehp.bs.recommend.remote.plus;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.vo.OrderPrescriptionInstanceVO;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
public class OrderRemotePlus {

    @Resource
    private OrderRemoteApi orderRemoteApi;

    public List<OmsOrderSkuIncentivePolicyDO> listPolicyByInstanceSns(Set<String> request) {
        log.info("invoke OrderRemotePlus listPolicyByInstanceSns param:{}", request);
        try {
            Result<List<OmsOrderSkuIncentivePolicyDO>> result = orderRemoteApi.listPolicyByInstanceSns(request);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("invoke OrderRemotePlus listPolicyByInstanceSns result is error!, result:{}", JSON.toJSONString(result));
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("invoke OrderRemotePlus listPolicyByInstanceSns an error occurred!", e);
            return Lists.newArrayList();
        }
    }


    public List<OrderPrescriptionInstanceVO> listOrderPrescriptionByInstanceSns(List<String> instanceSns){
        log.info("listOrderPrescriptionByInstanceSns instanceSns:{}", instanceSns);
        try {
            Result<List<OrderPrescriptionInstanceVO>> result = orderRemoteApi.listOrderPrescriptionByInstanceSns(instanceSns);
            log.info("listOrderPrescriptionByInstanceSns 返参：{}", JSON.toJSONString(result));
            return Optional.ofNullable(result).map(Result::getData).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("invoke OrderRemotePlus listOrderPrescriptionByInstanceSns an error occurred!", e);
            return Lists.newArrayList();
        }
    }
}
