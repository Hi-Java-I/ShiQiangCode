package com.naiterui.ehp.bs.cms.modules.doctorhelper.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.PhoneUtil;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.MobileUtil;
import com.drstrong.health.imapi.domain.dto.DaJoinGroupDTO;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.MassGroupInfoVO;
import com.drstrong.health.imapi.domain.vo.WorkOrderGroupInfoVO;
import com.drstrong.health.user.api.DhDoctorHelperFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.dto.HelperBindDoctorDTO;
import com.drstrong.health.user.dto.HelperBindInfoDTO;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.AsynUtils;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.dto.DoctorHelperDTO;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.feign.IAssistantFeignClient;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.request.DoctorHelperRequest;
import com.naiterui.ehp.bs.cms.modules.doctorhelper.service.IDoctorHelperService;
import com.naiterui.ehp.bs.cms.modules.represent.utils.MobileUtils;
import com.naiterui.ehp.bs.cms.modules.represent.utils.UploadFileUtils;
import com.naiterui.ehp.bs.cms.modules.represent.vo.DoctorHelperBindExcelVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.DoctorHelperBindVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DoctorHelperServiceImpl implements IDoctorHelperService {

    @Autowired
    private IAssistantFeignClient assistantFeignClient;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private DhDoctorHelperFacade doctorHelperFacade;

    @Autowired
    private ImServiceApi imServiceApi;

    @Override
    public CommonResponse<Void> saveOrUpdateDoctorHelper(DoctorHelperDTO dto) throws BusinessException {
        return assistantFeignClient.saveOrUpdateDoctorHelper(dto);
    }

    @Override
    public CommonResponse<PageResult<DoctorHelperInfoVO>> getDoctorHelperPageList(DoctorHelperRequest request) {
        return assistantFeignClient.doctorHelperPageList(request);
    }

    @Override
    public List<DoctorHelperBindVO> checkBindDoctorExcel(MultipartFile file) throws IOException, BusinessException {
        //1.文件校验
        List<DoctorHelperBindExcelVO> list;
        try {
            list = EasyExcel.read(file.getInputStream()).head(DoctorHelperBindExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写");
        }
        if (!isExcelFile(file)) {
            throw new BusinessException("文件类型错误");
        } else if (!UploadFileUtils.checkFileSize(file.getSize(), DoctorHelperBindVO.FILE_MAX_SIZE, DoctorHelperBindVO.FILE_CHECK_UNIT)) {
            throw new BusinessException("文件大小最多5M");
        } else if (DoctorHelperBindVO.EXCEL_MAX_NUM < list.size()) {
            throw new BusinessException("最多只能上传50条数据");
        } else if (list.size() <= 0) {
            throw new BusinessException("至少上传1条数据");
        }
        List<DoctorHelperBindVO> helperBindList = Lists.newArrayListWithCapacity(list.size());
        Map<Long, DoctorVO> doctorMap = fetchDoctorMap(list);
        Map<String, List<HelperBindInfoDTO>> helperMap = fetchHelperMap(list);

        Map<String, List<DoctorHelperBindExcelVO>> helperBindMap = list.stream().filter(vo -> vo.getPhone() != null).collect(Collectors.groupingBy(DoctorHelperBindExcelVO::getPhone));
        for (DoctorHelperBindExcelVO bindExcelVO : list) {
            DoctorHelperBindVO bindVO = buildHelperBindVO(bindExcelVO, doctorMap, helperMap, helperBindMap);
            helperBindList.add(bindVO);
        }
        return helperBindList;
    }

    @Override
    public void helperBindDoctor(List<HelperBindDoctorDTO> bindDoctorList) throws BusinessException {
        if (ArrayUtil.isEmpty(bindDoctorList)) {
            return;
        }
        for (HelperBindDoctorDTO dto : bindDoctorList) {
            Long helperUcId = dto.getHelperUcId();
            Long doctorUcId = dto.getDoctorUcId();
            if (ObjectUtil.hasEmpty(helperUcId, doctorUcId)) {
                throw new BusinessException("参数异常");
            }
            Result<DoctorVO> doctorVOResult = doctorFacade.selectByUcUserId(doctorUcId);
            if (ObjectUtil.isNull(doctorVOResult.getData())) {
                throw new BusinessException(String.format("%d医生不存在", doctorUcId));
            }
            Result<DoctorHelperInfoVO> doctorHelperInfoVOResult = doctorHelperFacade.queryByUcUserId(helperUcId);
            if (ObjectUtil.isNull(doctorHelperInfoVOResult.getData())) {
                throw new BusinessException(String.format("%d辅助账号不存在", helperUcId));
            }
        }
        Result<Boolean> result = doctorHelperFacade.batchBindDoctor(bindDoctorList);
        if (!result.isSuccess()) {
            throw new BusinessException(result.getMsg());
        }

        //绑定加入群聊
        AsynUtils.executor.execute(() -> helperBindDoctorAsync(bindDoctorList));
    }

    @Override
    public CommonResponse<Boolean> disableEnableAccount(String phone, Integer accountStatus) {
        doctorHelperFacade.updateAccountStatus(phone, accountStatus);
        return CommonResponse.success();
    }

    private void helperBindDoctorAsync(List<HelperBindDoctorDTO> bindDoctorList) {
        log.info("异步处理辅助账号绑定医生加入医患群聊, bindDoctorList:{}", bindDoctorList);
        for (HelperBindDoctorDTO dto : bindDoctorList) {
            Long doctorUcId = dto.getDoctorUcId();
            CommonResponse<List<MassGroupInfoVO>> groupResult = imServiceApi.getMassGroupByOwnerId(doctorUcId);
            List<MassGroupInfoVO> groupInfoVOS = groupResult.getData();
            if (!groupResult.isSuccess() || ArrayUtil.isEmpty(groupInfoVOS)) {
                log.warn("getMassGroupByOwnerId获取群聊失败, doctorUcId:{}", doctorUcId);
                continue;
            }
            for (MassGroupInfoVO groupInfo : groupInfoVOS) {
                Result<DoctorHelperInfoVO> helperResult = doctorHelperFacade.queryByUcUserId(dto.getHelperUcId());
                DoctorHelperInfoVO helperInfo = helperResult.getData();
                if (helperResult.isSuccess() && ObjectUtil.isNotNull(helperInfo)) {
                    DaJoinGroupDTO joinGroupDTO = new DaJoinGroupDTO();
                    joinGroupDTO.setGroupId(groupInfo.getGroupId());
                    joinGroupDTO.setUcUserId(dto.getHelperUcId());
                    joinGroupDTO.setUsername(helperInfo.getRealName());
                    joinGroupDTO.setHeadUrl("");
                    joinGroupDTO.setRoleType(UserTypeEnum.DOCTOR_HELPER.getValue());
                    // 辅助账号加入医患群聊
                    CommonResponse<WorkOrderGroupInfoVO> joinResponse = imServiceApi.joinAndGetMemberInfo(joinGroupDTO);
                    if (joinResponse.isSuccess()) {
                        log.warn("Helper account bound to doctor successfully, groupId: {}, helperUcId: {}", groupInfo.getGroupId(), dto.getHelperUcId());
                    }
                }
            }
        }
    }

    private Map<Long, DoctorVO> fetchDoctorMap(List<DoctorHelperBindExcelVO> list) {
        List<Long> doctorIds = list.stream().map(DoctorHelperBindExcelVO::getDoctorId).filter(Objects::nonNull).collect(Collectors.toList());
        if (ArrayUtil.isEmpty(doctorIds)) {
            return Collections.emptyMap();
        }
        List<DoctorVO> doctorVOList = doctorFacade.selectByIds(doctorIds).getData();
        if (ArrayUtil.isEmpty(doctorVOList)) {
            return Collections.emptyMap();
        }
        return doctorVOList.stream().collect(Collectors.toMap(DoctorVO::getId, Function.identity()));
    }

    private Map<String, List<HelperBindInfoDTO>> fetchHelperMap(List<DoctorHelperBindExcelVO> list) {
        List<String> phones = list.stream().map(DoctorHelperBindExcelVO::getPhone).collect(Collectors.toList());
        List<HelperBindInfoDTO> data = doctorHelperFacade.queryIfBindDoctorByPhones(phones).getData();
        if (CollUtil.isEmpty(data)) {
            return Collections.emptyMap();
        }
        return data.stream().collect(Collectors.groupingBy(HelperBindInfoDTO::getPhone));
    }

    private DoctorHelperBindVO buildHelperBindVO(DoctorHelperBindExcelVO bindExcelVO, Map<Long, DoctorVO> doctorMap, Map<String, List<HelperBindInfoDTO>> helperMap, Map<String, List<DoctorHelperBindExcelVO>> helperBindMap) {
        DoctorHelperBindVO bindVO = BeanUtil.copyProperties(bindExcelVO, DoctorHelperBindVO.class);
        String phone = bindExcelVO.getPhone();
        Long doctorId = bindExcelVO.getDoctorId();
        String checkResult = "校验通过";
        DoctorVO doctorVO = doctorMap.get(doctorId);
        List<HelperBindInfoDTO> helperBindInfoDTOS = helperMap.get(phone);
        if (StringUtils.isEmpty(phone)) {
            checkResult = "辅助账号不能为空";
        } else if (ObjectUtil.isNull(doctorId)) {
            checkResult = "医生ID不能为空";
        } else if (ObjectUtil.notEqual(phone.length(), 11)) {
            checkResult = "手机号格式有误";
        } else {
            if (ObjectUtil.isNull(doctorVO)) {
                checkResult = "医生ID不存在";
            } else if (CollUtil.isEmpty(helperBindInfoDTOS)) {
                checkResult = "辅助账号不存在";
            } else {
                bindVO.setCheckType(DoctorHelperBindVO.SUCCESS_FLAG);
            }
        }
        bindVO.setCheckResult(checkResult);
        if (ObjectUtil.isNotNull(doctorVO)) {
            bindVO.setDoctorName(doctorVO.getName());
            bindVO.setDoctorUcId(doctorVO.getUcUserId());
            bindVO.setHospitalName(doctorVO.getHospitalName());
        }
        HelperBindInfoDTO helperInfo = helperBindInfoDTOS.stream().findFirst().get();
        if (ObjectUtil.isNotNull(helperInfo)) {
            bindVO.setRealName(helperInfo.getRealName());
            bindVO.setHelperUcId(helperInfo.getHelperUcId());
        }
        return bindVO;
    }

    private boolean isExcelFile(MultipartFile file) {
        return file.getOriginalFilename() != null && (file.getOriginalFilename().toLowerCase().endsWith(".xlsx") || file.getOriginalFilename().toLowerCase().endsWith(".xls"));
    }
}
