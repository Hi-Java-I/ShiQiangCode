package com.naiterui.ehp.bs.recommend.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.recommend.bean.ChineseDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.dao.IChineseDiagnosisDao;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Repository
public class ChineseDiagnosisDaoImpl extends DefaultBaseDaoImpl<ChineseDiagnosis, Long> implements IChineseDiagnosisDao {

    @Override
    public List<ChineseDiagnosis> findByNames(List<String> nameList) {
        List<ChineseDiagnosis> list = new ArrayList<>();
        if (nameList == null || nameList.isEmpty()) {
            return list;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nameList.size(); i++) {
            sb.append("?").append(",");
        }
        if (sb.lastIndexOf(",") == sb.length() - 1) {
            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        if (sb.length() > 0) {
            String hql = " from ChineseDiagnosis where name in (" + sb.toString() + ")";
            list = super.find(hql, nameList.toArray());
        }
        return list;
    }

    @Override
    public List<ChineseDiagnosis> findByIds(Set<Long> idSet) {
        List<ChineseDiagnosis> list = new ArrayList<>();
        if (idSet == null || idSet.isEmpty()) {
            return list;
        }
        StringBuilder sb = new StringBuilder();
        for (Long id : idSet) {
            sb.append(id).append(",");
        }
        if (sb.lastIndexOf(",") == sb.length() - 1) {
            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        if (sb.length() > 0) {
            String hql = " from ChineseDiagnosis where id in (" + sb.toString() + ")";
            list = super.find(hql);
        }
        return list;
    }
    
    @Override
    public Page<ChineseDiagnosis> findByPage(int page, int num) {
        return super.pagedQuery("from ChineseDiagnosis ", page, num);
    }

    @Override
    public List<ChineseDiagnosis> findByCode(String code) {
        List<ChineseDiagnosis> list = super.find("from ChineseDiagnosis where code = ?", code);
        return list;
    }

    @Override
    public List<ChineseDiagnosis> findAll() {
        List<ChineseDiagnosis> list = super.find("from ChineseDiagnosis");
        return list;
    }

    @Override
    public List<ChineseDiagnosis> findByGb21DiagnosisNames(List<String> nameList) {
        List<ChineseDiagnosis> list = new ArrayList<>();
        if (nameList == null || nameList.isEmpty()) {
            return list;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nameList.size(); i++) {
            sb.append("?").append(",");
        }
        if (sb.lastIndexOf(",") == sb.length() - 1) {
            sb.deleteCharAt(sb.lastIndexOf(","));
        }
        if (sb.length() > 0) {
            String hql = " from ChineseDiagnosis where gb21Name in (" + sb.toString() + ")";
            list = super.find(hql, nameList.toArray());
        }
        return list;
    }
}
