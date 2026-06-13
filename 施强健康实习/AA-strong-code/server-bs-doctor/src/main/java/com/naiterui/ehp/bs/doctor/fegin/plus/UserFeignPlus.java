package com.naiterui.ehp.bs.doctor.fegin.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.cure.HospitalBranchInfoDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.HospitalClinicScheduleRequest;
import com.drstrong.health.common.response.cure.CureConsultResponse;
import com.drstrong.health.common.response.cure.HospitalBranchInfoResponse;
import com.drstrong.health.common.response.cure.HospitalClinicScheduleResponse;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.user.api.ScaleCenterFacade;
import com.drstrong.health.user.dto.request.scale.ScaleCenterBaseParam;
import com.drstrong.health.user.dto.request.scale.ScaleCenterResultPageRequest;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.vo.scale.ScaleCenterResultVO;
import com.drstrong.health.user.vo.scale.ScaleCenterSendRecordVO;
import com.drstrong.health.user.vo.scale.ScaleCenterSendVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.doctor.fegin.CureFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.IUserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * health-user 服务
 * @author wuheng
 */
@Slf4j
@Component
public class UserFeignPlus {

    @Resource
    private IUserFeignClient userFeignClient;

    @Resource
    private ScaleCenterFacade scaleCenterFacade;

