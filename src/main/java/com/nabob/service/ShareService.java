package com.nabob.service;

import java.util.List;
import com.nabob.controller.req.ShareCancelReq;
import com.nabob.controller.req.ShareCheckReq;
import com.nabob.controller.req.ShareCreateReq;
import com.nabob.controller.req.ShareFileQueryReq;
import com.nabob.dto.AccountFileDTO;
import com.nabob.dto.ShareDTO;
import com.nabob.dto.ShareDetailDTO;
import com.nabob.dto.ShareSimpleDTO;

public interface ShareService {

    List<ShareDTO> listShare();

    ShareDTO createShare(ShareCreateReq req);

    void cancelShare(ShareCancelReq req);

    String checkShareCode(ShareCheckReq req);

    ShareDetailDTO detail(Long shareId);

    ShareSimpleDTO simpleDetail(Long shareId);

    List<AccountFileDTO> listShareFile(ShareFileQueryReq req);

}
