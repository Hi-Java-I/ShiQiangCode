package com.drstrong.health.im.feign.plus;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.recom.QueryEffectiveRecommendVO;
import com.drstrong.health.im.feign.RecommendFeignClient;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.bo.recommend.vo.MedicationRecomVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author liuqiuyi
 * @date 2025/8/21 14:54
 */
@Slf4j
@Component
public class RecommendFeignPlus {
    @Resource
    private RecommendFeignClient recommendFeignClient;

    public List<MedicationRecomVO> queryRecommendList(ListRecommendByParamDTO listRecommendByParamDTO) {
        return Optional.ofNullable(getListByPatientUserCenter(listRecommendByParamDTO)).map(PageVO::getResult)
                .orElse(Lists.newArrayList());
    }

    /**
     * 调用远程接口查询处方信息
     *
     * @author liuqiuyi
     * @date 2025/8/21 15:00
     */
    public PageVO<MedicationRecomVO> getListByPatientUserCenter(ListRecommendByParamDTO listRecommendByParamDTO) {
        log.info("调用recommend分页获取医患处方信息，参数为:{}", JSONUtil.toJsonStr(listRecommendByParamDTO));
        try {
            Result<PageVO<MedicationRecomVO>> pageVoResult = recommendFeignClient.getListByPatientUserCenter(listRecommendByParamDTO);
            if (Objects.isNull(pageVoResult) || !pageVoResult.isSuccess()) {
                log.error("调用recommend分页获取医患处方信息,接口返回异常，返回值为:{}", JSONUtil.toJsonStr(pageVoResult));
                return null;
            }
            return pageVoResult.getData();
        } catch (Exception e) {
            log.error("调用recommend分页获取医患处方信息", e);
            return null;
        }
    }

    /**
     * 查询处方基础信息
     *
     * @author liuqiuyi
     * @date 2025/8/22 10:31
     */
    public List<QueryEffectiveRecommendVO> queryRecommendByIds(ListRecommendByParamDTO listRecommendByParamDTO) {
        log.info("调用recommend获取医患处方信息，参数为:{}", JSONUtil.toJsonStr(listRecommendByParamDTO));
        try {
            Result<List<QueryEffectiveRecommendVO>> listResult = recommendFeignClient.queryRecommendByIds(listRecommendByParamDTO);
            if (Objects.isNull(listResult) || !listResult.isSuccess()) {
                log.error("调用recommend获取医患处方信息,接口返回异常，返回值为:{}", JSONUtil.toJsonStr(listResult));
                return Lists.newArrayList();
            }
            return listResult.getData();
        } catch (Exception e) {
            log.error("调用recommend获取医患处方信息", e);
            return Lists.newArrayList();
        }
    }
}
