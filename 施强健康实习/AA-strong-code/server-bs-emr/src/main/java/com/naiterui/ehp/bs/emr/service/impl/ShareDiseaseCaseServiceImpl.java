package com.naiterui.ehp.bs.emr.service.impl;
import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.EmUserTypeMapEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.im.ShareDiseaseCaseMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.emr.dto.ShareDiseaseCaseItemDTO;
import com.naiterui.ehp.bs.emr.dto.request.ShareDiseaseCaseRequest;
import com.naiterui.ehp.bs.emr.entity.mysql.ShareDiseaseCase;
import com.naiterui.ehp.bs.emr.entity.mysql.ShareDiseaseCaseItem;
import com.naiterui.ehp.bs.emr.mapper.ShareDiseaseCaseMapper;
import com.naiterui.ehp.bs.emr.service.IShareDiseaseCaseItemService;
import com.naiterui.ehp.bs.emr.service.IShareDiseaseCaseService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.emr.vo.ShareDiseaseCaseVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 分享病例 服务实现类
 * </p>
 *
 * @author lx
 * @since 2023-03-23
 */
@Service
@Slf4j
public class ShareDiseaseCaseServiceImpl extends ServiceImpl<ShareDiseaseCaseMapper, ShareDiseaseCase> implements IShareDiseaseCaseService {

    @Autowired
    private IShareDiseaseCaseItemService shareDiseaseCaseItemService;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private ImGroupCommonApi imGroupCommonApi;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> saveAndSend(ShareDiseaseCaseRequest request) {
        // 校验当前人是否还在该群中
        Integer emUserType = EmUserTypeMapEnum.getEmUserTypeByUserType(UserUtil.getRole());
        CommonResponse<Void> response = imGroupCommonApi.isInGroup(UserUtil.getUserId(), emUserType, request.getTo());
        if (!response.isSuccess()) {
            return Result.failed(response.getMsg());
        }

        // 保存分享病例
        ShareDiseaseCase shareDiseaseCase = buildShareDiseaseCase(request);
        this.save(shareDiseaseCase);
        Long shareDiseaseCaseId = shareDiseaseCase.getId();

        // 保存分享病例明细
        List<ShareDiseaseCaseItem> items = buildShareDiseaseCaseItemList(shareDiseaseCaseId, request.getItems());
        shareDiseaseCaseItemService.saveBatch(items);

        // 发送病历
        sendShareDiseaseCase(request, shareDiseaseCaseId);
        return Result.success();
    }

    @Override
    public Result<ShareDiseaseCaseVO> detail(Long shareDiseaseCaseId) {
        // 查询分享病例
        ShareDiseaseCase shareDiseaseCase = this.getById(shareDiseaseCaseId);
        if (shareDiseaseCase == null) {
            return Result.failed("数据不存在");
        }

        // 查询明细项列表
        Wrapper<ShareDiseaseCaseItem> queryWrapper = Wrappers.<ShareDiseaseCaseItem>lambdaQuery()
                .eq(ShareDiseaseCaseItem::getShareDiseaseCaseId, shareDiseaseCaseId);
        List<ShareDiseaseCaseItem> items = shareDiseaseCaseItemService.list(queryWrapper);

        // 组装VO
        ShareDiseaseCaseVO result = buildShareDiseaseCaseVO(shareDiseaseCase, items);
        return Result.success(result);
    }

    private ShareDiseaseCase buildShareDiseaseCase(ShareDiseaseCaseRequest request) {
        Long userId = UserUtil.getUserId();
        Integer userRole = UserUtil.getRole();

        ShareDiseaseCase shareDiseaseCase = new ShareDiseaseCase();
        shareDiseaseCase.setCaseName(request.getCaseName());
        shareDiseaseCase.setCaseDesc(request.getCaseDesc());
        shareDiseaseCase.setCreatedByType(userRole);
        shareDiseaseCase.setCreatedBy(userId);
        shareDiseaseCase.setChangedBy(userId);

        setDoctorInfoWhenBuildShareDiseaseCase(request.getDoctorId(), shareDiseaseCase);
        setPatientInfoWhenBuildShareDiseaseCase(request.getPatientId(), shareDiseaseCase);
        return shareDiseaseCase;
    }

    private void setDoctorInfoWhenBuildShareDiseaseCase(Long doctorId, ShareDiseaseCase shareDiseaseCase){
        shareDiseaseCase.setDoctorId(doctorId);
        Result<DoctorVO> doctorVOResult = doctorFacade.selectById(doctorId);
        if (doctorVOResult != null && doctorVOResult.isSuccess()) {
            DoctorVO doctorVO = doctorVOResult.getData();
            if (doctorVO != null) {
                shareDiseaseCase.setUcDoctorId(doctorVO.getUcUserId());
                shareDiseaseCase.setDoctorName(doctorVO.getName());
            }
        }
    }

    private void setPatientInfoWhenBuildShareDiseaseCase(Long patientId, ShareDiseaseCase shareDiseaseCase){
        shareDiseaseCase.setPatientId(patientId);
        Result<PatientVO> patientVOResult = patientFacade.selectById(patientId);
        if (patientVOResult != null && patientVOResult.isSuccess()) {
            PatientVO patientVO = patientVOResult.getData();
            if (patientVO != null) {
                shareDiseaseCase.setUcPatientId(patientVO.getUcUserId());
                shareDiseaseCase.setPatientName(StringUtils.isNotEmpty(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
            }
        }
    }

    private List<ShareDiseaseCaseItem> buildShareDiseaseCaseItemList(Long shareDiseaseCaseId, List<ShareDiseaseCaseItemDTO> itemDTOs) {
        return itemDTOs.stream()
                .map(itemDTO -> {
                    ShareDiseaseCaseItem item = BeanUtil.copyProperties(itemDTO, ShareDiseaseCaseItem.class);
                    item.setShareDiseaseCaseId(shareDiseaseCaseId);
                    item.setId(null);
                    return item;
                })
                .collect(Collectors.toList());
    }

    private void sendShareDiseaseCase(ShareDiseaseCaseRequest request, Long shareDiseaseCaseId) {
        CustomMessageDTO customMessageDTO = new CustomMessageDTO();
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setFrom(UserUtil.getUserId().toString());
        // 用户角色类型转环信用户角色类型
        customMessageDTO.setFromType(EmUserTypeMapEnum.getUserTypeEnumByUserRole(UserUtil.getRole()));
        customMessageDTO.setTo(request.getTo());
        customMessageDTO.setMsgType(MsgTypeEnum.SHARE_DISEASE_CASE.getBusinessType());

        ShareDiseaseCaseMessage message = new ShareDiseaseCaseMessage();
        message.setCaseId(shareDiseaseCaseId);
        message.setCaseName(request.getCaseName());
        message.setCaseDesc(request.getCaseDesc());
        customMessageDTO.setData(BeanUtil.beanToMap(message));

        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithGroup(customMessageDTO);
        log.info("发送分享病例，param={}，result={}", customMessageDTO, response);
    }

    private ShareDiseaseCaseVO buildShareDiseaseCaseVO(ShareDiseaseCase shareDiseaseCase, List<ShareDiseaseCaseItem> items) {
        ShareDiseaseCaseVO result = BeanUtil.copyProperties(shareDiseaseCase, ShareDiseaseCaseVO.class);
        List<ShareDiseaseCaseItemDTO> itemDTOS = items.stream()
                .map(item -> BeanUtil.copyProperties(item, ShareDiseaseCaseItemDTO.class))
                .collect(Collectors.toList());
        result.setItems(itemDTOS);
        return result;
    }
}
