package com.naiterui.ehp.bs.cms.modules.user.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.mybatis.utils.DataDesensitizationUtils;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.app.mapper.FeedbackManagerMapper;
import com.naiterui.ehp.bs.cms.modules.app.vo.FeedbackVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.SalesExcelExport;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.EmployeeSalesMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.dto.DoctorInfoDTO;
import com.naiterui.ehp.bs.cms.modules.maintain.mapper.RepresentDoctorMapper;
import com.naiterui.ehp.bs.cms.modules.maintain.po.ExcelDoctorPO;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.RecomAuditLogMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicationRecomVO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentBindDoctorDTO;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.SalesManagerMapper;
import com.naiterui.ehp.bs.cms.modules.supervision.mapper.SqlMapper;
import com.naiterui.ehp.bs.cms.modules.supervision.po.ConsultPO;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.RecipeIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.user.entity.Doctor;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorBaseInfoVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.PatientBaseInfoVO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/8
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class DoctorMapperTest {

    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private RepresentDoctorMapper reDoctorMapper;
    @Autowired
    private RecomAuditLogMapper recomAuditLogMapper;
    @Resource
    private FeedbackManagerMapper feedbackManagerMapper;
    @Autowired
    private EmployeeSalesMapper employeeSalesMapper;
    @Autowired
    private SalesManagerMapper salesManagerMapper;
    @Autowired
    private SqlMapper sqlMapper;
    @Value("${mybatis-plugin.encrypt.encryptKey}")
    private String encryptKey;

    @Test
    public void select() {
        List<Long> doctorIdList = new ArrayList<>();
        doctorIdList.add(100L);
        doctorIdList.add(891L);
        List<DoctorInfoDTO> doctorInfoList = doctorMapper.getDoctorNameByIdList(doctorIdList);
        System.out.println(doctorInfoList.get(0).getDoctorPhone());
        System.out.println(doctorInfoList.get(1).getDoctorPhone());
        List<DoctorInfoDTO> doctorInfoList1 = doctorMapper.getDoctorInfoByIdList(doctorIdList);
        System.out.println(doctorInfoList1.get(0).getDoctorPhone());
        System.out.println(doctorInfoList1.get(1).getDoctorPhone());
        DoctorInfoDTO doctorInfo = doctorMapper.getDoctorInfoById(100L);
        System.out.println(doctorInfo.getDoctorPhone());
    }

    @Test
    public void selectOne() {
        DoctorBaseInfoVO sqlBase = doctorMapper.getById(100L);
        System.out.println(sqlBase.getPhone());
        List<DoctorBaseInfoVO> doctorVOS = this.doctorMapper.getByPatientId(1000071L);
        System.out.println(doctorVOS);
        PatientBaseInfoVO patientBaseInfoVO = patientMapper.get(1000071L);
        System.out.println(patientBaseInfoVO);

        RepresentBindDoctorDTO checkDoctorInfo = salesManagerMapper.getDoctorInfoByPhone("15399167917");

        LocalDate queryDate = LocalDate.now().minusDays(5);
        List<RecipeIndicatorsReq> recipeList = sqlMapper.getRecipes(queryDate);

        LocalDate date = LocalDate.of(2021, 10, 12);

        List<ConsultPO> consultList = sqlMapper.getReferDoPa(date);
        List<ConsultPO> consultList1 = sqlMapper.getConsultDoPa(date);

    }

    @Test
    public void list(){
        List<String> docPhoneList = new ArrayList<>();
        docPhoneList.add("15136255913");
        docPhoneList.add("13426036632");
        List<ExcelDoctorPO> excelDoctorList = reDoctorMapper.selectDocInfo(docPhoneList);
        System.out.println(excelDoctorList);
    }

    @Test
    public void page(){
        QueryWrapper<MedicationRecomVO> entityWrapper = new QueryWrapper<>();
        MedicationRecomVO medicationRecomVO = new MedicationRecomVO();
        PageParamsVO pageParamsVO = new PageParamsVO();
        pageParamsVO.setOrderByField("createdAt");
        pageParamsVO.setOrderBy("desc");
        medicationRecomVO.setDoctorPhone("15136255913");
        entityWrapper.eq( "d.phone",  medicationRecomVO.getDoctorPhone());
        Page<MedicationRecomVO> page = this.recomAuditLogMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        System.out.println(page);
    }

    @Test
    public void Wrapper(){
        PageParamsVO pageParamsVO = new PageParamsVO();
        pageParamsVO.setPageNo(1);
        pageParamsVO.setPageSize(2);
        QueryWrapper<FeedbackVO> ew = new QueryWrapper<>();
        ew.eq("id", 21);
        Page<FeedbackVO> byCondition = feedbackManagerMapper.findByCondition(pageParamsVO.getPage(), ew);
        System.out.println(byCondition);
    }

    @Test
    public void big(){
        LocalDate thisMonthFirstDayDate = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()).minusMonths(1);
        String thisMonthFirstDay = thisMonthFirstDayDate.toString();
        String thisMonth = DateUtils.parseLocalDateToStringByFormat(thisMonthFirstDayDate, DateUtils.YEAR_MONTH_FORMAT);
        LocalDate nextMonthFirstDayDate = thisMonthFirstDayDate.plusMonths(1);
        String nextMonthFirstDay = nextMonthFirstDayDate.toString();
        String nextMonth = DateUtils.parseLocalDateToStringByFormat(nextMonthFirstDayDate, DateUtils.YEAR_MONTH_FORMAT);
        List<SalesExcelExport> notChangeBussinessList = employeeSalesMapper.selectNotChangeBussinessSalesExport(thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth, 1);
        List<SalesExcelExport> salesExcelExports = employeeSalesMapper.selectChangeBussinessSalesExport(thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth, 1);
        List<SalesExcelExport> salesExcelExports1 = employeeSalesMapper.selectChangeBussinessTiledSalesExport(thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth, 1);
        System.out.println(notChangeBussinessList);
    }

    @Test
    public void wrappers(){
        QueryWrapper<Doctor> queryWrapper = new QueryWrapper<>();
        String encrypt = DataDesensitizationUtils.encrypt("15136255913", encryptKey);
        queryWrapper.eq("encrypt_mobile", encrypt);
        Doctor doctor = doctorMapper.selectOne(queryWrapper);
        System.out.println(doctor);

    }


}