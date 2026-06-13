package com.drstrong.health.assistant.util;

import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Slf4j
public class EasyExcelUtils {

    /**
     * 读取Excel的内容 根据传入的Excel文件和内容对象类型 将其转化为传入的对象列表输出
     *
     * @param file          要读取的Excel文件
     * @param clazz         目标对象的Class类型
     * @param <T>           泛型类型
     * @return              返回一个装有读取结果的对象列表
     */
    public static <T> List<T> readExcel(MultipartFile file, Class<T> clazz) {
        List<T> resultList;
        try {
            resultList = EasyExcel.read(file.getInputStream()).head(clazz).sheet().doReadSync();
        } catch (Exception e) {
            log.error("Error reading Excel file 请按模板填写", e);
            throw new BusinessException("读取文件内容出错");
        }

        return resultList;
    }

    public static Set<String> readHeader(MultipartFile file) {
        // 读取第一行的数据
        try {
            List<Map<String, String>> header = EasyExcel.read(file.getInputStream()).headRowNumber(0).sheet().doReadSync();
            if (header.isEmpty()) {
                throw new BusinessException("缺少字段");
            }
            return new HashSet<>(header.get(0).values());
        } catch (Exception e) {
            log.error("Error reading Excel file 读取文件内容失败", e);
            throw new BusinessException("读取文件内容失败");
        }
    }
}
