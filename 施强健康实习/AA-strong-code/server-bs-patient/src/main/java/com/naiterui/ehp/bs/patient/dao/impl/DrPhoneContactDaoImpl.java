package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrPhoneContact;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrPhoneContactDao;

/**
 * 医生手机联系人持久层实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DrPhoneContactDaoImpl extends DefaultBaseDaoImpl<DrPhoneContact,Long> implements IDrPhoneContactDao {

    @Override
    public void saveOrUpdate(DrPhoneContact contact) {
        super.saveOrUpdate(contact);

    }

    @Override
    public Map<Long, DrPhoneContact> getContactMapByPhone(String phone) {
        // 获取手机号相关手机联系人记录（未绑定患者的），
        String hql = "from DrPhoneContact where phone = ? and patientId is null";
        List<DrPhoneContact> contacts = find(hql, phone);
        // 处理相关结果集为map key:医生id，value：手机联系人
        Map<Long, DrPhoneContact> resultMap = new HashMap<>();
        for (DrPhoneContact contact : contacts) {
            resultMap.put(contact.getDoctorId(), contact);
        }
        return resultMap;
    }

    @Override
    public DrPhoneContact getUnBindContactByDr(String phone, Long doctorId) {
        String hql = "FROM DrPhoneContact where phone = ? and doctorId = ? and patientId is null";
        List<DrPhoneContact> contacts = find(hql, new Object[] { phone, doctorId });
        return contacts.size() > 0 ? contacts.get(0) : null;
    }

}