    /**
     * 根据id查询活动量表推送记录
     * @param id
     * @return
     */
    public ActivityRecordResponse getCureConsultByIds(Long id) {
        try {
            Result<ActivityRecordResponse> result = userFeignClient.getRecordById(id);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
            log.warn("UserFeignPlus.getCureConsultByIds, id={}, result：{}", id, JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("CureFeignPlus.getCureConsultByIds", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public List<ScaleSimpleVO> searchScaleCenterBySearchKey(Integer roleId, String searchKey) {
        try {
            log.info("根据关键字搜索量表中心（按照主题、名称、首字母、全拼），searchKey={}", searchKey);
            if (StrUtil.isEmpty(searchKey)) {
                return Lists.newArrayList();
            }
            Result<List<ScaleSimpleVO>> result = scaleCenterFacade.searchScaleCenterBySearchKey(roleId, searchKey);
            if (ObjectUtil.isNull(result) || CollectionUtil.isEmpty(result.getData()) || !result.isSuccess()) {
                log.warn("根据关键字搜索量表中心（按照主题、名称、首字母、全拼）失败, searchKey={}", searchKey);
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据关键字搜索量表中心（按照主题、名称、首字母、全拼）报错, searchKey={}, error:", searchKey, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<ScaleSimpleVO> searchScaleCenterByDepartmentId(Long departmentId) {
        try {
            log.info("根据科室ID搜索关联量表数据，departmentId={}", departmentId);
            if (ObjectUtil.isNull(departmentId)) {
                return Lists.newArrayList();
            }
            Result<List<ScaleSimpleVO>> result = scaleCenterFacade.searchScaleCenterByDepartmentId(departmentId);
            if (ObjectUtil.isNull(result) || CollectionUtil.isEmpty(result.getData()) || !result.isSuccess()) {
                log.warn("根据科室ID搜索关联量表数据失败, departmentId={}", departmentId);
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据科室ID搜索关联量表数据报错, departmentId={}, error:", departmentId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Map<Long, List<Long>> queryDepartmentIdByScaleCenterIds(List<Long> scaleCenterIdList) {
        try {
            log.info("根据量表中心ID查询所属科室，scaleCenterIdList={}", scaleCenterIdList);
            if (CollectionUtil.isEmpty(scaleCenterIdList)) {
                return Maps.newHashMap();
            }
            Result<Map<Long, List<Long>>> result = scaleCenterFacade.queryDepartmentIdByScaleCenterIds(scaleCenterIdList);
            if (ObjectUtil.isNull(result) || CollectionUtil.isEmpty(result.getData()) || !result.isSuccess()) {
                log.warn("根据量表中心ID查询所属科室失败, scaleCenterIdList={}", scaleCenterIdList);
                return Maps.newHashMap();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据量表中心ID查询所属科室报错, scaleCenterIdList={}, error:", scaleCenterIdList, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<ScaleSimpleVO> queryScaleSimpleListByIds(List<Long> scaleCenterIdList) {
        try {
            log.info("根据量表中心ID查询量表记录，scaleCenterIdList={}", scaleCenterIdList);
            if (CollectionUtil.isEmpty(scaleCenterIdList)) {
                return Lists.newArrayList();
            }
            Result<List<ScaleSimpleVO>> result = scaleCenterFacade.queryScaleSimpleListByIds(scaleCenterIdList);
            if (ObjectUtil.isNull(result) || CollectionUtil.isEmpty(result.getData()) || !result.isSuccess()) {
                log.warn("根据量表中心ID查询量表记录失败, scaleCenterIdList={}", scaleCenterIdList);
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据量表中心ID查询量表记录报错, scaleCenterIdList={}, error:", scaleCenterIdList, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<ScaleSimpleVO> queryScaleCenterSendListByUserTypeAndUcUserId(Integer appType, Long ucUserId) {
        try {
            log.info("根据发送人类型和用户中心ID查询发送记录列表，appType:{}, ucUserId:{}", appType, ucUserId);
            if (ObjectUtil.isNull(ucUserId)) {
                return Lists.newArrayList();
            }
            Result<List<ScaleSimpleVO>> result = scaleCenterFacade.queryScaleCenterSendListByUserTypeAndUcUserId(appType, ucUserId);
            if (ObjectUtil.isNull(result) || CollectionUtil.isEmpty(result.getData()) || !result.isSuccess()) {
                log.warn("根据发送人类型和用户中心ID查询发送记录列表失败, appType:{}, ucUserId:{}", appType, ucUserId);
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据发送人类型和用户中心ID查询发送记录列表报错, appType:{}, ucUserId:{}, error:", appType, ucUserId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ScaleSimpleVO queryScaleSimpleByScaleTypeAndScaleId(Integer scaleType, Long scaleId) {
        try {
            log.info("根据量表类型和量表ID查询量表记录，scaleType:{}, scaleId:{}", scaleType, scaleId);
            if (ObjectUtil.isNull(scaleType) || ObjectUtil.isNull(scaleId)) {
                return null;
            }
            Result<ScaleSimpleVO> result = scaleCenterFacade.queryScaleSimpleByScaleTypeAndScaleId(scaleType, scaleId);
            if (ObjectUtil.isNull(result) || ObjectUtil.isNull(result.getData()) || !result.isSuccess()) {
                log.warn("根据量表类型和量表ID查询量表记录失败, scaleType:{}, scaleId:{}", scaleType, scaleId);
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据量表类型和量表ID查询量表记录报错, scaleType:{}, scaleId:{}, error:", scaleType, scaleId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<ScaleCenterSendVO> queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(ScaleCenterBaseParam scaleCenterBaseParam) {
        try {
            log.info("根据医患关系、量表中心ID查询最近一次的量表发送记录，scaleCenterBaseParam:{}", JSONObject.toJSONString(scaleCenterBaseParam));
            if (ObjectUtil.isNull(scaleCenterBaseParam)) {
                return Lists.newArrayList();
            }
            Result<List<ScaleCenterSendVO>> result = scaleCenterFacade.queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(scaleCenterBaseParam);
            if (ObjectUtil.isNull(result) || ObjectUtil.isNull(result.getData()) || !result.isSuccess()) {
                log.warn("根据医患关系、量表中心ID查询最近一次的量表发送记录失败, scaleCenterBaseParam:{}", JSONObject.toJSONString(scaleCenterBaseParam));
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据医患关系、量表中心ID查询最近一次的量表发送记录报错, scaleCenterBaseParam:{}, error:", JSONObject.toJSONString(scaleCenterBaseParam), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ScaleCenterSendRecordVO pushScaleCenter(ScaleCenterSendVO scaleCenterSendVO) {
        try {
            log.info("推送量表中心量表，scaleCenterSendVO:{}", JSONObject.toJSONString(scaleCenterSendVO));
            if (ObjectUtil.isNull(scaleCenterSendVO)) {
                return null;
            }
            Result<ScaleCenterSendRecordVO> result = scaleCenterFacade.pushScaleCenter(scaleCenterSendVO);
            if (ObjectUtil.isNull(result) || ObjectUtil.isNull(result.getData()) || !result.isSuccess()) {
                log.warn("推送量表中心量表失败, scaleCenterSendVO:{}", JSONObject.toJSONString(scaleCenterSendVO));
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("推送量表中心量表报错, scaleCenterSendVO:{}, error:", JSONObject.toJSONString(scaleCenterSendVO), e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ScaleCenterSendRecordVO queryScaleCenterSendById(Long scaleCenterSendId) {
        try {
            log.info("根据ID查询量表中心关联发送记录，scaleCenterSendId:{}", scaleCenterSendId);
            if (ObjectUtil.isNull(scaleCenterSendId)) {
                return null;
            }
            Result<ScaleCenterSendRecordVO> result = scaleCenterFacade.queryScaleCenterSendById(scaleCenterSendId);
            if (ObjectUtil.isNull(result) || ObjectUtil.isNull(result.getData()) || !result.isSuccess()) {
                log.warn("根据ID查询量表中心关联发送记录失败, scaleCenterSendId:{}", scaleCenterSendId);
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据ID查询量表中心关联发送记录报错, scaleCenterSendId:{}, error:", scaleCenterSendId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<ScaleSimpleVO> queryScaleCenterByScaleTypeAndScaleIdList(ScaleCenterBaseParam scaleCenterBaseParam) {
        try {
            log.info("根据量表模板ID和对应的量表类型查询对应的量表信息，scaleCenterBaseParam:{}", JSONObject.toJSONString(scaleCenterBaseParam));
            if (ObjectUtil.isNull(scaleCenterBaseParam)) {
                return Lists.newArrayList();
            }
            Result<List<ScaleSimpleVO>> result = scaleCenterFacade.queryScaleCenterByScaleTypeAndScaleIdList(scaleCenterBaseParam);
            if (ObjectUtil.isNull(result) || ObjectUtil.isNull(result.getData()) || !result.isSuccess()) {
                log.warn("根据量表模板ID和对应的量表类型查询对应的量表信息失败, scaleCenterBaseParam:{}", scaleCenterBaseParam);
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据量表模板ID和对应的量表类型查询对应的量表信息报错, scaleCenterBaseParam:{}, error:", scaleCenterBaseParam, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PageResult<ScaleCenterResultVO> queryScaleCenterResultPageByUcPatientIdAndUcDoctorId(ScaleCenterResultPageRequest request) {
        try {
            log.info("根据医患关系查找填写记录，scaleCenterResultPageRequest:{}", JSONObject.toJSONString(request));
            if (ObjectUtil.isNull(request)) {
                return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
            }
            Result<PageResult<ScaleCenterResultVO>> result = scaleCenterFacade.queryScaleCenterResultPageByUcPatientIdAndUcDoctorId(request);
            if (ObjectUtil.isNull(result) || ObjectUtil.isNull(result.getData()) || !result.isSuccess()) {
                log.warn("根据医患关系查找填写记录失败, scaleCenterResultPageRequest:{}", request);
                return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
            }
            return result.getData();
        } catch (Exception e) {
            log.error("根据医患关系查找填写记录报错, scaleCenterResultPageRequest:{}, error:", request, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
