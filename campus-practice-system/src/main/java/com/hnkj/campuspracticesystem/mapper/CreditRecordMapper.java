package com.hnkj.campuspracticesystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hnkj.campuspracticesystem.entity.CreditRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学分记录表Mapper接口
 */
@Mapper
public interface CreditRecordMapper extends BaseMapper<CreditRecord> {
}
