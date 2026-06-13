/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Property;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrConsultComment;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.IDrConsultCommentDao;

/**
 * 医生星级评价持久层
 * @author guoyongxiang
 * @since 2.3.0
 */
@Repository
public class DrConsultCommentDaoImpl extends DefaultBaseDaoImpl<DrConsultComment, Long> implements IDrConsultCommentDao {

    /**
     * 评价不通过
     */
    private static final int COMMENT_AUDIT_NO_PASS_STATUS = 4;

    /**
     * @Author guoyongxiang
     * @Date 2016年4月25日
     * @since 1.0.0
     * @param doctorId
     * @return
     * @see IDrConsultCommentDao#getCommentCount(java.lang.Long)
     */
    @Override
    public long getCommentCount(Long doctorId) {
        String hql = "from DrConsultComment where doctorId=?";
        return this.getCount(hql, doctorId);
    }

    @Override
    public long getGoodCommentCount(Long doctorId, Integer[] levels) {
        StringBuilder sb = new StringBuilder(" from DrConsultComment where doctorId = ? ");
        if (levels != null && levels.length > 0) {
            int len = levels.length;
            sb.append(" and starLevel in ( ");
            for (int i = 0; i < len; i++) {
                sb.append(levels[i]);
                if (i != len - 1) {
                    sb.append(",");
                }
            }
            sb.append(" ) ");
        }
        return this.getCount(sb.toString(), doctorId);
    }

    @Override
    public Page<DrConsultComment> getAppraiseList(long doctorId, int pageNo, int pageSize) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));
        // 不查询评价不通过的
        detachedCriteria.add(Restrictions.not(Restrictions.eq("status", COMMENT_AUDIT_NO_PASS_STATUS)));
        // 创建时间倒叙
        detachedCriteria.addOrder(Property.forName("createdAt").desc());
        return this.pagedQuery(pageNo, pageSize, detachedCriteria);
    }

}
