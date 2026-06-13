package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.Reward;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.patient.dao.IRewardDao;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;

/**
 * 打赏信息持久化实现
 * @author xuchong
 * @since 1.0.0
 * @version 2016年6月15日 下午14:59:53 by kumu
 */
@Repository
public class RewardDao extends DefaultBaseDaoImpl<Reward,Long> implements IRewardDao {

    @Override
    public Map<String, Object> getRewardListByDoctorId(Long doctorId, Integer page, Integer num) {
        // 获取医生打赏信息
        String hql = "from Reward reward where reward.doctorId=? and status=? order by reward.createAt desc";
        Map<String, Object> resultMap = new HashMap<>();
        // 如果page和num都大于0时说明需要分页查询，否则查询全部记录
        if (page > 0 && num > 0) {
            Page<Reward> rewardList = pagedQuery(hql, page, num, doctorId, PatientConstant.REWARD_EFFECTIVE_STAUTS);
            resultMap.put("list", rewardList.getResult());
            resultMap.put("totalCount", rewardList.getTotalCount());
        } else {
            List<Reward> rewardList = super.find(hql, new Object[] { doctorId, PatientConstant.REWARD_EFFECTIVE_STAUTS });
            resultMap.put("list", rewardList);
            resultMap.put("totalCount", rewardList.size());
        }
        return resultMap;
    }

    @Override
    public Reward getRewardByCommentAndConsultSession(Long commentId, Long consultSessionId) {
        String hql = "from Reward reward where reward.commentId=? and consult_session_id=?";
        List<Reward> rewardList = super.find(hql, new Object[] { commentId, consultSessionId });
        return rewardList.size() > 0 ? rewardList.get(0) : null;
    }

}
