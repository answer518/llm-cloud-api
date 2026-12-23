package com.nabob.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 用户分享表
 * </p>
 *
 * @author guotingjie
 * @since 2026-12-23
 */
@Getter
@Setter
@Schema(name = "ShareDetailDTO", description = "用户分享详情对象 ")
public class ShareDetailDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分享id")
    private Long id;

    @Schema(description = "分享名称")
    private String shareName;

    @Schema(description = "分享类型（no_code没有提取码 ,need_code有提取码）")
    private String shareType;

    @Schema(description = "分享类型（0 永久有效；1: 7天有效；2: 30天有效）")
    private Integer shareDayType;

    @Schema(description = "分享有效天数（永久有效为0）")
    private Integer shareDay;

    @Schema(description = "分享结束时间")
    private Date shareEndTime;

    @Schema(description = "分享链接地址")
    private String shareUrl;

    @Schema(description = "分享创建人")
    private ShareAccountDTO shareAccountDTO;

    @Schema(description = "分享文件列表")
    private List<AccountFileDTO> accountFileDTOList;
}
