package com.drstrong.health.user.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.UcUserSourceFacade;
import com.drstrong.health.user.cache.UcUserSourceCacheManager;
import com.drstrong.health.user.domain.source.UcUserSourceInfo;
import com.drstrong.health.user.dto.UcBindDoctorInfoDTO;
import com.drstrong.health.user.dto.UcUserLocationDTO;
import com.drstrong.health.user.dto.UcUserSourceInfoDTO;
import com.drstrong.health.user.dto.request.UcScanAccompanyRequest;
import com.drstrong.health.user.dto.request.UserSearchPageRequest;
import com.drstrong.health.user.dto.request.UserSearchRequest;
import com.drstrong.health.user.dto.request.UserSourceRequest;
import com.drstrong.health.user.dto.response.UcScanRecordResponse;
import com.drstrong.health.user.entity.PatientPersonalDoctor;
import com.drstrong.health.user.entity.UcScanRecordEntity;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.handler.CommonBdAccompanyDealHandler;
import com.drstrong.health.user.remote.PatientRemotePlus;
import com.drstrong.health.user.service.doctor.IPatientPersonalDoctorService;
import com.drstrong.health.user.service.ucenter.IUcScanRecordService;
import com.drstrong.health.user.service.ucenter.IUcUserSourceService;
import com.drstrong.health.user.vo.ABCVO;
import com.drstrong.health.user.vo.UcUserSourceVO;
import com.drstrong.health.user.vo.UserScanResponse;
import com.drstrong.health.user.vo.doctor.BindPatientInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.sql.Struct;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户来源
 */
@Slf4j
@RestController
@RequestMapping("/user/source")
public class UcUserSourceController implements UcUserSourceFacade {
    @Resource
    private IUcUserSourceService ucUserSourceService;

    @Resource
    private UcUserSourceCacheManager cacheManager;

    @Resource
    private IPatientPersonalDoctorService patientPersonalDoctorService;

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private PatientRemotePlus patientRemotePlus;

    @Resource
    IUcScanRecordService ucScanRecordService;

    @Resource
    private CommonBdAccompanyDealHandler commonBdAccompanyDealHandler;

    private static final List<Integer> SOURCE_LIST = Arrays.asList(UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue(),
            UcUserSourceEnum.WECHAT_BD_PAYMENT_DOCTOR_CODE.getValue(),
            UcUserSourceEnum.BD_PAYMENT_LINK.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_DETAIL_CODE.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_LINK.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE.getValue()
    );


    @Override
    public Result<Void> recordSourceInfo(UcUserSourceInfoDTO userSourceInfo) {
        log.info("记录用户来源信息ucUserSourceInfo:{}", userSourceInfo);
        UcUserSourceInfo ucUserSourceInfo = BeanUtil.toBean(userSourceInfo, UcUserSourceInfo.class);
        ucUserSourceInfo.setInviterId(Optional.ofNullable(userSourceInfo.getInviterId()).orElse(userSourceInfo.getDoctorId()));
        ucUserSourceInfo.setInviteeUnionId(userSourceInfo.getUnionId());
        ucUserSourceInfo.setInviteeAccountType(AccountTypeEnum.PATIENT.getValue());
        ucUserSourceInfo.setInviterAccountType(Optional.ofNullable(userSourceInfo.getInviterAccountType()).orElse(AccountTypeEnum.DOCTOR.getValue()));
        ucUserSourceInfo.setUcDoctorId(userSourceInfo.getDoctorId());
        ucUserSourceInfo.setUnBound(Optional.ofNullable(userSourceInfo.getUnBound()).orElse(false));
        if (Objects.nonNull(ucUserSourceInfo.getInviterId()) && StrUtil.isEmpty(ucUserSourceInfo.getRemarks())){
            ucUserSourceInfo.setRemarks(ucUserSourceInfo.getInviterId().toString());
        }
        //保存处方编号
        if (SOURCE_LIST.contains(ucUserSourceInfo.getSource())) {
            ucUserSourceInfo.setRemarks(ucUserSourceInfo.getPrescriptionSn());
        }
        ucUserSourceService.process(ucUserSourceInfo);
        return Result.success();
    }

