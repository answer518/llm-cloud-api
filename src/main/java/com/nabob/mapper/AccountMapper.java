package com.nabob.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nabob.entity.AccountDO;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AccountMapper extends BaseMapper<AccountDO> {

}
