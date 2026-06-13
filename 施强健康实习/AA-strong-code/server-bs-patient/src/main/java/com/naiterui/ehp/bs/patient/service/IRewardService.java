package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.vo.doctor.RewardVO;

/**
 * 打赏信息业务逻辑接口
 * @since 1.0.0

 * @version 2016年6月15日 下午15:14:12 by kumu
 */
public interface IRewardService {

    /**
     * 根据医生id查询打赏信息，并按照打赏时间倒序排序
     * IRewardService.getRewardListByDoctorId()
     * @Author xuchong
     * @Date 2016年6月15日
     * @since 1.0.0
     * @param doctorId
     * @return
     * @History 2016年6月15日 下午15:16:49 by kumu
     */
    PageVO<RewardVO> getRewardListByDoctorId(Long doctorId, Integer page, Integer num) throws BusinessException;

    /**
     * 根据评价id查询打赏信息
     * IRewardService.getRewardByCommentId()
     * @Author xuchong
     * @Date 2016年6月15日
     * @since 1.0.0
     * @param commentId
     * @param consultSessionId
     * @return
     * @History 2016年6月15日 下午15:18:25 by kumu
     */
    RewardVO getRewardByCommentAndConsultSession(Long commentId, Long consultSessionId) throws BusinessException;
}
