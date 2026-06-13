package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.ArrayList;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.ConsultBill;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IConsultBillDao;

/**
 * 问诊账单持久化接口实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class ConsultBillDaoImpl extends DefaultBaseDaoImpl<ConsultBill,Long> implements IConsultBillDao {

    @Override
    public List<ConsultBill> getBillsBySessions(List<Long> billIds) {
        StringBuilder ids = new StringBuilder();
        for (Long id : billIds) {

            if (billIds.indexOf(id) == 0) {
                ids.append("(").append(id).append(",");
            }
            if (billIds.indexOf(id) == billIds.size() - 1) {
                ids.append(id).append(")");
            } else {
                ids.append(id).append(",");
            }
        }

        // 空数组
        if (StringUtils.isEmpty(ids.toString())) {
            return new ArrayList<>();
        }
        String hql = "FROM ConsultBill where id in " + ids;
        return find(hql);
    }

    @Override
    public int getUpPayBill(Long patientId) {
        List<ConsultBill> bills = getUnPayBills(patientId);
        return bills == null ? 0 : bills.size();
    }

    @Override
    public Map<Long, ConsultBill> getBillsByIds(List<Long> billIds) {
        Map<Long, ConsultBill> billMap = new HashMap<>();
        StringBuilder ids = new StringBuilder("(");
        for (Iterator<Long> iter = billIds.iterator(); iter.hasNext();) {
            Long id = iter.next();
            ids.append(id);
            if (iter.hasNext()) {
                ids.append(",");
            }
        }
        ids.append(")");
        String hql = "FROM ConsultBill where id in " + ids;
        List<ConsultBill> bills = find(hql);
        for (ConsultBill bill : bills) {
            billMap.put(bill.getId(), bill);
        }
        return billMap;
    }

    @Override
    public List<ConsultBill> getUnPayBills(Long patientId) {
        // 正常收费或医生免单的问诊，未支付的账单
        String hql = "FROM ConsultBill where patientId = ? and (resourceType = 0 or resourceType = 1) and payStatus = 0 order by createdAt asc";
        return find(hql, patientId);
    }
}
