package com.nabob.service;

import java.util.List;

import com.nabob.controller.req.ShareCancelReq;
import com.nabob.controller.req.ShareCreateReq;
import com.nabob.dto.ShareDTO;

public interface ShareService {

    List<ShareDTO> listShare();

    ShareDTO createShare(ShareCreateReq req);

    void cancelShare(ShareCancelReq req);

}
