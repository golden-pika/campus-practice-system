package com.hnkj.campuspracticesystem.controller;

import com.hnkj.campuspracticesystem.entity.Enterprise;
import com.hnkj.campuspracticesystem.service.EnterpriseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/enterprise")
public class EnterpriseController {

    @Autowired
    private EnterpriseService enterpriseService;

    @GetMapping("/info/{id}")
    public Map<String, Object> getEnterpriseInfo(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Enterprise enterprise = enterpriseService.getEnterpriseById(id);
            if (enterprise != null) {
                result.put("code", 200);
                result.put("data", enterprise);
            } else {
                result.put("code", 404);
                result.put("msg", "企业信息不存在");
            }
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "获取企业信息失败：" + e.getMessage());
        }
        
        return result;
    }
    
    @PutMapping("/update/{id}")
    public Map<String, Object> updateEnterprise(@PathVariable Long id, @RequestBody Enterprise enterprise) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 检查企业是否存在
            Enterprise existingEnterprise = enterpriseService.getEnterpriseById(id);
            if (existingEnterprise == null) {
                result.put("code", 404);
                result.put("msg", "企业信息不存在");
                return result;
            }
            
            // 更新企业信息
            enterprise.setId(id);
            enterpriseService.updateById(enterprise);
            
            result.put("code", 200);
            result.put("msg", "企业信息更新成功");
            result.put("data", enterprise);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "更新企业信息失败：" + e.getMessage());
        }
        
        return result;
    }
}
