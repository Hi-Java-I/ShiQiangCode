/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.ConsultBill;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IConsultBillDao;

/**
 * 账单持久层
 * @author guoyongxiang
 * @since 2.0.0
 */
@Repository
public class ConsultBillDaoImpl extends DefaultBaseDaoImpl<ConsultBill, Long> implements IConsultBillDao {

}
