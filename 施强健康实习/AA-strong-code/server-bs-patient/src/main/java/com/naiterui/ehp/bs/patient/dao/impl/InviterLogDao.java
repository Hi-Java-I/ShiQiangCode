package com.naiterui.ehp.bs.patient.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.InvterLog;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IInviterLogDao;

/**
 * 邀请持久化实现
 * @author Amber E-mail:E-mail地址
 * @version 2015年7月3日 下午6:40:39 by Amber
 */
@Repository
public class InviterLogDao extends DefaultBaseDaoImpl<InvterLog,Long> implements IInviterLogDao {

}
