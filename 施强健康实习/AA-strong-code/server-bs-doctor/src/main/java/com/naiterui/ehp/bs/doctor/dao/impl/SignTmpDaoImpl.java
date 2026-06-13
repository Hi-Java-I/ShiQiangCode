package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.ISignTmpDao;
import com.naiterui.ehp.bs.doctor.vo.DrPointHistoryTmpVO;

/**
 * @author guoyongxiang
 * @date 2019-03-21 15:44
 * @since 1.0.0
 */
@Repository
public class SignTmpDaoImpl extends DefaultBaseDaoImpl<Void, Long> implements ISignTmpDao {

    @Override
    public List<DrPointHistoryTmpVO> getPointHistorys(Long doctorId, Integer type, Date start, Date end) {
        String sql = "select id,doctor_id as doctorId, point, type, oid, created_at as createdAt, status, name, remark, cur_point as curPoint from dr_point_history where doctor_id=? and type=? and status=1 and created_at>? and created_at<?";
        return this.sqlQuery(DrPointHistoryTmpVO.class, sql, doctorId, type, start, end);
    }

    @Override
    public int saveRollbackPoint(Long doctorId, int point) {
        String sql = "update dr_point set total_point=total_point-?,applying_point=applying_point-?,changed_at=now(),changed_by='sign_rollback' where doctor_id=?";
        return this.executeSQLResult(sql, point, point, doctorId);
    }

    @Override
    public int deletePoint(Integer id){
        String sql = "DELETE FROM dr_point_history where id=?";
        return this.executeSQLResult(sql, id);
    }

    @Override
    public void deletePointBatch(List<Integer> ids){
        String sql = "DELETE FROM dr_point_history where id=?";
        List<Object[]> objs = new ArrayList<>();
        ids.forEach(id -> objs.add(new Integer[]{id}));
        this.batch(sql, objs);
    }

    @Override
    public void deleteSignDetailsBatch(List<Long> ids){
        String sql = "DELETE FROM dr_sign_day_details where id=?";
        List<Object[]> objs = new ArrayList<>();
        ids.forEach(id -> objs.add(new Long[]{id}));
        this.batch(sql, objs);
    }

    @Override
    public int saveRollbackSignRecord(Long doctorId, String signDate){
        String sql = "UPDATE dr_sign_point_record SET status=2,changed_at=now() WHERE doctor_id=? and sign_date=?";
        return this.executeSQLResult(sql, doctorId, signDate);
    }

    @Override
    public void saveRollbackSignRecordBatch(List<Object[]> params){
        String sql = "UPDATE dr_sign_point_record SET status=2,changed_at=now() WHERE doctor_id=? and sign_date=?";
        this.batch(sql, params);
    }
}