    @Override
    public Result<Void> saveUserSourceInfo(UcUserSourceInfoDTO userSourceInfo) {
        log.info("保存用户来源信息ucUserSourceInfo:{}", userSourceInfo);
        ucUserSourceService.saveUserSourceInfo(userSourceInfo);
        return Result.success();
    }

    @Override
    public Result<Integer> getUserSource(Long ucUserId, Integer accountType) {
        return Result.success(ucUserSourceService.getUserSourceByInviteeIdAndInviteeAccountType(ucUserId, accountType));
    }


    @Override
    public Result<Void> recordLocation(UcUserLocationDTO ucUserLocationDTO) {
        ucUserLocationDTO.setUcUserId(Objects.isNull(ucUserLocationDTO.getUcUserId()) ? UserUtil.getUserId() : ucUserLocationDTO.getUcUserId());
        log.info("记录用户位置信息ucUserSourceInfo:{}", ucUserLocationDTO);
        cacheManager.setLocation(ucUserLocationDTO);
        return Result.success();
    }

    @Override
    public Result<UcUserLocationDTO> getLocation(Long ucUserId) {
        return Result.success(cacheManager.getLocation(ucUserId));
    }

    @Override
    public Result<PageResult<UcBindDoctorInfoDTO>> getBindDoctorInfo(Long ucPatientId, Integer current, Integer size) {

        LambdaQueryWrapper<PatientPersonalDoctor> queryWrapper = Wrappers.<PatientPersonalDoctor>lambdaQuery()
                .eq(PatientPersonalDoctor::getUcPatientId, ucPatientId)
                .eq(PatientPersonalDoctor::getRelationFlag, 0)
                .orderByDesc(PatientPersonalDoctor::getCreateAt);

        Page<PatientPersonalDoctor> page = new Page<>(current, size);
        Page<PatientPersonalDoctor> personalDoctorPage = patientPersonalDoctorService.page(page, queryWrapper);

        List<PatientPersonalDoctor> records = personalDoctorPage.getRecords();

        if (CollectionUtils.isEmpty(records)){
            return Result.success(new PageResult<>(new ArrayList<>(), (int) personalDoctorPage.getTotal(), current, size));
        }
        List<UcBindDoctorInfoDTO> resultList = buildUcBindDoctorInfoDTO(records);

        dealFullCourseFlag(resultList, ucPatientId);
        return Result.success(new PageResult<>(resultList, (int) personalDoctorPage.getTotal(), size, current));
    }

    @Override
    public Result<Map<Long, Integer>> getScanCount(UserSearchRequest userSearchRequest) {
        return Result.success(ucUserSourceService.getScanCount(userSearchRequest));
    }

    @Override
    public Result<PageResult<UserScanResponse>> getScanList(UserSearchPageRequest userSearchPageRequest) {
        return Result.success(ucUserSourceService.getScanList(userSearchPageRequest));
    }

    @Override
    public Result<List<UserScanResponse>> getScanListByRequest(UserSearchRequest userSearchRequest) {
        return Result.success(ucUserSourceService.getScanListByRequest(userSearchRequest));
    }

    /**
     * 获取医生绑定的所有患者信息（包括名字模糊查询）
     * @param ucDoctorId 医生用户中心ID
     * @return
     */
    @Override
    public Result<List<ABCVO<BindPatientInfoVO>>> getBindPatientInfoList(Long ucDoctorId, String patientName) {
        return Result.success(ucUserSourceService.getBindPatientInfoList(ucDoctorId, patientName));
    }

    private void dealFullCourseFlag(List<UcBindDoctorInfoDTO> resultList, Long ucPatientId) {
        List<FullCourseRecordResponse> pendingDealList = patientRemotePlus.getByUcPatientIdList(Collections.singletonList(ucPatientId));

        if (CollUtil.isEmpty(pendingDealList)) {
            return;
        }

        Map<Long, FullCourseRecordResponse> resultMap = pendingDealList.stream().collect(Collectors.toMap(FullCourseRecordResponse::getUcDoctorId, v -> v, (v1, v2) -> v1));

        resultList.forEach(x -> {
            FullCourseRecordResponse fullCourseRecordResponse = resultMap.get(x.getUcDoctorId());
            if (null != fullCourseRecordResponse) {
                x.setCourseServicesFlag(fullCourseRecordResponse.getCourseServicesFlag());
                x.setCourseServicesCause(fullCourseRecordResponse.getCourseServicesCause());
            }
        });
    }


