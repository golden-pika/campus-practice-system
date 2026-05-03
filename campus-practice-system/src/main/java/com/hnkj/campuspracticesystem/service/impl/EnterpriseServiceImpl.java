package com.hnkj.campuspracticesystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnkj.campuspracticesystem.entity.Enterprise;
import com.hnkj.campuspracticesystem.mapper.EnterpriseMapper;
import com.hnkj.campuspracticesystem.service.EnterpriseService;
import org.springframework.stereotype.Service;

@Service
public class EnterpriseServiceImpl extends ServiceImpl<EnterpriseMapper, Enterprise> implements EnterpriseService {

    @Override
    public Enterprise getEnterpriseById(Long id) {
        return getById(id);
    }
}
