package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.BusinessArea;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IBusinessAreaDao extends IEntityDao<BusinessArea, Long> {

    BusinessArea getBusiAreaInfo(Long supBusinessId, Long cityId);

}