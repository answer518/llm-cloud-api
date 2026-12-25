package com.nabob.mapper;

import com.nabob.entity.AccountFileDO;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
    void insertFileBatch(@Param("newAccountFileDOList") List <AccountFileDO> accountFileDOList);

    /**
     * 获取回收站下的文件列表
     * @param accountId
     * @return
     */
    List<AccountFileDO> selectRecycleFiles(@Param("accountId") Long accountId, @Param("fileIdList") List<Long> fileIdList);
    /**
     * 获取回收站下的文件列表
     * @param parentId 父文件ID
     * @return
     */ 
    List<AccountFileDO> selectRecycleChildFiles(@Param("parentId") Long parentId, @Param("accountId") Long accountId);
    /**
     * 彻底删除回收站下的文件
     * @param recycleFilsIds
     */
    void deleteRecycleFiles(@Param("recycleFileIds") List<Long> recycleFileIds);

    /**
     * 更新回收站下的文件名
     * @param id
     * @param fileName
     * @return
     */
    int updateRecycleFileNameById(@Param("id") Long id, @Param("fileName") String fileName);

    /**
     * 批量还原文件到回收站
     * @param allFileIds
     */
    void restoreFiles(@Param("allFileIds") List<Long> allFileIds);
}
