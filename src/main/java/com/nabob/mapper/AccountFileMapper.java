package com.nabob.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nabob.entity.AccountFileDO;

public interface AccountFileMapper extends BaseMapper<AccountFileDO> {
    /**
     * 批量插入文件
     * @param accountFileDOList
     */
    void insertFileBatch(@Param("newAccountFileDOList") List<AccountFileDO> accountFileDOList);
}
