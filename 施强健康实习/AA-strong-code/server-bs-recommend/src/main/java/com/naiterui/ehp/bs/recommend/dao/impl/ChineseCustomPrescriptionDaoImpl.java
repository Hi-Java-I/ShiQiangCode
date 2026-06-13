/**
 *
 */
package com.naiterui.ehp.bs.recommend.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bp.utils.emoji.EmojiUtil;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomPrescription;
import com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant;
import com.naiterui.ehp.bs.recommend.dao.IChineseCustomPrescriptionDao;
import com.naiterui.ehp.bs.recommend.vo.recom.req.CommonPrescriptonQueryVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

/**
 * @author Ldl
 * @since 1.0.0
 */
@Slf4j
@Repository
@Transactional
public class ChineseCustomPrescriptionDaoImpl extends DefaultBaseDaoImpl<ChineseCustomPrescription, Long> implements IChineseCustomPrescriptionDao {

    @Override
    public ChineseCustomPrescription findByDoctorIdAndName(Long doctorId, String name) {
        DetachedCriteria criteria = this.createDetachedCriteria();
        criteria.add(Restrictions.eq("doctorId", doctorId));
        criteria.add(Restrictions.eq("name", name));
        criteria.add(Restrictions.eq("invalid", 0));
        return super.findByCriteriaUnique(criteria);
    }

    @Override
    public List<ChineseCustomPrescription> list(Long doctorId, String keyword) {
        DetachedCriteria criteria = this.createDetachedCriteria();
        criteria.add(Restrictions.eq("doctorId", doctorId));
        criteria.add(Restrictions.eq("invalid", 0));
        if (StringUtils.isNotBlank(keyword)) {
            keyword = EmojiUtil.transferredMeaning(keyword);
            criteria.add(Restrictions.or(Restrictions.like("name", keyword, MatchMode.ANYWHERE),
                    Restrictions.like("groupName", keyword, MatchMode.ANYWHERE),
                    Restrictions.like("diagnosisKeyword", keyword, MatchMode.ANYWHERE)));
        }
        return super.findByCriteria(criteria);
    }

    @Override
    public Page<ChineseCustomPrescription> pagedQuery(CommonPrescriptonQueryVO commonPrescriptonQueryVO) {
        DetachedCriteria detachedCriteria = this.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("invalid", 0));
        if(null != commonPrescriptonQueryVO.getId()){
            detachedCriteria.add(Restrictions.eq("id", commonPrescriptonQueryVO.getId()));
        }
        if(null != commonPrescriptonQueryVO.getDoctorId()){
            detachedCriteria.add(Restrictions.eq("doctorId", commonPrescriptonQueryVO.getDoctorId()));
        }
        if(null != commonPrescriptonQueryVO.getDiagnoses()){
            detachedCriteria.add(Restrictions.like("diagnosis", commonPrescriptonQueryVO.getDiagnoses(), MatchMode.ANYWHERE));
        }
        if(null != commonPrescriptonQueryVO.getType()){
            if(PrescriptionConstant.QUERY_TYPE_NEW == commonPrescriptonQueryVO.getType()){
                detachedCriteria.add(Restrictions.eq("prescriptionId", 0L));
            }
            if(PrescriptionConstant.QUERY_TYPE_PRESCRIPTION == commonPrescriptonQueryVO.getType()){
                detachedCriteria.add(Restrictions.ne("prescriptionId", 0L));
            }
            if(null != commonPrescriptonQueryVO.getPrescriptonId()){
                detachedCriteria.add(Restrictions.eq("prescriptionId", commonPrescriptonQueryVO.getPrescriptonId()));
            }
        }
        return this.pagedQuery(commonPrescriptonQueryVO.getPageNo(), commonPrescriptonQueryVO.getPageSize(), detachedCriteria);
    }

    @Override
    public Page<ChineseCustomPrescription> getPage(int pageNo, int pageSize) {
        String hql = "from ChineseCustomPrescription";
        return this.pagedQuery(hql,pageNo,pageSize);
    }


}
