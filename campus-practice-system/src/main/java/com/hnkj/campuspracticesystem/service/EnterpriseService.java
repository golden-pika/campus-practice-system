package com.hnkj.campuspracticesystem.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hnkj.campuspracticesystem.entity.Enterprise;

public interface EnterpriseService extends IService<Enterprise> {
    Enterprise getEnterpriseById(Long id);
}
