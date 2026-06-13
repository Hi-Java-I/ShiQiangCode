package com.drstrong.health.user.service.doctorassistant;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.DaDoctorAssistantEntity;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;

import java.util.List;

/**
 * <p>
 * 医生助手信息表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-28
 */
public interface IDaDoctorAssistantService extends IService<DaDoctorAssistantEntity> {
    Integer updateAccountStatus(Long ucUserId, Integer accountStatus,Integer workOrderType);

    DaDoctorAssistantEntity selectByErpId(String erpId);

    DaDoctorAssistantEntity selectByUcUserId(Long ucUserId);

    List<DaDoctorAssistantEntity> selectByUcUserIds(List<Long> ucUserIds);

    List<DaDoctorAssistantEntity> selectByUcType();

    DaDoctorAssistantVO selectDoctorAssistantByUcUserId(Long userId);

    Integer selectShiftStatusByUcUSerId(Long ucUserId);

    Integer updateShiftStatus(Long ucUserId, Integer shiftStatus);

    List<Long> selectUcUserIdByShiftStatus(Integer shiftStatus);

    List<Long> selectUcUserIdByAccountStatus(Integer accountStatus);

    List<DaDoctorAssistantVO> selectAllUser(Long ucUserId);

    List<DaDoctorAssistantVO> selectByUcUserIdList(List<Long> ucUserIdList);

    List<Long> selectAllocatableAssistantIdList(Integer onDuty);

    List<DaDoctorAssistantVO> selectAssistantIdByAccountStatus(Integer accountStatus);

    List<DaDoctorAssistantVO> selectAssistantByUserIdList(List<Long> ucUserIdList);

    DaDoctorAssistantVO selectByUcUserIdAndAccountStatus(Long ucUserId, Integer accountStatus);

    List<DaDoctorAssistantVO> selectAllUserByWorkOrderType(Long ucUserId, Integer workOrderType);

    DaDoctorAssistantVO selectByUcUserIdAndNotDel(Long ucUserId);

    List<DaDoctorAssistantVO> selectByErpIdList(List<String> erpIdList);

    List<DaDoctorAssistantVO> selectAllNotDel();

    List<DaDoctorAssistantVO> selectByShiftStatusAndType(Integer shiftStatus, Integer type);

    List<DaDoctorAssistantVO> selectByShiftStatus(Integer shiftStatus);

    List<DaDoctorAssistantVO> selectByDepIds(List<Long> depIds);
}
