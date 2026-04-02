import os
import csv
import requests
import json
import threading
import queue
import time

# 创建crawler目录（如果不存在）
os.makedirs('crawler', exist_ok=True)

# 目标网址
base_url = "https://ep.nmemc.org.cn:8888/Water/"

# 年份列表
years = [2025, 2024, 2023, 2022, 2021, 2020, 2019, 2018, 2017]

# 所有数据
all_data = []
data_lock = threading.Lock()

# 表头（与数据库表结构对应）
headers = ['sea_area', 'province', 'city', 'station_code', 'longitude', 'latitude', 'monitor_time', 'ph', 'dissolved_oxygen', 'chemical_oxygen_demand', 'inorganic_nitrogen', 'active_phosphate', 'petroleum', 'water_quality_category']

def crawl_year(year):
    """爬取指定年份的数据"""
    global all_data
    try:
        # 构建JSON文件URL
        json_url = f"{base_url}water{year}.json"
        print(f"正在下载 {json_url}")
        
        # 发送请求，添加超时和重试
        max_retries = 3
        for retry in range(max_retries):
            try:
                response = requests.get(json_url, timeout=30)
                response.encoding = 'utf-8'
                
                if response.status_code == 200:
                    # 处理UTF-8 BOM编码
                    content = response.text
                    if content.startswith('\ufeff'):
                        content = content[1:]
                    # 解析JSON
                    data = json.loads(content)
                    print(f"成功下载 {year} 年数据，共 {len(data)} 条")
                    
                    # 处理数据
                    year_data = []
                    for item in data:
                        row = [
                            item.get('sea', ''),
                            item.get('province', ''),
                            item.get('city', ''),
                            item.get('site', ''),
                            item.get('lon', ''),
                            item.get('lat', ''),
                            item.get('minitor_month', ''),
                            item.get('pH', ''),
                            item.get('rjy', ''),
                            item.get('hxxyl', ''),
                            item.get('wjd', ''),
                            item.get('hxlxy', ''),
                            item.get('syl', ''),
                            item.get('szlb', '')
                        ]
                        year_data.append(row)
                    
                    # 线程安全地添加数据
                    with data_lock:
                        all_data.extend(year_data)
                    return
                else:
                    print(f"下载 {year} 年数据失败，状态码: {response.status_code}")
            except Exception as e:
                print(f"下载 {year} 年数据时出错 (尝试 {retry+1}/{max_retries}): {e}")
                time.sleep(2)  # 等待2秒后重试
        
        print(f"下载 {year} 年数据失败，已达到最大重试次数")
    except Exception as e:
        print(f"处理 {year} 年数据时出错: {e}")

def main():
    """主函数"""
    start_time = time.time()
    print("开始爬取海洋水质监测数据...")
    
    # 创建线程池
    threads = []
    for year in years:
        thread = threading.Thread(target=crawl_year, args=(year,))
        threads.append(thread)
        thread.start()
    
    # 等待所有线程完成
    for thread in threads:
        thread.join()
    
    # 保存为CSV文件
    csv_file = 'crawler/water_quality_data.csv'
    with open(csv_file, 'w', newline='', encoding='utf-8') as f:
        writer = csv.writer(f)
        writer.writerow(headers)
        writer.writerows(all_data)
    
    end_time = time.time()
    print(f"\n数据已成功爬取并保存到 {csv_file}")
    print(f"共爬取 {len(all_data)} 条数据")
    print(f"爬取完成，用时 {end_time - start_time:.2f} 秒")

if __name__ == "__main__":
    main()