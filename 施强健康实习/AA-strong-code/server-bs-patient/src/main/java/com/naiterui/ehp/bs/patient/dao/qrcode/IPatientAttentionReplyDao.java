package com.naiterui.ehp.bs.patient.dao.qrcode;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.PatientAttentionReply;

/**
 * <pre>
 *
 * </pre>
 *

 * @date 2018/9/12 15:30
 * @since 1.0.0
 */
public interface IPatientAttentionReplyDao extends IEntityDao<PatientAttentionReply,Long> {

    List<PatientAttentionReply> getReplyList(Long id);

}
