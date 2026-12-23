package com.nabob.mapper;

import com.nabob.entity.AccountFileDO;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 * 用户文件表 Mapper 接口
 * </p>
 *
 * @author guotingjie
 * @since 2026-12-23
 */
public interface AccountFileMapper extends BaseMapper<AccountFileDO> {
    /**
     * 批量插入文件
     * @param accountFileDOList
     */
    void insertFileBatch(@Param("newAccountFileDOList") List<AccountFileDO> accountFileDOList);
}
