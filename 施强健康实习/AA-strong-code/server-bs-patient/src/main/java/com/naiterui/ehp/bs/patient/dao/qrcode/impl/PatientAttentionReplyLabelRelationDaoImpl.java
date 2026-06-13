package com.naiterui.ehp.bs.patient.dao.qrcode.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.qrcode.IPatientAttentionReplyLabelRelationDao;
import com.naiterui.ehp.bs.patient.vo.qrcode.ReplyDoctorVo;

/**

 * @Date:2018/11/26
 * @Time:17:13
 * @Version:V1.0
 */
@Repository
public class PatientAttentionReplyLabelRelationDaoImpl extends DefaultBaseDaoImpl<ReplyDoctorVo,Long> implements IPatientAttentionReplyLabelRelationDao {
    @Override
    public List<ReplyDoctorVo> getList() {
        String sql = "SELECT ar.attention_reply_id,cl.user_id FROM patient_attention_reply_label_relation ar LEFT JOIN cms_user_label cl  ON ar.label_id = cl.label_id";
        return super.sqlQuery(ReplyDoctorVo.class,sql,null);
    }
}
