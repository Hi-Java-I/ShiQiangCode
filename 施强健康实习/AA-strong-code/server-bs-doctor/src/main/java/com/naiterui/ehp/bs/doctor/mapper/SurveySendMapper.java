package com.naiterui.ehp.bs.doctor.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;
import com.naiterui.ehp.bs.doctor.dto.SurveyListDTO;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyCommonVO;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author cf
 */
@Mapper
public interface SurveySendMapper extends BaseMapper<SurveySend> {


    /**
     *  pc 医助量表列表
     * @param page
     * @param surveyListDTO
     * @return
     */
    Page<SurveyListVO> personalList(IPage<SurveyListVO> page,
                                    @Param("surveyListDTO") SurveyListDTO surveyListDTO,
                                    @Param("surveyShapeList") List<Integer> surveyShapeList);

    /**
     * 患者用户中心id转老Id
     * @param patientId
     * @return
     */
    Long getPatientId(Long patientId);

    Integer getGaugeList(@Param("recomId") Long recomId, @Param("onLine") Integer onLine);

    /**
     * ucPatientId、ucDoctorId、量表状态查询
     * @return
     * */
    Page<SurveyCommonVO> getListByPatientAndDoctorAndSurveySendState(IPage<SurveyCommonVO> page,
                                                                     @Param("surveyListDTO") SurveyListDTO surveyListDTO,
                                                                     @Param("surveySendStateList") List<Integer> surveySendStateList,
                                                                     @Param("surveyShapeList") List<Integer> surveyShapeList);

    /**
     * ucPatientId、ucDoctorId、量表状态查询
     * @return
     * */
    Page<SurveyCommonVO> getListByPatientAndDoctorAndSurveySendStateAndPatientProfileIds(IPage<SurveyCommonVO> page,
                                                                     @Param("surveyListDTO") SurveyListDTO surveyListDTO,
                                                                     @Param("surveySendStateList") List<Integer> surveySendStateList,
                                                                     @Param("surveyShapeList") List<Integer> surveyShapeList,
                                                                     @Param("patientProfileIds")List<Long> patientProfileIds);





    /**
     * 服务记录量表查询
     */
    SurveyCommonVO getListById(@Param("id") Long id);

    /**
     * 根据businessId查询BD姓名
     */
    String getSendNameByBusinessId(@Param("businessId") Long businessId);

}
