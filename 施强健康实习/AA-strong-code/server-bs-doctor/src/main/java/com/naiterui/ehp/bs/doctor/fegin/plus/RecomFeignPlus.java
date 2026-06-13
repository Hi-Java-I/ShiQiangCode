package com.naiterui.ehp.bs.doctor.fegin.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.dto.prescription.DrPrescriptionRecommendListDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryHabitualMedicationReq;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionReq;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.ChineseCustomPrescriptionSubVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.HotRecomInfoVO;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.drstrong.health.common.vo.team.DoctorTeamRecommendResponse;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.utils.LogUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * @Author Zan
 * @Create 2024/11/1 14:06
 * @ClassName: RecomFeignPlus
 * @Description : Plus封装类
 */
@Slf4j
@Component
public class RecomFeignPlus {

    @Resource
    private RecomFeginClient recomFeginClient;


    /**
     * 查询skuCode和key关键字搜索出来的协定方信息
     *
     * @param skuCodeList
     * @param agencyId
     * @param keyStr
     * @return
     */
    public List<ProtocolPrescriptionVO> queryAgreementForHabitualMedication(Long ucUserId, List<String> skuCodeList, Integer agencyId, String keyStr) {
        if (CollectionUtil.isEmpty(skuCodeList)) {
            log.error("查询协定方List, skuCodeList参数为空，不处理");
            return Lists.newArrayList();
        }
        try {
            log.info("查询习惯用药下的协定方List，请求参数skuCodeList:{}, agencyId:{}, keyStr:{}", skuCodeList, agencyId, keyStr);
            // 组合传参
            QueryHabitualMedicationReq req = new QueryHabitualMedicationReq();
            req.setSkuCodeList(skuCodeList);
            req.setAgencyId(agencyId);
            req.setKeyStr(keyStr);
            req.setUcDoctorId(ucUserId);
            ResponseVO<ProtocolPrescriptionVO> resultVO = recomFeginClient.queryAgreementForHabitualMedication(req);
            if (Objects.nonNull(resultVO) && CollUtil.isNotEmpty(resultVO.getData())) {
                log.info("查询习惯用药下的协定方List，请求参数skuCodeList:{}, agencyId:{}, keyStr:{}, 返回结果:{}", skuCodeList, agencyId, keyStr, JsonUtils.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("查询习惯用药下的协定方List出现异常，请求参数skuCodeList:{}, agencyId:{}, keyStr:{}, 异常信息:{}", skuCodeList, agencyId, keyStr, e.getMessage());
            return Lists.newArrayList();
        }
        return Lists.newArrayList();
    }

    /**
     * 根据协定方编号判断协定方是否存在
     *
     * @param prescriptionSn
     * @return
     */
    public Boolean isExistBySn(String prescriptionSn) {
        if (StrUtil.isEmpty(prescriptionSn)) {
            log.error("根据协定方编号判断协定方是否存在, prescriptionSn参数为空，不处理");
            return false;
        }
        try {
            ResponseVO<Boolean> resultVO = recomFeginClient.isExistBySn(prescriptionSn);
            if (Objects.nonNull(resultVO) && Objects.equals(0, resultVO.getCode())) {
                log.info("根据协定方编号判断协定方是否存在，请求参数prescriptionSn:{}", prescriptionSn);
                return resultVO.getData().get(0);
            }
        } catch (Exception e) {
            log.error("根据协定方编号判断协定方是否存在，请求参数prescriptionSn:{}, 异常信息:{}", prescriptionSn, e.getMessage());
            return false;
        }
        return false;
    }

    /**
     * 诊断名称查询诊断id
     *
     * @param diagnosisName
     * @return
     */
    public Set<Long> selectIdByDiagnosisName(String diagnosisName){
        if (StrUtil.isEmpty(diagnosisName)) {
            log.error("诊断名为空");
            return Sets.newHashSet();
        }
        try {
            log.info("诊断名称查询诊断id，请求参数diagnosisName:{}",diagnosisName);
            ResponseVO<Set<Long>> resultVO = recomFeginClient.selectIdByDiagnosisName(diagnosisName);
            if (Objects.nonNull(resultVO) && CollUtil.isNotEmpty(resultVO.getData())) {
                log.info("诊断名称查询诊断id，请求参数diagnosisName:{}  返回结果:{}", diagnosisName, JsonUtils.toJSONString(resultVO.getData()));
                return resultVO.getData().get(0);
            }
        } catch (Exception e) {
            log.error("诊断名称查询诊断id出现异常，请求参数diagnosisName:{} 异常信息:", diagnosisName, e);
            return Sets.newHashSet();
        }
        return Sets.newHashSet();
    }

    public List<DiagnosisVO> selectDiagnosisVOList(String searchKey){
        if (StrUtil.isEmpty(searchKey)) {
            log.error("诊断/证型名为空");
            return Lists.newArrayList();
        }
        try {
            log.info("根据诊断/证型名称查询所有诊断/证型，请求参数searchKey:{}",searchKey);
            ResponseVO<DiagnosisVO> resultVO = recomFeginClient.selectDiagnosisVOList(searchKey);
            if (Objects.nonNull(resultVO) && CollUtil.isNotEmpty(resultVO.getData())) {
                log.info("诊断名称查询诊断id，请求参数searchKey:{}  返回结果:{}", searchKey, JsonUtils.toJSONString(resultVO.getData()));
                return resultVO.getData();
            }
        } catch (Exception e) {
            log.error("诊断名称查询诊断id出现异常，请求参数searchKey:{} 异常信息:", searchKey, e);
            return Lists.newArrayList();
        }
        return Lists.newArrayList();
    }


    /**
     * 查询协定方列表
     *
     * @param request
     * @return
     */
    public PageResult<QueryPagePrescriptionVO> aggPageQuery(QueryPrescriptionReq request){
        if (Objects.isNull(request)) {
            log.error("查询协定方列表, skuCodeList参数为空，不处理");
            return new PageResult<>();
        }
        try {
            log.info("查询协定方列表，请求参数request:{}",request);
            ResponseVO<PageResult<QueryPagePrescriptionVO>> pageResult = recomFeginClient.aggPageQuery(request);
            if (Objects.nonNull(pageResult) && CollUtil.isNotEmpty(pageResult.getData())) {
                log.info("查询协定方列表，请求参数request:{}, 返回结果:{}", request, JsonUtils.toJSONString(pageResult.getData()));
                return pageResult.getData().get(0);
            }
        } catch (Exception e) {
            log.error("查询协定方列表，请求参数request:{}, 异常信息:", request, e);
            return new PageResult<>();
        }
        return new PageResult<>();
    }

    /**
     * 查询协定方列表
     *
     * @param request
     * @return
     */
    public PageResult<QueryPagePrescriptionVO> simpleAggPageQuery(QueryPrescriptionReq request){
        if (Objects.isNull(request)) {
            log.error("simpleAggPageQuery查询协定方列表, 参数为空不查询");
            return new PageResult<>();
        }
        try {
            log.info("simpleAggPageQuery 查询协定方列表，请求参数request:{}",request);
            ResponseVO<PageResult<QueryPagePrescriptionVO>> pageResult = recomFeginClient.simpleAggPageQuery(request);
            if (Objects.nonNull(pageResult) && CollUtil.isNotEmpty(pageResult.getData())) {
                log.info("simpleAggPageQuery 查询协定方列表，请求参数request:{}, 返回结果:{}", request, JsonUtils.toJSONString(pageResult.getData()));
                return pageResult.getData().get(0);
            }
        } catch (Exception e) {
            log.error("查询协定方列表，请求参数request:{}, 异常信息:", request, e);
            return new PageResult<>();
        }
        return new PageResult<>();
    }

    /**
     * 医生端查询医生端我的推荐列表
     *
     * @param request
     * @return
     */
    public PageVO<DrPrescriptionRecommendVO> doctorPrescriptionRecomList(DrPrescriptionRecommendListDTO request) {
        if (Objects.isNull(request)) {
            log.error("医生端查询医生端我的推荐列表, request参数为空，不处理");
            return new PageVO<>();
        }
        try {
            log.info("医生端查询医生端我的推荐列表，请求参数request:{}", request);
            ResponseVO<PageVO<DrPrescriptionRecommendVO>> pageResult = recomFeginClient.doctorPrescriptionRecomList(request);
            if (Objects.nonNull(pageResult) && CollUtil.isNotEmpty(pageResult.getData())) {
                log.info("医生端查询医生端我的推荐列表，请求参数request:{}, 返回结果:{}", request, JsonUtils.toJSONString(pageResult.getData()));
                return pageResult.getData().get(0);
            }
        } catch (Exception e) {
            log.error("医生端查询医生端我的推荐列表，请求参数request:{}, 异常信息:", request, e);
            return new PageVO<>();
        }
        return new PageVO<>();
    }

    /**
     * 医生端查询医生端平台推荐列表
     *
     * @param request
     * @return
     */
    public PageVO<DrPrescriptionRecommendVO> doctorPrescriptionRecomListV2(DrPrescriptionRecommendListDTO request) {
        if (Objects.isNull(request)) {
            log.error("医生端查询医生端平台推荐列表, request参数为空，不处理");
            return new PageVO<>();
        }
        try {
            log.info("医生端查询医生端平台推荐列表，请求参数request:{}", request);
            ResponseVO<PageVO<DrPrescriptionRecommendVO>> pageResult = recomFeginClient.doctorPrescriptionRecomListV2(request);
            if (Objects.nonNull(pageResult) && CollUtil.isNotEmpty(pageResult.getData())) {
                LogUtil.logTrimmedResponse("医生端查询医生端平台推荐列表返回结果:", pageResult.getData(), 500);
                return pageResult.getData().get(0);
            }
        } catch (Exception e) {
            log.error("医生端查询医生端平台推荐列表，请求参数request:{}, 异常信息:", request, e);
            return new PageVO<>();
        }
        return new PageVO<>();
    }

    /**
     * 简略搜索推荐处方信息
     *
     * @param request
     * @return
     */
    public PageVO<DrPrescriptionRecommendVO> singlePrescriptionRecomList(DrPrescriptionRecommendListDTO request) {
        if (Objects.isNull(request)) {
            log.error("医生端查询医生端简略搜索推荐处方信息, request参数为空，不处理");
            return new PageVO<>();
        }
        try {
            log.info("医生端查询医生端简略搜索推荐处方信息，请求参数request:{}", request);
            ResponseVO<PageVO<DrPrescriptionRecommendVO>> pageResult = recomFeginClient.singlePrescriptionRecomList(request);
            if (Objects.nonNull(pageResult) && CollUtil.isNotEmpty(pageResult.getData())) {
                LogUtil.logTrimmedResponse("医生端查询医生端简略搜索推荐处方信息返回结果:", pageResult.getData(), 500);
                return pageResult.getData().get(0);
            }
        } catch (Exception e) {
            log.error("医生端查询医生端简略搜索推荐处方信息，请求参数request:{}, 异常信息:", request, e);
            return new PageVO<>();
        }
        return new PageVO<>();
    }


    /**
     * 获取常用中药处方
     *
     * @param queryVO
     * @return
     */
    public PageResult<ChineseCustomPrescriptionSubVO> chineseCustomPrescription(ChineseCustomPrescriptionQueryVO queryVO) {
        if (Objects.isNull(queryVO)) {
            log.error("获取常用中药处方, queryVO参数为空，不处理");
            return new PageResult<>();
        }
        try {
            log.info("获取常用中药处方，请求参数queryVO:{}", queryVO);
            ResponseVO<PageResult<ChineseCustomPrescriptionSubVO>> chineseCustomPrescription = recomFeginClient.chineseCustomPrescription(queryVO);
            PageResult<ChineseCustomPrescriptionSubVO> pageResult = Optional.ofNullable(chineseCustomPrescription)
                    .map(ResponseVO::getData)
                    .filter(data -> !data.isEmpty())
                    .map(data -> data.get(0)).orElse(new PageResult<>());
            log.info("获取常用中药处方，请求参数queryVO:{}, 返回结果:{}", queryVO, JsonUtils.toJSONString(chineseCustomPrescription));
            return pageResult;
        } catch (Exception e) {
            log.error("获取常用中药处方，请求参数queryVO:{}, 异常信息:", queryVO, e);
        }
        return new PageResult<>();
    }

    /**
     * 获取常用中药处方不分页
     *
     * @param queryVO
     * @return
     */
    public List<ChineseCustomPrescriptionSubVO> chineseCustomPrescriptionV2(ChineseCustomPrescriptionQueryVO queryVO) {
        if (Objects.isNull(queryVO)) {
            log.error("获取常用中药处方不分页, queryVO参数为空，不处理");
            return Lists.newArrayList();
        }
        try {
            log.info("获取常用中药处方不分页，请求参数queryVO:{}", queryVO);
            ResponseVO<ChineseCustomPrescriptionSubVO> chineseCustomPrescription = recomFeginClient.chineseCustomPrescriptionV2(queryVO);
            List<ChineseCustomPrescriptionSubVO> list = Optional.ofNullable(chineseCustomPrescription)
                    .map(ResponseVO::getData).orElse(Lists.newArrayList());
            log.info("获取常用中药处方不分页，请求参数queryVO:{}, 返回结果:{}", queryVO, JsonUtils.toJSONString(chineseCustomPrescription));
            return list;
        } catch (Exception e) {
            log.error("获取常用中药处方不分页，请求参数queryVO:{}, 异常信息:", queryVO, e);
        }
        return Lists.newArrayList();
    }

    /**
     * 获取常用西药处方
     *
     * @param queryVO
     * @return
     */
    public PageResult<HotRecomInfoVO> westernCustomPrescription(WesternCustomPrescriptionQueryVO queryVO) {
        if (Objects.isNull(queryVO)) {
            log.error("获取常用西药处方, queryVO参数为空，不处理");
            return new PageResult<>();
        }
        try {
            log.info("获取常用西药处方，请求参数queryVO:{}", queryVO);
            ResponseVO<PageResult<HotRecomInfoVO>> westernCustomPrescription = recomFeginClient.westernCustomPrescription(queryVO);
            PageResult<HotRecomInfoVO> pageResult = Optional.ofNullable(westernCustomPrescription)
                    .map(ResponseVO::getData)
                    .filter(date -> !date.isEmpty())
                    .map(data -> data.get(0)).orElse(new PageResult<>());
            log.info("获取常用西药处方，请求参数queryVO:{}, 返回结果:{}", queryVO, JsonUtils.toJSONString(pageResult));
            return pageResult;
        } catch (Exception e) {
            log.error("获取常用西药处方，请求参数queryVO:{}, 异常信息:", queryVO, e);
        }
        return new PageResult<>();
    }

    /**
     * 获取常用西药处方不分页
     *
     * @param queryVO
     * @return
     */
    public List<HotRecomInfoVO> westernCustomPrescriptionV2(WesternCustomPrescriptionQueryVO queryVO) {
        if (Objects.isNull(queryVO)) {
            log.error("获取常用西药处方不分页, queryVO参数为空，不处理");
            return Lists.newArrayList();
        }
        try {
            log.info("获取常用西药处方不分页，请求参数queryVO:{}", queryVO);
            ResponseVO<HotRecomInfoVO> westernCustomPrescription = recomFeginClient.westernCustomPrescriptionV2(queryVO);
            List<HotRecomInfoVO> list = Optional.ofNullable(westernCustomPrescription)
                    .map(ResponseVO::getData).orElse(Lists.newArrayList());
            log.info("获取常用西药处方不分页，请求参数queryVO:{}, 返回结果:{}", queryVO, JsonUtils.toJSONString(list));
            return list;
        } catch (Exception e) {
            log.error("获取常用西药处方不分页，请求参数queryVO:{}, 异常信息:", queryVO, e);
        }
        return Lists.newArrayList();
    }

    /**
     * 获取推荐方数据
     */
    public PageResult<PrescriptionRecommendedVO> searchCombinationPrescriptionPageByAirPharmacy(PrescriptionRecommendedReq req) {
        if (ObjectUtil.isNull(req)) {
            log.error("获取推荐方, req参数为空，不处理");
            return new PageResult<>();
        }
        try {
            log.info("获取推荐方，请求参数req:{}", req);
            ResponseVO<PageResult<PrescriptionRecommendedVO>> combinationPrescriptionPageByAirPharmacy = recomFeginClient.searchCombinationPrescriptionPageByAirPharmacy(req);
            return Optional.ofNullable(combinationPrescriptionPageByAirPharmacy)
                    .map(ResponseVO::getData)
                    .filter(date -> !date.isEmpty())
                    .map(data -> data.get(0)).orElse(new PageResult<>());
        } catch (Exception e) {
            log.error("获取推荐方，请求参数req:{}, 异常信息:", req, e);
        }
        return new PageResult<>();
    }

    /**
     * 治疗方案列表基本信息查询
     *
     * @param request
     * @return
     */
    public List<DoctorTeamRecommendResponse> parentPrescriptionRecomList(@RequestBody List<String> request) {
        if (CollectionUtil.isEmpty(request)) {
            log.error("治疗方案列表基本信息查询 parentPrescriptionRecomList, request参数为空，不处理");
            return Lists.newArrayList();
        }
        try {
            log.info("治疗方案列表基本信息查询 parentPrescriptionRecomList 请求参数request:{}", request);
            List<DoctorTeamRecommendResponse> result = recomFeginClient.parentPrescriptionRecomList(request);
            log.info("治疗方案列表基本信息查询 parentPrescriptionRecomList  request={}, 响应结果:{}", request, result);
            return result;
        } catch (Exception e) {
            log.error("治疗方案列表基本信息查询 请求参数request:{}, 异常信息:", request, e);
            return Lists.newArrayList();
        }
    }
}
