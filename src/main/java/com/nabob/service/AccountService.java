package com.nabob.service;

import org.springframework.web.multipart.MultipartFile;

import com.nabob.controller.req.AccountLoginReq;
import com.nabob.controller.req.AccountRegisterReq;
import com.nabob.dto.AccountDTO;

public interface AccountService {

    void register(AccountRegisterReq req);

    String uploadAvatar(MultipartFile file);

    AccountDTO login(AccountLoginReq req);

    AccountDTO queryDetail(Long id);
}
