package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.po.DaDoctorAssistantPO;
import com.drstrong.health.user.entity.DaDoctorAssistantEntity;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 医生助手信息表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-28
 */
public interface DaDoctorAssistantDao extends BaseMapper<DaDoctorAssistantEntity> {
    Integer updateAccountStatus(@Param("ucUserId") Long ucUserId, @Param("accountStatus") Integer accountStatus);

    DaDoctorAssistantEntity selectByErpId(@Param("erpId") String erpId);

    DaDoctorAssistantEntity selectByUcUserId(@Param("ucUserId") Long ucUserId);

    List<DaDoctorAssistantEntity> selectByUcUserIds(@Param("ucUserIds") List<Long> ucUserIds);

    DaDoctorAssistantVO selectDoctorAssistantByUcUserId(@Param("ucUserId") Long ucUserId);

    List<DaDoctorAssistantEntity> selectByUcType();

    Integer selectShiftStatusByUcUSerId(@Param("ucUserId") Long ucUserId);

    Integer updateShiftStatus(@Param("ucUserId") Long ucUserId, @Param("shiftStatus") Integer shiftStatus);

    List<Long> selectUcUserIdByShiftStatus(@Param("shiftStatus") Integer shiftStatus);

    List<Long> selectUcUserIdByAccountStatus(@Param("accountStatus") Integer accountStatus);

    List<DaDoctorAssistantEntity> selectAllUser(@Param("ucUserId") Long ucUserId);

    List<DaDoctorAssistantPO> selectByUcUserIdList(@Param("ucUserIdList") List<Long> ucUserIdList);

    List<Long> selectAllocatableAssistantIdList(@Param("shiftStatus") Integer shiftStatus);

    List<DaDoctorAssistantPO> selectAssistantIdByAccountStatus(@Param("accountStatus") Integer accountStatus);

    List<DaDoctorAssistantEntity> selectAssistantByUserIdList(@Param("ucUserIdList") List<Long> ucUserIdList);

    DaDoctorAssistantEntity selectByUcUserIdAndAccountStatus(@Param("ucUserId") Long ucUserId, @Param("accountStatus") Integer accountStatus);

    List<DaDoctorAssistantEntity> selectAllUserByWorkOrderType(@Param("ucUserId") Long ucUserId, @Param("workOrderType") Integer workOrderType);

    DaDoctorAssistantPO selectByUcUserIdAndNotDel(@Param("ucUserId") Long ucUserId);

    List<DaDoctorAssistantEntity> selectByErpIdList(@Param("erpIdList") List<String> erpIdList);

    List<DaDoctorAssistantEntity> selectByShiftStatusAndType(@Param("shiftStatus") Integer shiftStatus, @Param("type") Integer type);

    List<DaDoctorAssistantPO> selectByShiftStatus(@Param("shiftStatus") Integer shiftStatus);

    List<DaDoctorAssistantPO> selectByDepIds(@Param("depIds") List<Long> depIds);
}
