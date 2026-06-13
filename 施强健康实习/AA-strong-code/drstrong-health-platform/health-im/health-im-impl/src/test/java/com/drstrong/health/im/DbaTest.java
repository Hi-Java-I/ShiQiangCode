package com.drstrong.health.im;

import com.drstrong.health.im.controller.InitController;
import com.drstrong.health.im.service.mongo.IChatRecordMongoService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@SpringBootTest
class DbaTest {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private MongoTemplate mongoTemplate;

    /*@Autowired
    @Qualifier("secondMongoTemplate")
    private MongoTemplate secondMongoTemplate;*/

    @Autowired
    private InitController controller;

    @Autowired
    private ImGroupMongoService mongoService;

    @Autowired
    private IChatRecordMongoService chatRecordMongoService;

    @Test
    public void testBatchGet() {

        putHashKey(2);
        putHashKey(3);
        putHashKey(4);

        List<String> redisKeys = new ArrayList<>();
        redisKeys.add("key" + 2);
        redisKeys.add("key" + 3);
        redisKeys.add("key" + 4);
        redisKeys.add("key" + 5);
        redisKeys.add("key" + 6);

        List<Object> results = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            for (String redisKey : redisKeys) {
                connection.hMGet(redisKey.getBytes(), "consultId".getBytes(), "consultStatus".getBytes());
            }
            return null;
        });
        for (int i = 0; i < 5; i++) {
            List<Object> list = (List<Object>) results.get(i);

            String consultId = list.get(0) == null ? null : list.get(0).toString();
            System.out.println("第" + i + "个consultId = " + consultId);
            String consultStatus = list.get(1) == null ? null : list.get(1).toString();
            System.out.println("第" + i + "consultStatus = " + consultStatus);
        }

        System.out.println(results);

        /*List<Object> results2 = redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            for (String redisKey : redisKeys) {
                redisTemplate.opsForHash().entries(redisKey);
            }
            return null;
        });
        System.out.println(results2);*/
    }

    private void putHashKey(int i) {
        String key = "key" + i;
        Map<String, Object> map = new HashMap<>();
        map.put("consultId", i);
        map.put("consultStatus", i * 2);
        map.put("consultType", i * 3);
        map.put("consultPrice", i);
        map.put("creatorType", i);
        redisTemplate.opsForHash().putAll(key, map);
        redisTemplate.expire(key, 20, TimeUnit.SECONDS);
    }

    @Test
    public void batchInitGroup() {
        controller.batchInitGroup();
    }


    /*@Autowired
    private RateLimiterUtils lockUtil;

    @Test
    public void rateLimiter() {
        ExecutorService service = Executors.newFixedThreadPool(20);
        for (int i = 0; i < 20; i++) {
            service.submit(()->{
                try{
                    lockUtil.acquire("test");
                    System.out.println("线程"+Thread.currentThread().getId()+"进入数据区："+System.currentTimeMillis());
                }catch (Exception e){
                    e.printStackTrace();
                }
            });
        }

    }

    @Test
    public void pushChatRecordTest() {
        controller.pushChatRecordTest(6028017L);
    }*/

    /*@Test
    public void batchInitChatRecord() {
        controller.batchInitChatRecord();
    }

    @Test
    public void userRegisterByPhone() {
        controller.userRegisterByPhone("15893185563", "patient");
    }


    @Test
    public void testMybatis() {


        TestMybatis mybatis = new TestMybatis();
        mybatis.setDeptName("测试2");
        mybatis.setCreatedBy(0L);
        mybatis.setTopTime(CommonConstant.DEFAULT_DATE);
        //mybatis.setChangedAt(System.currentTimeMillis());
        mybatis.setChangedBy(0L);
        boolean save = service.save(mybatis);
        System.out.println(save);
        System.out.println(mybatis);


        TestMybatis result = service.getById(21);
        TestMybatis result2 = service.getOne(Wrappers.<TestMybatis>lambdaQuery().eq(TestMybatis::getId, 21L));
        System.out.println("==================================================");
        System.out.println(result);

        // boolean remove = service.remove(Wrappers.<TestMybatis>lambdaQuery().eq(TestMybatis::getId, 2));
        //System.out.println(remove);
    }


    @Test
    public void testRedis() {
        redisTemplate.opsForValue().set("xsh", "很6");
        String xsh = redisTemplate.opsForValue().get("xsh");
        System.out.println(xsh);

        redisTemplate.opsForHash().put("xs", "name", "xiaohuang");
        System.out.println(redisTemplate.opsForHash().get("xs", "name"));
        BoundHashOperations<String, Object, Object> xs = redisTemplate.boundHashOps("xs");
        Map<Object, Object> entries = xs.entries();
        System.out.println(entries);

        redisTemplate.delete("xsh");
        redisTemplate.delete("xs");
    }

    @Test
    public void testMongo() {
        Student student = new Student();
        student.setName("xiaoming");
        student.setSex("male");
        student.setHeight(176L);
        student.setAge(18);
        Student save = mongoTemplate.save(student);
        System.out.println("保存结果：" + save);
        Criteria criteria = Criteria.where("name").is("xiaoming");
        Query query = new Query();
        query.addCriteria(criteria);
        query.limit(10);
        Student one = mongoTemplate.findOne(query, Student.class);
        System.out.println("query result: " + one);
        // throw new Exception("21");
        // mongoTemplate.remove(query, Student.class);
    }

    @Test
    public void testMongoTime() {
        List<Student> list = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Student student = new Student();
            student.setName("xiaoming" + i);
            student.setSex("male" + i);
            student.setHeight(176L);
            student.setAge(18 + i);
            student.setContent("一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字" +
                    "一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一" +
                    "百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一" +
                    "百个字一百个字一百个字一百个字一百个字一百个字一百个字" + "一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字" +
                    "一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一" +
                    "百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一" +
                    "百个字一百个字一百个字一百个字一百个字一百个字一百个字" + "一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字" +
                    "一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一" +
                    "百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一百个字一" +
                    "百个字一百个字一百个字一百个字一百个字一百个字一百个字");
            list.add(student);
        }

        mongoTemplate.save(list.get(0), "student");
        mongoTemplate.save(list.get(1), "student");
        mongoTemplate.save(list.get(2), "student");

        System.out.println("=================");

        long begin2 = System.currentTimeMillis();
        mongoTemplate.insert(list, "student");
        System.out.println("批量" + list.size() + "次花费时间：" + (System.currentTimeMillis() - begin2));


        long begin3 = System.currentTimeMillis();
        for (Student student : list) {
            mongoTemplate.save(student, "student");
        }
        System.out.println("单独一千次花费时间：" + (System.currentTimeMillis() - begin3));


    }

    @Test
    public void testMongoService() {

        GroupMember member1 = new GroupMember().setUserId(88L).setUsername("二爷");
        GroupMember member2 = new GroupMember().setUserId(88L).setUsername("三爷");
        ImGroup info = new ImGroup();
        info.setGroupId("1").setGroupName("这个群聊有点意思").setCreateTime(new Date())
                .setOwner(201L).setGroupMembers(Arrays.asList(member1, member2));

        mongoService.saveGroupInfo(info);

        Criteria criteria1 = Criteria.where("emId").is(888L);
        Criteria criteria = Criteria.where("groupMembers").elemMatch(criteria1);
        Query query = new Query();
        query.addCriteria(criteria);
        query.limit(10);
        List<ImGroup> im_group = mongoTemplate.find(query, ImGroup.class, "im_group");
        System.out.println(im_group);

        mongoTemplate.remove(query, "im_group");
    }

    @Test
    public void testMongoFind() {
        String groupId = mongoService.getGroupIdByOwnerAndPatient(201L, 201L);
        System.out.println(groupId);
    }

    @Test
    public void testMongoPage() {
        Query query = Query.query(Criteria.where("to").is("159582712299521"));
        long count = mongoTemplate.count(query, "im_chat_record");
        System.out.println(count);
        Sort sort = Sort.by(Sort.Order.desc("msg_id"));
        Pageable pageable = PageRequest.of(1, 10, sort);
        query.with(pageable);
        // query.with(Sort.by(Sort.Order.desc("msg_id"))).skip((dto.getPage() - 1) * dto.getPageSize()).limit(dto.getPageSize()) ;
        List<ChatRecord> records = mongoTemplate.find(query, ChatRecord.class);
        System.out.println(records);
    }

    @Test
    public void testMongoPage2() {
        Criteria lte = Criteria.where("to").is("159582712299521").and("msgStatus").is(0)
                .and("msg_id").lte(919372029776365712L);
        Query query = Query.query(lte);
        System.out.println(query.toString());
        long count = mongoTemplate.count(query, "im_chat_record");
        System.out.println(count);


        Sort sort = Sort.by(Sort.Order.desc("msg_id"));
        Pageable pageable = PageRequest.of(2, 10, sort);
//        query.with(pageable);


        // query.with(Sort.by(Sort.Order.desc("msg_id"))).skip(0).limit(10) ;
        List<ChatRecord> records = mongoTemplate.find(query, ChatRecord.class);
        System.out.println(records);
    }

    @Test
    public void testMongoPage3() {
        Criteria lte = Criteria
                //.where("to").is("666").and("msgStatus").is(0)
                .where("msgId").lte(922L);
        //.and("msg_id").gte(922L);
        //.and("\"msg_id\"").is(922269L);
        //.and("'msg_id'").is(922269L);
        //Criteria lte = Criteria.where("to").is("159582712299521").and("msgStatus").is(0);
        //.and("chat_type").gte("groupchat");
        //Criteria lte = Criteria.where("\"msg_id\"").gte(929L);

        Query query = Query.query(lte);
        System.out.println(query.toString());
//        long count = mongoTemplate.count(query, "im_chat_record");
//        System.out.println(count);


        Sort sort = Sort.by(Sort.Order.desc("msg_id"));
        Pageable pageable = PageRequest.of(2, 10, sort);
//        query.with(pageable);


//        query.with(Sort.by(Sort.Order.desc("msg_id"))).skip(0).limit(10) ;
        List<ChatRecord> records = mongoTemplate.find(query, ChatRecord.class);
        System.out.println(records);
    }

    @Test
    public void testBatch() {
        //chatRecordMongoService.recommendInvalid(923359443909870596L);
        //controller.update();
        //controller.initGroup(null);

        //controller.testBatchRegisterTime();
        //controller.testBatchCreateGroup();
        //controller.destroyAllRest();
    }

    @Test
    public void resetTestData() {
        // 测试环境造数据
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(1001296L);
        doctorIds.add(1001246L);
        doctorIds.add(1001242L);
        doctorIds.add(1001246L);
        doctorIds.add(1001562L);
        doctorIds.add(1001030L);
        doctorIds.add(1001165L);
        doctorIds.add(1001070L);
        doctorIds.add(1001030L);
        doctorIds.add(1001030L);
        doctorIds.add(1001030L);
        doctorIds.add(1001169L);
        doctorIds.add(1001180L);
        doctorIds.add(1001219L);
        doctorIds.add(1001192L);
        doctorIds.add(1001203L);
        doctorIds.add(1001208L);
        doctorIds.add(1001214L);
        doctorIds.add(1001218L);
        doctorIds.add(1001237L);
        doctorIds.add(1001236L);

        List<Long> patientIds = new ArrayList<>();
        patientIds.add(100076516L);
        patientIds.add(100076489L);
        patientIds.add(100076483L);
        patientIds.add(100076487L);
        patientIds.add(100016490L);
        patientIds.add(100076551L);
        patientIds.add(1000090L);
        patientIds.add(1000155L);
        patientIds.add(1000153L);
        patientIds.add(1000091L);
        patientIds.add(1000741L);
        patientIds.add(1000598L);
        patientIds.add(100076470L);
        patientIds.add(1000840L);
        patientIds.add(100076440L);
        controller.doctorRegister(doctorIds, patientIds);
    }

    @Test
    //@Transactional(transactionManager = "transactionManager")
    public void testDoubleMongo() {
        // 1582073164940   5e4c854d913459783e812ca7
        ImGroup group = mongoTemplate.findOne(Query.query(Criteria.where("owner").is(789410L)), ImGroup.class);
        Query query = Query.query(Criteria.where("type").is(1));
        query.fields().include("type").include("content");
        Message message = secondMongoTemplate.findOne(query, Message.class, "m_message");
        System.out.println(group);
        System.out.println(message);
        System.out.println("===============");


    }

    @Test
    public void doctorRegister() {
        // 测试环境造数据
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(1001241L);

        controller.doctorRegister(doctorIds, null);
    }

    @Test
    public void batchRegister() {
        controller.batchRegister(1, 60);
    }

    @Test
    public void destroyAllUser() {
        controller.destroyAllRest();
    }

    @Test
    public void groupCreate() {
        controller.groupCreate();
    }

    @Test
    public void batchDestroyAllPre() {
        controller.batchDestroyAllPre();
    }

    @Test
    public void batchInitMsgTemplate() {
        controller.batchInitMsgTemplate();
    }

    @Test
    public void batchInitChatRecord() {
        controller.batchInitChatRecord();
    }

    @Test
    public void batchDestroyAll() {
        controller.batchDestroyAll();
    }

    @Test
    public void batchInitUcUsersPre() {
        controller.batchInitUcUsersPre();
    }

    @Test
    public void batchInitUcUserRoles() {
        controller.batchInitUcUserRoles();
    }

    @Test
    public void batchInitGroupPre() {
        controller.batchInitGroupPre();
    }

    @Test
    public void batchInitGroup() {
        controller.batchInitGroup();
    }

    @Test
    public void batchBlockSendPre() {
        controller.batchBlockSendPre();
    }

    @Test
    public void batchBlockSend() {
        controller.batchBlockSend();
    }

    @Test
    public void initDevData() {
        controller.initDevData();
    }*/

}


