package com.drstrong.health.user.service.scale;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.scale.ScaleCenterSendEntity;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/30 9:39
 * @ClassName: IScaleCenterSendService
 * @Description : 量表中心发送记录Service
 */
public interface IScaleCenterSendService extends IService<ScaleCenterSendEntity> {

    /**
     * 根据发送人类型和发送人ucId查询记录
     *
     * @param sendUserType 发送人类型
     * @param sendUserId 发送人ucId
     * @return 发送记录
     */
    List<ScaleCenterSendEntity> queryScaleCenterBySendUserTypeAndSendUserId(Integer sendUserType, Long sendUserId);

    /**
     * 根据医患关系、量表中心ID查询量表发送记录
     *
     * @param scaleCenterIdList 量表中心ID
     * @param sendUserType 发送人类型
     * @param sendUserId 发送人
     * @param receiveUserType 接收人类型
     * @param receiveUserId 接收人
     * @return 发送记录
     */
    List<ScaleCenterSendEntity> queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(List<Long> scaleCenterIdList, Integer sendUserType, Long sendUserId, Integer receiveUserType, Long receiveUserId);

    /**
     * 通过关联量表结果ID查询对应的发送记录
     *
     * @param scaleResultId 量表结果ID
     * @return 发送记录
     */
    ScaleCenterSendEntity queryScaleCenterSendByScaleResultId(Long scaleResultId);

    /**
     * 通过关联量表结果ID查询对应的发送记录
     *
     * @param scaleResultIdList 量表结果ID
     * @return List<发送记录>
     */
    List<ScaleCenterSendEntity> queryScaleCenterSendListByScaleResultIds(List<Long> scaleResultIdList);
}
