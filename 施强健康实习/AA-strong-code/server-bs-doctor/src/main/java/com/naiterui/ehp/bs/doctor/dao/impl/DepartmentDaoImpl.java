/**
* 
*/
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.Department;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IDepartmentDao;

/**
 * @Description 科室持久层
 */
@Repository
public class DepartmentDaoImpl extends DefaultBaseDaoImpl<Department, Integer> implements IDepartmentDao {

    @Override
    public List<Department> getDepartmentList() {
        return super.find("from Department where available = ? order by sort asc", true);
    }

    @Override
    public List<Department> getDepartmentsByIds(List<Integer> ids) {
        // id集合转字符串，逗号隔开
        String idsStr = StringUtil.convertListToStr(ids);
        return super.find(" from Department where id in ( " + idsStr + ")  and available = ? order by sort asc", true);
    }
}
