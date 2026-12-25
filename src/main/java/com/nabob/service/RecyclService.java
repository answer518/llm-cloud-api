 package com.nabob.service;

import java.util.List;

import com.nabob.controller.req.RecycleDelReq;
import com.nabob.controller.req.RecycleRestoreReq;
import com.nabob.dto.AccountFileDTO;

public interface RecyclService {

    List<AccountFileDTO> listCycleFiles(Long accountId);

    void deleteCycleFiles(RecycleDelReq req);

    void restoreFiles(RecycleRestoreReq req);

}
