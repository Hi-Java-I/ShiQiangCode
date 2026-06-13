package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrPhoneContact;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrPhoneContactDao;

/**
 * 医生手机联系人持久层实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DrPhoneContactDaoImpl extends DefaultBaseDaoImpl<DrPhoneContact, Long> implements IDrPhoneContactDao {

    @Override
    public void saveOrUpdate(DrPhoneContact phoneContact) {
        super.saveOrUpdate(phoneContact);
    }

    @Override
    public List<DrPhoneContact> getContactsByDoctor(Long doctorId) {
        String hql = "from DrPhoneContact where doctorId = ? and patientId is null";
        List<DrPhoneContact> contacts = this.find(hql, doctorId);
        return contacts;
    }

    @Override
    public Map<String, DrPhoneContact> getPhonesByDoctor(Long doctorId) {
        // 医生手机联系人
        List<DrPhoneContact> contacts = this.getContactsByDoctor(doctorId);
        // 手机号-联系人 map
        Map<String, DrPhoneContact> resultMap = new HashMap<>();

        // 处理map数据
        for (DrPhoneContact contact : contacts) {
            resultMap.put(contact.getPhone(), contact);
        }
        return resultMap;
    }

    @Override
    public DrPhoneContact getById(Long id) {
        return super.get(id);
    }
}
