package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrConsultReportFile;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrConsultReportFileDao;

@Repository
public class DrConsultReportFileDaoImpl extends DefaultBaseDaoImpl<DrConsultReportFile,Long> implements IDrConsultReportFileDao {

    @Override
    public List<DrConsultReportFile> findAllByReportId(Long reportId) {
        String hql = "from DrConsultReportFile where reportId = ? ";
        return super.find(hql, reportId);
    }

}