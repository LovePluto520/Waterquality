package com.ocean.waterquality.controller;

import com.ocean.waterquality.entity.WaterQuality;
import com.ocean.waterquality.mapper.WaterQualityMapper;
import com.ocean.waterquality.utils.ResponseUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/water-quality")
public class WaterQualityController {

    @Autowired
    private WaterQualityMapper waterQualityMapper;

    @PostMapping("/list")
    public Map<String, Object> list(@RequestBody Map<String, Object> request) {
        String seaArea = (String) request.getOrDefault("seaArea", "");
        String province = (String) request.getOrDefault("province", "");
        String year = (String) request.getOrDefault("year", "");
        int pageNum = request.get("pageNum") != null ? (Integer) request.get("pageNum") : 1;
        int pageSize = request.get("pageSize") != null ? (Integer) request.get("pageSize") : 50;
        
        int offset = (pageNum - 1) * pageSize;
        
        List<WaterQuality> data = waterQualityMapper.selectByConditionWithPaging(seaArea, province, year, offset, pageSize);
        int total = waterQualityMapper.countByCondition(seaArea, province, year);
        
        Map<String, Object> responseData = new java.util.HashMap<>();
        responseData.put("list", data);
        responseData.put("total", total);
        
        return ResponseUtils.success(responseData);
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody WaterQuality waterQuality) {
        int result = waterQualityMapper.insert(waterQuality);
        if (result > 0) {
            return ResponseUtils.success("添加成功");
        } else {
            return ResponseUtils.error("添加失败");
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody WaterQuality waterQuality) {
        int result = waterQualityMapper.update(waterQuality);
        if (result > 0) {
            return ResponseUtils.success("更新成功");
        } else {
            return ResponseUtils.error("更新失败");
        }
    }

    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody Map<String, Long> request) {
        Long id = request.get("id");
        int result = waterQualityMapper.delete(id);
        if (result > 0) {
            return ResponseUtils.success("删除成功");
        } else {
            return ResponseUtils.error("删除失败");
        }
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> get(@PathVariable Long id) {
        WaterQuality waterQuality = waterQualityMapper.selectById(id);
        if (waterQuality != null) {
            return ResponseUtils.success(waterQuality);
        } else {
            return ResponseUtils.error("数据不存在");
        }
    }

    @GetMapping("/options/sea-areas")
    public Map<String, Object> getSeaAreas() {
        var seaAreas = waterQualityMapper.selectDistinctSeaAreas();
        return ResponseUtils.success(seaAreas);
    }

    @GetMapping("/options/provinces")
    public Map<String, Object> getProvinces(@RequestParam(required = false) String seaArea) {
        var provinces = waterQualityMapper.selectDistinctProvincesBySeaArea(seaArea);
        return ResponseUtils.success(provinces);
    }

    @GetMapping("/options/cities")
    public Map<String, Object> getCities() {
        var cities = waterQualityMapper.selectDistinctCities();
        return ResponseUtils.success(cities);
    }

    @GetMapping("/options/station-codes")
    public Map<String, Object> getStationCodes() {
        var stationCodes = waterQualityMapper.selectDistinctStationCodes();
        return ResponseUtils.success(stationCodes);
    }
}
