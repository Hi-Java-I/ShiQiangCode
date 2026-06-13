package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.video.DrVideoPrepareReserve;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.IDrVideoPrepareDao;

/**
 * 医生出诊信息预备数据，持久层实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DrVideoPrepareDaoImpl extends DefaultBaseDaoImpl<DrVideoPrepareReserve, Long> implements IDrVideoPrepareDao {

    @Override
    public void saveOrUpdate(DrVideoPrepareReserve videoPrepareReserve) {
        super.saveOrUpdate(videoPrepareReserve);
    }

    @Override
    public void removeVideoPrepares(Calendar calendar) {
        if (calendar == null) {
            return;
        }
        String sql = "delete from dr_video_prepare_reserve where day <= ?";
        super.executeSQL(sql, calendar.getTime());
    }

    @Override
    public DrVideoPrepareReserve getDrPrepareInfoByDay(Long doctorId, Date day) {
        String hql = "FROM DrVideoPrepareReserve where doctorId = ? and day = ? order by changedAt desc";
        List<DrVideoPrepareReserve> prepareReserves = this.find(hql, doctorId, day);
        return prepareReserves.size() > 0 ? prepareReserves.get(0) : null;
    }

    @Override
    public void removeDrVideoPrepare(Long doctorId) {
        String sql = "delete from dr_video_prepare_reserve where doctor_id = ? ";
        super.executeSQL(sql, doctorId);
    }

    @Override
    public Page<DrVideoPrepareReserve> getPreparesByPage(Date day, int page, int num) {
        String hql = "From DrVideoPrepareReserve where day = ?";
        return super.pagedQuery(hql, page, num, day);
    }

    @Override
    public Map<Long, DrVideoPrepareReserve> getPreparesMap(List<Long> doctorIds, Calendar calendar) {
        // 返回结果map
        Map<Long, DrVideoPrepareReserve> resultMap = new HashMap<>();
        if (doctorIds == null || doctorIds.isEmpty()) {
            return resultMap;
        }
        String hql = "from DrVideoPrepareReserve where day = ? and doctorId in (" + doctorIds.toString().replace("[", "").replace("]", "") + ")";
        // 查询结果
        List<DrVideoPrepareReserve> prepares = super.find(hql, calendar.getTime());
        // 处理结果
        for (DrVideoPrepareReserve prepareReserve : prepares) {
            resultMap.put(prepareReserve.getDoctorId(), prepareReserve);
        }
        return resultMap;
    }

    @Override
    public void saveAll(List<Object[]> saveObjects) {
        String sql = "insert into dr_video_prepare_reserve (doctor_id,week_day,setting_info,day,created_at,changed_at) values (?,?,?,?,?,?)";
        super.batch(sql, saveObjects);
    }

    @Override
    public void updateAll(List<Object[]> updateObjects) {
        String sql = "update dr_video_prepare_reserve set setting_info = ?, changed_at = ? where id = ?";
        super.batch(sql, updateObjects);
    }

}
