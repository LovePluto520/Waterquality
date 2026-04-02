package com.ocean.waterquality.crawler;

import com.ocean.waterquality.entity.WaterQuality;
import com.ocean.waterquality.mapper.WaterQualityMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class WaterQualityCrawler {
    private static final Logger logger = LoggerFactory.getLogger(WaterQualityCrawler.class);
    
    @Autowired
    private WaterQualityMapper waterQualityMapper;
    
    public void crawlData() throws IOException {
        String url = "https://ep.nmemc.org.cn:8888/Water/";
        logger.info("开始爬取海洋水质监测数据，目标URL: {}", url);
        
        Document document = Jsoup.connect(url)
                .timeout(30000)  // 设置30秒超时
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                .get();
        
        Elements rows = document.select("table tbody tr");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        List<WaterQuality> dataList = new ArrayList<>();
        int count = 0;
        
        for (Element row : rows) {
            Elements cells = row.select("td");
            if (cells.size() >= 14) {
                try {
                    WaterQuality waterQuality = new WaterQuality();
                    waterQuality.setSeaArea(cells.get(0).text());
                    waterQuality.setProvince(cells.get(1).text());
                    waterQuality.setCity(cells.get(2).text());
                    waterQuality.setStationCode(cells.get(3).text());
                    
                    // 处理数值类型，添加错误处理
                    waterQuality.setLongitude(parseDouble(cells.get(4).text()));
                    waterQuality.setLatitude(parseDouble(cells.get(5).text()));
                    
                    String monitorTimeStr = cells.get(6).text();
                    try {
                        LocalDate monitorTime = LocalDate.parse(monitorTimeStr + "-01", formatter);
                        waterQuality.setMonitorTime(monitorTime.atStartOfDay());
                    } catch (Exception e) {
                        logger.error("日期解析错误: {}", monitorTimeStr, e);
                        continue;
                    }
                    
                    // 处理数值类型，添加错误处理
                    waterQuality.setPh(parseDouble(cells.get(7).text()));
                    waterQuality.setDissolvedOxygen(parseDouble(cells.get(8).text()));
                    waterQuality.setChemicalOxygenDemand(parseDouble(cells.get(9).text()));
                    waterQuality.setInorganicNitrogen(parseDouble(cells.get(10).text()));
                    waterQuality.setActivePhosphate(parseDouble(cells.get(11).text()));
                    waterQuality.setPetroleum(parseDouble(cells.get(12).text()));
                    
                    waterQuality.setWaterQualityCategory(cells.get(13).text());
                    
                    dataList.add(waterQuality);
                    count++;
                    
                    // 每100条数据批量保存一次
                    if (dataList.size() >= 100) {
                        for (WaterQuality item : dataList) {
                            waterQualityMapper.insert(item);
                        }
                        logger.info("已保存 {} 条数据", count);
                        dataList.clear();
                    }
                } catch (Exception e) {
                    logger.error("处理数据行时出错: {}", row.text(), e);
                    continue;
                }
            }
        }
        
        // 保存剩余数据
        if (!dataList.isEmpty()) {
            for (WaterQuality item : dataList) {
                waterQualityMapper.insert(item);
            }
            logger.info("已保存剩余 {} 条数据", dataList.size());
        }
        
        logger.info("数据爬取完成，共处理 {} 条数据", count);
    }
    
    private Double parseDouble(String value) {
        if (value == null || value.isEmpty() || "未检出".equals(value)) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            logger.error("数值解析错误: {}", value, e);
            return null;
        }
    }
}