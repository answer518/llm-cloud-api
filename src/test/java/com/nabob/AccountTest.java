package com.nabob;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import com.nabob.controller.req.AccountLoginReq;
import com.nabob.controller.req.AccountRegisterReq;
import com.nabob.controller.req.FolderCreatReq;
import com.nabob.dto.AccountDTO;
import com.nabob.service.AccountFileService;
import com.nabob.service.AccountService;
import com.nabob.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Slf4j
public class AccountTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountFileService accountFileService;

    /**
     * 注册方法
     */
    @Test
    public void testRegister(){
        AccountRegisterReq req = AccountRegisterReq.builder().username("guotingjie")
                .password("123456")
                .phone("13671336317")
                .avatarUrl("https://xdclass.net/avatar.png")
                .build();
        accountService.register(req);
    }

    /**
     * 测试登录方法
     */
    @Test
    public void testLogin(){
        AccountLoginReq build = AccountLoginReq.builder().phone("13671336317").password("123456").build();

        AccountDTO login = accountService.login(build);
        String token = JwtUtil.geneLoginJWT(login);
        log.info("token:{}",token);
    }

    /**
     * 测试详情
     */
    @Test
    public void testDetail(){
        AccountDTO detail = accountService.queryDetail(2134942603605561346l);
        log.info("detail:{}",detail);
    }

}
