package com.naiterui.ehp.bs.cms.modules.recommend.feign.pro;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryRecommendPrescriptionSortReq;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IRecomFeignClient;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class IRecommendFeignClientPro {

    @Resource
    private IRecomFeignClient recomFeignClient;

    public Integer getRecommendedPrescriptionSort(QueryRecommendPrescriptionSortReq queryRecommendPrescriptionSortReq) {
        log.info("invoke IRecommendFeignClientPro.getRecommendedPrescriptionSort queryRecommendPrescriptionSortReq:{}", JSON.toJSONString(queryRecommendPrescriptionSortReq));
        try {
            Result<Integer> result = recomFeignClient.getRecommendedPrescriptionSort(queryRecommendPrescriptionSortReq);
            if (Objects.isNull(result)) {
                return 0;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("invoke IRecommendFeignClientPro.queryRecommendPrescriptionSortReq() error!", e);
            return 0;
        }
    }

    public boolean updatePrescriptionBusinessRelationsByBusinessCode(List<PrescriptionBusinessRelationRequest> relationRequests) {
        log.info("调用 remoteApi.updateByBusinessCode() 参数:{}", JSON.toJSONString(relationRequests));
        try {
            recomFeignClient.updateByBusinessCode(relationRequests);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("调用 remoteApi.updateByBusinessCode() 发生错误!", e);
            throw new RuntimeException("updateByBusinessCode 失败");
        }
    }

    public boolean deleteByBusinessCode(String businessCode){
        log.info("调用 remoteApi.deleteByBusinessCode() 参数:{}", JSON.toJSONString(businessCode));
        try {
            recomFeignClient.deleteByBusinessCode(businessCode);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("调用 remoteApi.deleteByBusinessCode() 发生错误!", e);
            throw new RuntimeException("deleteByBusinessCode 失败");
        }
    }

    public List<PrescriptionBusinessRelationResponse> selectPrescriptionBusinessRelation(PrescriptionBusinessRelationRequest relationRequest) {
        log.info("调用 remoteApi.selectByPrescriptionBusinessRelationRequest() 参数:{}", JSON.toJSONString(relationRequest));
        try {
            return recomFeignClient.selectByPrescriptionBusinessRelationRequest(relationRequest);
        } catch (Exception e) {
            log.error("调用 remoteApi.selectByPrescriptionBusinessRelationRequest() 发生错误!", e);
            return Lists.newArrayList();
        }
    }

    public Map<Long, PrescriptionSimpleInstanceBO> getByInstantIds(List<Long> instanceIdList) {
        if (CollUtil.isEmpty(instanceIdList)) {
            return Maps.newHashMap();
        }

        try {
            Result<Map<Long, PrescriptionSimpleInstanceBO>> result = recomFeignClient.getByInstantIds(instanceIdList);
            if (null != result && result.isSuccess()) {
                log.info("调用查询推荐简易处方信息成功， param:{}, result:{}", instanceIdList, result);
                return result.getData();
            } else {
                log.error("调用查询推荐简易处方信息失败， param:{}, result:{}", instanceIdList, result);
                return Maps.newHashMap();
            }
        } catch (Exception e) {
            log.error("查询推荐简易信息失败,请求的参数为:{}", JSONUtil.toJsonStr(instanceIdList), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PageResult<Diagnosis> searchDiagnosis(String keyword, Integer chineseMedicine, Integer pageNo, Integer pageSize) {
        try {
            Result<PageResult<Diagnosis>> result = recomFeignClient.searchDiagnosis(keyword, chineseMedicine, pageNo, pageSize);
            if (null != result && result.isSuccess()) {
                log.info("调用处方服务查询诊断信息成功， keyword:{}, chineseMedicine:{}, result:{}", keyword, chineseMedicine, result);
                return result.getData();
            } else {
                log.error("调用处方服务查询诊断信息失败， keyword:{}, chineseMedicine:{}, result:{}", keyword, chineseMedicine, result);
                return new PageResult<>();
            }
        } catch (Exception e) {
            log.error("调用处方服务查询诊断信息失败,请求的参数为:{}", keyword, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
