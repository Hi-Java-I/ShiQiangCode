package com.naiterui.ehp.bs.patient.dao.qrcode;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.vo.qrcode.ReplyDoctorVo;

/**
 * <pre>
 *
 * </pre>
 *

 * @date 2018/9/13 19:57
 * @since 1.0.0
 */
public interface IPatientAttentionReplyLabelRelationDao extends IEntityDao<ReplyDoctorVo,Long> {

    List<ReplyDoctorVo> getList();
}
