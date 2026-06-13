package com.drstrong.health.third.party.tccc;

import com.drstrong.health.third.party.tccc.constant.StringConstant;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@SpringBootTest
@RunWith(SpringRunner.class)
public class TcccUserSeatServiceImplTest {

    @Test
   public void TestDeleteUserSeatData(){

        System.out.println(String.format(StringConstant.STR_BD_USER_SEAT_EMAIL, "12033456"));
   }
}
