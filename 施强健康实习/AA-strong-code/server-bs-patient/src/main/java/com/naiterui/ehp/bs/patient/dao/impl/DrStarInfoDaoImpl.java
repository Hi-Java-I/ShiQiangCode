package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrStarInfo;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrStarInfoDao;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.TitleUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.vo.doctor.StarInfoVO;

@Repository
public class DrStarInfoDaoImpl extends DefaultBaseDaoImpl<DrStarInfo,Long> implements IDrStarInfoDao {

    /**
     * 查询明星医生
     * IDrStarInfoDao.findDrStarInfo()
     * @Author YongYang
     * @Date 2016年7月20日
     * @since 1.0.0
     * @param num
     * @return
     */
    @Override
    public List<StarInfoVO> findDrStarInfo(int num) {
        List<StarInfoVO> result = new ArrayList<>();
        String sql = "SELECT D.title_id titleId,D.`name` name ,DSI.background_img,DSI.fuzzy_img, "
                + "IFNULL((SELECT DD.name FROM dr_department AS DD WHERE DD.id =D.department_id),D.custom_department) AS departmentName "
                + "FROM dr_star_info AS DSI LEFT JOIN doctor AS D " + "ON DSI.doctor_id = D.id LIMIT 0," + num;

        List<Object[]> rs = super.findBySQLQuery(sql);
        String rewardImgDomain = ConfigKeyUtil.getString(PatientConstant.REWARD_IMG_DOMAIN);
        for (Object[] obj : rs) {
            StarInfoVO starInfoVo = new StarInfoVO();
            starInfoVo.setTitle(obj[0] == null ? "" : TitleUtil.getTitle(Integer.parseInt(obj[0].toString())));
            starInfoVo.setName(obj[1] == null ? "" : obj[1].toString());
            String backgroundImg = rewardImgDomain + obj[2].toString();
            starInfoVo.setBackgroundImg(backgroundImg);
            String fuzzyImg = rewardImgDomain + obj[3].toString();
            starInfoVo.setFuzzyImg(fuzzyImg);
            starInfoVo.setDepartmentName(obj[4] == null ? "" : obj[4].toString());
            result.add(starInfoVo);
        }
        return result;
    }

}
