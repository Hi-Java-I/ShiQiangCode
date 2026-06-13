package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrConsultComment;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;

public interface IDrConsultCommentDao extends IEntityDao<DrConsultComment, Long> {

    /**
     * 根据医生ID获取星级评价数
     * DrConsultCommentDaoImpl.getCommentCount()
     * @Author guoyongxiang
     * @Date 2016年4月25日
     * @since 2.3.0
     * @param doctorId
     * @return
     */
    long getCommentCount(Long doctorId);

    /**
     * 好评数
     * <p>根据指定的等级，划分好评。计算数量</p>
     * @param doctorId 医生id
     * @param levels 等级，可以指定多个等级
     * @return
     * @Throws
     * @History 2016年7月26日 下午3:12:12 by wangchuan
     */
    long getGoodCommentCount(Long doctorId, Integer[] levels);

    Page<DrConsultComment> getAppraiseList(long doctorId, int pageNo, int pageSize);

}