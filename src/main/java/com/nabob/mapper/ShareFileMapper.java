package com.nabob.mapper;

import com.nabob.entity.ShareFileDO;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 文件分享表 Mapper 接口
 * </p>
 *
 * @author guotingjie
 * @since 2026-12-23
 */
public interface ShareFileMapper extends BaseMapper<ShareFileDO> {

    void insertBatch(@Param("shareFileDOList") List<ShareFileDO> shareFileDOList);

}
