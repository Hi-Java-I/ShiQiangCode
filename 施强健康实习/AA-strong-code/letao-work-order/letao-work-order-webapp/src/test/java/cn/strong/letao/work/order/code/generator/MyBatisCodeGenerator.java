//package cn.strong.letao.work.order.code.generator;
//
//
//import com.baomidou.mybatisplus.annotation.DbType;
//import com.baomidou.mybatisplus.generator.config.PackageConfig;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//
//
//public class MyBatisCodeGenerator extends AbstractMyBatisCodeGenerator {
//
//    @BeforeEach
//    public void before() {
//        super.init();
//    }
//
//    protected void initDataSourceConfig() {
//        dataSourceConfig.setDbType(DbType.MYSQL);
//        dataSourceConfig.setDriverName("com.mysql.cj.jdbc.Driver");
//        //TODO 替换为对应的数据库连接地址
//        dataSourceConfig.setUrl("jdbc:mysql://192.168.21.80:3306/letao_work_order?useSSL=false");
//        dataSourceConfig.setUsername("leke");
//        dataSourceConfig.setPassword("leke@@@");
//    }
//
//    @Test
//    @DisplayName("生成模块1的表代码")
//    public void generateModule1Tables() {
//        //TODO 替换为真实的表名
////        String[] tables = {"workorder_info", "work_order_dept","workorder_process"};
////        String[] tables = {"workorder_info_change_record"};
////        String[] tables = {"ads_letao_work_order_day_week_month_stat", "ads_letao_work_order_duration_day_week_month_stat"};
////        String[] tables = {"workorder_event_retry_record"};
//        String[] tables = {"task_type_config"};
//        PackageConfig pc = new PackageConfig();
//        pc.setParent("cn.strong.letao.work.task");
//
//        //TODO 替换 <Module2> 为真实的模块名
////        pc.setController("controller");
//        pc.setEntity("model.dto");
//        pc.setService("dao");
//        pc.setServiceImpl("dao.impl");
//        pc.setMapper("dao.mapper");
//        //TODO 替换为真实的表前缀
//        String[] tablePrefix = {"ads_letao_"};
//
//        generate(pc, tablePrefix, tables);
//    }
//
//    @Test
//    @DisplayName("生成模块1的表代码")
//    public void generateModule2Tables() {
//        //TODO 替换为真实的表名
//        String[] tables = {"prefix_table3", "prefix_table4"};
//        PackageConfig pc = new PackageConfig();
//        pc.setParent("cn.strong.letao.work.order");
//
//        //TODO 替换 <Module2> 为真实的模块名
//        pc.setController("controller");
//        pc.setEntity("<Module2>.model");
//        pc.setService("<Module2>.service");
//        pc.setServiceImpl("<Module2>.service.impl");
//        pc.setMapper("<Module2>.dao.mybatis");
//        //TODO 替换为真实的表前缀
//        String[] tablePrefix = {"prefix_"};
//
//        generate(pc, tablePrefix, tables);
//    }
//
//
//}
