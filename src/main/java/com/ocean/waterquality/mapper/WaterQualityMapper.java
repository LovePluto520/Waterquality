package com.ocean.waterquality.mapper;

import com.ocean.waterquality.entity.WaterQuality;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Result;

import java.util.List;

@Mapper
public interface WaterQualityMapper {
    @Insert("INSERT INTO water_quality (sea_area, province, city, station_code, longitude, latitude, monitor_time, ph, dissolved_oxygen, chemical_oxygen_demand, inorganic_nitrogen, active_phosphate, petroleum, water_quality_category) VALUES (#{seaArea}, #{province}, #{city}, #{stationCode}, #{longitude}, #{latitude}, #{monitorTime}, #{ph}, #{dissolvedOxygen}, #{chemicalOxygenDemand}, #{inorganicNitrogen}, #{activePhosphate}, #{petroleum}, #{waterQualityCategory})")
    int insert(WaterQuality waterQuality);
    
    @Update("UPDATE water_quality SET sea_area = #{seaArea}, province = #{province}, city = #{city}, station_code = #{stationCode}, longitude = #{longitude}, latitude = #{latitude}, monitor_time = #{monitorTime}, ph = #{ph}, dissolved_oxygen = #{dissolvedOxygen}, chemical_oxygen_demand = #{chemicalOxygenDemand}, inorganic_nitrogen = #{inorganicNitrogen}, active_phosphate = #{activePhosphate}, petroleum = #{petroleum}, water_quality_category = #{waterQualityCategory} WHERE id = #{id}")
    int update(WaterQuality waterQuality);
    
    @Delete("DELETE FROM water_quality WHERE id = #{id}")
    int delete(Long id);
    
    @Select("SELECT * FROM water_quality WHERE id = #{id}")
    @Results({
        @Result(column = "id", property = "id"),
        @Result(column = "sea_area", property = "seaArea"),
        @Result(column = "province", property = "province"),
        @Result(column = "city", property = "city"),
        @Result(column = "station_code", property = "stationCode"),
        @Result(column = "longitude", property = "longitude"),
        @Result(column = "latitude", property = "latitude"),
        @Result(column = "monitor_time", property = "monitorTime"),
        @Result(column = "ph", property = "ph"),
        @Result(column = "dissolved_oxygen", property = "dissolvedOxygen"),
        @Result(column = "chemical_oxygen_demand", property = "chemicalOxygenDemand"),
        @Result(column = "inorganic_nitrogen", property = "inorganicNitrogen"),
        @Result(column = "active_phosphate", property = "activePhosphate"),
        @Result(column = "petroleum", property = "petroleum"),
        @Result(column = "water_quality_category", property = "waterQualityCategory"),
        @Result(column = "create_time", property = "createTime"),
        @Result(column = "update_time", property = "updateTime")
    })
    WaterQuality selectById(Long id);
    
    // 使用 XML 配置的动态 SQL
    List<WaterQuality> selectByConditionWithPaging(@Param("seaArea") String seaArea, @Param("province") String province, @Param("year") String year, @Param("offset") int offset, @Param("pageSize") int pageSize);
    
    List<WaterQuality> selectByCondition(@Param("seaArea") String seaArea, @Param("province") String province, @Param("year") String year);
    
    int countByCondition(@Param("seaArea") String seaArea, @Param("province") String province, @Param("year") String year);
    
    @Select("SELECT DISTINCT sea_area FROM water_quality ORDER BY sea_area")
    List<String> selectDistinctSeaAreas();
    
    @Select("SELECT DISTINCT province FROM water_quality ORDER BY province")
    List<String> selectDistinctProvinces();
    
    @Select({"<script>",
            "SELECT DISTINCT province FROM water_quality",
            "<if test='seaArea != null and seaArea != \"\"'>",
            "WHERE sea_area = #{seaArea}",
            "</if>",
            "ORDER BY province",
            "</script>"})
    List<String> selectDistinctProvincesBySeaArea(@Param("seaArea") String seaArea);
    
    @Select("SELECT DISTINCT city FROM water_quality ORDER BY city")
    List<String> selectDistinctCities();
    
    @Select("SELECT DISTINCT station_code FROM water_quality ORDER BY station_code")
    List<String> selectDistinctStationCodes();
}
