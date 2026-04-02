package com.ocean.waterquality.controller;

import com.ocean.waterquality.entity.WaterQuality;
import com.ocean.waterquality.mapper.WaterQualityMapper;
import com.ocean.waterquality.utils.ResponseUtils;
import com.alibaba.excel.EasyExcel;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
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

    @PostMapping("/export")
    public void export(@RequestBody Map<String, Object> request, HttpServletResponse response) throws IOException {
        String seaArea = (String) request.getOrDefault("seaArea", "");
        String province = (String) request.getOrDefault("province", "");
        String year = (String) request.getOrDefault("year", "");
        String format = (String) request.getOrDefault("format", "excel");
        String mode = (String) request.getOrDefault("mode", "all");
        
        // 查询数据
        List<WaterQuality> data;
        if ("current".equals(mode)) {
            // 当前页模式，使用默认分页参数
            int offset = 0;
            int pageSize = 50;
            data = waterQualityMapper.selectByConditionWithPaging(seaArea, province, year, offset, pageSize);
        } else {
            // 全部结果模式，查询所有数据
            data = waterQualityMapper.selectByCondition(seaArea, province, year);
        }
        
        // 设置响应头
        response.setContentType("application/octet-stream");
        response.setCharacterEncoding("UTF-8");
        
        // 根据格式生成文件
        if ("excel".equals(format)) {
            String fileName = URLEncoder.encode("水质监测数据.xlsx", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), WaterQuality.class).sheet("水质数据").doWrite(data);
        } else if ("csv".equals(format)) {
            String fileName = URLEncoder.encode("水质监测数据.csv", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".csv");
            // 使用 CSV 格式输出
            try (OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8)) {
                // 写入 CSV 表头
                writer.write("海区,省份,城市,点位编码,实测经度,实测纬度,监测时间,pH,溶解氧,化学需氧量,无机氮,活性磷酸盐,石油类,水质类别\n");
                // 写入数据
                for (WaterQuality item : data) {
                    writer.write(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s\n",
                            item.getSeaArea(),
                            item.getProvince(),
                            item.getCity(),
                            item.getStationCode(),
                            item.getLongitude(),
                            item.getLatitude(),
                            item.getMonitorTime(),
                            item.getPh(),
                            item.getDissolvedOxygen(),
                            item.getChemicalOxygenDemand(),
                            item.getInorganicNitrogen(),
                            item.getActivePhosphate(),
                            item.getPetroleum(),
                            item.getWaterQualityCategory()));
                }
            }
        } else if ("json".equals(format)) {
            String fileName = URLEncoder.encode("水质监测数据.json", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".json");
            // 使用 JSON 格式输出
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.writeValue(response.getOutputStream(), data);
        }
    }
}
