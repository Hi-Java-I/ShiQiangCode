package com.naiterui.ehp.bs.patient.dao.qrcode.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.qrcode.IPatientAttentionReplyDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.PatientAttentionReply;

/**

 * Date:2018/9/12
 * Time:15:33
 */
@Repository
public class PatientAttentionReplyDaoImpl extends DefaultBaseDaoImpl<PatientAttentionReply,Long> implements IPatientAttentionReplyDao {

    @Override
    public List<PatientAttentionReply> getReplyList(Long id) {
        String sql = "SELECT * FROM patient_attention_reply  WHERE id = ? ";
        List<PatientAttentionReply> list = super.sqlQuery(PatientAttentionReply.class,sql,id);
        return list;
    }
}