    private List<UcBindDoctorInfoDTO> buildUcBindDoctorInfoDTO(List<PatientPersonalDoctor> records){
        List<UcBindDoctorInfoDTO> resultList = new ArrayList<>();
        List<Long> ucDoctorIds = records.stream().map(PatientPersonalDoctor::getUcDoctorId).collect(Collectors.toList());

        //获取医生信息
        List<DoctorVO> doctorVOList;
        Result<List<DoctorVO>> doctorFacadeResult = doctorFacade.selectByUcUserIds(ucDoctorIds.stream().distinct().collect(Collectors.toList()));
        if (ResultStatus.SUCCESS.getCode().equals(doctorFacadeResult.getCode())) {
            doctorVOList = doctorFacadeResult.getData();
        } else {
            throw new BusinessException("获取医生信息失败！");
        }
        Map<Long, DoctorVO> doctorVOMap = doctorVOList.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, t -> t, (v1, v2) -> v1));


        for (PatientPersonalDoctor patientPersonalDoctor : records) {
            DoctorVO doctorVO = doctorVOMap.get(patientPersonalDoctor.getUcDoctorId());
            if (Objects.isNull(doctorVO)){
                log.error("获取患者绑定医生来源，医生信息为空！ucDoctorId：{}", patientPersonalDoctor.getUcDoctorId());
                continue;
            }
            UcBindDoctorInfoDTO dto = new UcBindDoctorInfoDTO();
            dto.setDoctorId(patientPersonalDoctor.getDoctorId());
            dto.setUcDoctorId(patientPersonalDoctor.getUcDoctorId());
            dto.setBindTime(patientPersonalDoctor.getCreateAt());
            dto.setDoctorName(doctorVO.getName());
            dto.setBindSource(patientPersonalDoctor.getSource());
            dto.setBindSourceDesc(UcUserSourceEnum.getSourceByValue(patientPersonalDoctor.getSource()));
            dto.setAcademicTitle(doctorVO.getAcademicTitle());
            dto.setHospitalName(doctorVO.getHospitalName());
            dto.setDepartmentName(doctorVO.getDepartmentName());
            resultList.add(dto);
        }
        return resultList;
    }

    @Override
    public Result<UcScanRecordResponse> queryLastScanRecord(String unionId, Integer source) {
        UcScanRecordResponse ucScanRecordResponse = ucScanRecordService.queryLastScanRecord(unionId, source);
        return Result.success(ucScanRecordResponse);
    }

    @Override
    public Result<Void> patientCommonHandle(PatientCommonHandleReq req) {
        return commonBdAccompanyDealHandler.patientCommonHandle(req);
    }

    @Override
    public Result<List<UcUserSourceVO>> getUserSourceByRequest(UserSourceRequest userSourceRequest) {
        return Result.success(ucUserSourceService.getUserSourceByRequest(userSourceRequest));
    }

    @Override
    public Result<UcScanRecordResponse> queryLastScanListRecord(String unionId, List<Integer> sources) {
        UcScanRecordResponse ucScanRecordResponse = ucScanRecordService.queryLastScanListRecord(unionId, sources);
        return Result.success(ucScanRecordResponse);
    }

    @Override
    public Result<List<UcScanRecordResponse>> queryTodayScanRecord(String unionId) {
        List<UcScanRecordResponse> ucScanRecordResponses = ucScanRecordService.queryTodayScanRecord(unionId);
        return Result.success(ucScanRecordResponses);
    }

    @Override
    public Result<List<UcScanRecordResponse>> queryReceiveScanRecordList(@RequestBody UcScanAccompanyRequest request) {
        List<UcScanRecordResponse> ucScanRecordResponses = ucScanRecordService.queryReceiveScanRecordList(request);
        return Result.success(ucScanRecordResponses);
    }

    @Override
    public Result<Void> patientCommonHandleRefresh(PatientCommonHandleReq req) {
        return commonBdAccompanyDealHandler.patientCommonHandleRefresh(req);
    }

    @Override
    public Result<UcScanRecordResponse> queryLastSmartScan(String remark, List<Integer> sources) {
        UcScanRecordResponse  ucScanRecordResponse = ucScanRecordService.queryLastSmartScan(remark, sources);
        return Result.success(ucScanRecordResponse);
    }
}
