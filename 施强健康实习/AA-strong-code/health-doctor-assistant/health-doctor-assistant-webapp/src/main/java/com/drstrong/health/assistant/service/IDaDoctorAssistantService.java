package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.entity.DaDoctorAssistant;
import com.drstrong.health.assistant.model.response.AutoChangeStatusVO;
import com.drstrong.health.assistant.model.response.DoctorAssistantShiftStatusDetailVO;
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
public interface IDaDoctorAssistantService {
    /**
     * 切换坐班状态（含业务）
     * @param ucUserId
     * @param shiftStatus
     */
    void switchShiftStatus(Long ucUserId, Integer shiftStatus, String switchReason, Integer switchShiftType);

    void doSwitchShiftStatus(Integer shiftStatus, DaDoctorAssistantVO vo, Integer rollbackType, String switchReason, Integer switchShiftType);

    /**
     * 查询所有用户
     * @return
     */
    List<DaDoctorAssistant> queryAllUser(Long ucUserId);

    /**
     * 根据医助用户中心id，查询医助信息
     */
    DaDoctorAssistantVO queryDoctorAssistantByUserId(Long assistantBdUcUserId);

    /**
     * 查询转交对象列表
     * @return
     */
    List<DaDoctorAssistant> queryTransferUserList(Long ucUserId);

    /**
     * 处理健管连续未处理工单记录
     */
    void doctorAssistantUntreatedNote(String erpId, Integer operateType);

    /**
     * 根据分配标签获取医助列表
     */
    List<DaDoctorAssistant> queryDoctorAssistantListByAllocateTag(Integer allocateTag);

    Boolean queryIsPopUp(Integer sceneType);

    /**
     * 查询坐班详情和相关的一些配置（自动拒收数，自动休息）
     * @return
     */
    DoctorAssistantShiftStatusDetailVO queryShiftDetail();

    AutoChangeStatusVO autoUpdateShiftStatus(Integer shiftStatus, String switchReason);
}
