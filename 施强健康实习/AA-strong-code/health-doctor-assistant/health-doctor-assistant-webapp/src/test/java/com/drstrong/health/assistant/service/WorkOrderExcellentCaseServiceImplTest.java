//package com.drstrong.health.assistant.service;
//
//import cn.hutool.core.util.StrUtil;
//import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
//import com.alibaba.excel.EasyExcel;
//import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
//import com.drstrong.health.assistant.model.response.excellentCase.CheckExcellentCaseUploadVO;
//import com.drstrong.health.assistant.service.impl.WorkOrderExcellentCaseServiceImpl;
//import com.drstrong.health.common.model.Result;
//import com.drstrong.health.user.api.DaDoctorAssistantFacade;
//import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.MockitoJUnitRunner;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.ByteArrayInputStream;
//import java.io.InputStream;
//import java.util.ArrayList;
//import java.util.List;
//
//@RunWith(MockitoJUnitRunner.class)
//public class WorkOrderExcellentCaseServiceImplTest {
//
//    @InjectMocks
//    private WorkOrderExcellentCaseServiceImpl workOrderExcellentCaseService;
//
//    @Mock
//    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;
//
//    @Mock
//    private DaDoctorAssistantFacade daDoctorAssistantFacade;
//
//    private List<WorkOrderInfoResp> workOrderInfoRespList = new ArrayList<>();
//    private List<DaDoctorAssistantVO> daDoctorAssistantVOList = new ArrayList<>();
//
//    @Before
//    public void setUp() {
//        WorkOrderInfoResp workOrderInfoResp = new WorkOrderInfoResp();
//        workOrderInfoResp.setId(1L);
//        workOrderInfoResp.setTitle("工单标题");
//        workOrderInfoRespList.add(workOrderInfoResp);
//
//        DaDoctorAssistantVO daDoctorAssistantVO = new DaDoctorAssistantVO();
//        daDoctorAssistantVO.setId(1L);
//        daDoctorAssistantVO.setRealName("真实姓名");
//        daDoctorAssistantVOList.add(daDoctorAssistantVO);
//    }
//
//    @Test
//    public void testCheckCaseAndGetInfo_Success() throws Exception {
//        String sheetName = "Sheet1";
//        String[] headers = {"工单ID", "背景", "内容", "结果", "价值", "健管ERP"};
//        String[][] data = {{1L, "背景1", "内容1", "结果1", "价值1", "健管ERP1"}};
//        byte[][] content = new byte[data.length][];
//        for (int i = 0; i < data.length; i++) {
//            String line = StrUtil.join(",", data[i]);
//            content[i] = line.getBytes();
//        }
//        InputStream inputStream = new ByteArrayInputStream(EasyExcel.write(content, sheetName, headers).oriByte());
//        Mockito.when(workOrderCenterFeignPlus.getWorkOrderInfoById(Mockito.anyLong()))
//                .thenReturn(Result.success(workOrderInfoRespList.get(0)));
//        Mockito.when(daDoctorAssistantFacade.info(Mockito.anyLong()))
//                .thenReturn(Result.success(daDoctorAssistantVOList.get(0)));
//
//        MultipartFile file = new FakeMultipartFile(sheetName, "test.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", inputStream);
//
//        CheckExcellentCaseUploadVO result = workOrderExcellentCaseService.checkCaseAndGetInfo(file, new ArrayList<>(), workOrderInfoRespList, daDoctorAssistantVOList);
//
//        Assert.assertNotNull(result);
//        Assert.assertTrue(result.isSuccess());
//        Assert.assertEquals(CheckExcellentCaseUploadVO.DEFAULT_CHECK_SUCCESS_CONTENT, result.getMsgContent());
//    }
//
//    @Test
//    public void testCheckCaseAndGetInfo_Fail_DueToEmptyFile() throws Exception {
//        InputStream emptyInputStream = new ByteArrayInputStream(new byte[0]);
//        MultipartFile emptyFile = new FakeMultipartFile("Sheet1", "empty.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", emptyInputStream);
//
//        CheckExcellentCaseUploadVO result = workOrderExcellentCaseService.checkCaseAndGetInfo(emptyFile, new ArrayList<>(), workOrderInfoRespList, daDoctorAssistantVOList);
//
//        Assert.assertNotNull(result);
//        Assert.assertFalse(result.isSuccess());
//        Assert.assertEquals("至少上传1条数据", result.getMsgContent());
//    }
//
//    @Test
//    public void testCheckCaseAndGetInfo_Fail_DueToLargeFile() throws Exception {
//        // Assuming that the limit is 1000, we create a file with 1001 entries to test the boundary condition.
//        String sheetName = "Sheet1";
//        String[] headers = {"工单ID", "背景", "内容", "结果", "价值", "健管ERP"};
//        String[][] data = new String[1001][];
//        for (int i = 0; i < 1001; i++) {
//            data[i] = new String[]{String.valueOf(i), "背景", "内容", "结果", "价值", "健管ERP"};
//        }
//        byte[][] content = new byte[data.length][];
//        for (int i = 0; i < data.length; i++) {
//            String line = StrUtil.join(",", data[i]);
//            content[i] = line.getBytes();
//        }
//        InputStream inputStream = new ByteArrayInputStream(EasyExcel.write(content, sheetName, headers).oriByte());
//        MultipartFile largeFile = new FakeMultipartFile(sheetName, "large.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", inputStream);
//
//        CheckExcellentCaseUploadVO result = workOrderExcellentCaseService.checkCaseAndGetInfo(largeFile, new ArrayList<>(), workOrderInfoRespList, daDoctorAssistantVOList);
//
//        Assert.assertNotNull(result);
//        Assert.assertFalse(result.isSuccess());
//        Assert.assertEquals("最多只能上传1000条数据", result.getMsgContent());
//    }
//
//}
