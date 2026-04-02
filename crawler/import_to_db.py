import pymysql
import csv
import time

# 数据库连接参数
conn_params = {
    'host': 'localhost',
    'port': 3306,
    'database': 'waterquality',
    'user': 'root',
    'password': '123456',
    'charset': 'utf8mb4'
}

# CSV文件路径
csv_file = 'water_quality_data.csv'

# 批量插入大小
BATCH_SIZE = 1000

def parse_float(value):
    """解析浮点数，处理空值和非数值"""
    if value and value != '未检出':
        try:
            return float(value)
        except:
            return None
    return None

def main():
    """主函数"""
    start_time = time.time()
    conn = None
    cursor = None
    
    try:
        # 连接数据库
        conn = pymysql.connect(**conn_params)
        cursor = conn.cursor()
        print("成功连接到数据库")
        
        # 创建表（如果不存在）
        create_table_sql = """
        CREATE TABLE IF NOT EXISTS water_quality (
            id INT AUTO_INCREMENT PRIMARY KEY,
            sea_area VARCHAR(255),
            province VARCHAR(255),
            city VARCHAR(255),
            station_code VARCHAR(255),
            longitude FLOAT,
            latitude FLOAT,
            monitor_time DATE,
            ph FLOAT,
            dissolved_oxygen FLOAT,
            chemical_oxygen_demand FLOAT,
            inorganic_nitrogen FLOAT,
            active_phosphate FLOAT,
            petroleum FLOAT,
            water_quality_category VARCHAR(255),
            create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
        )
        """
        cursor.execute(create_table_sql)
        conn.commit()
        print("成功创建表")
        
        # 清空表数据
        cursor.execute("TRUNCATE TABLE water_quality")
        conn.commit()
        print("成功清空表数据")
        
        # 导入CSV文件
        with open(csv_file, 'r', encoding='utf-8') as f:
            reader = csv.DictReader(f)
            count = 0
            batch_data = []
            
            for row in reader:
                # 准备参数
                params = (
                    row['sea_area'],
                    row['province'],
                    row['city'],
                    row['station_code'],
                    parse_float(row['longitude']),
                    parse_float(row['latitude']),
                    row['monitor_time'] + '-01' if row['monitor_time'] else None,
                    parse_float(row['ph']),
                    parse_float(row['dissolved_oxygen']),
                    parse_float(row['chemical_oxygen_demand']),
                    parse_float(row['inorganic_nitrogen']),
                    parse_float(row['active_phosphate']),
                    parse_float(row['petroleum']),
                    row['water_quality_category']
                )
                batch_data.append(params)
                count += 1
                
                # 批量插入
                if len(batch_data) >= BATCH_SIZE:
                    insert_batch(cursor, batch_data)
                    batch_data = []
                    conn.commit()
                    print(f"已导入 {count} 条数据")
            
            # 插入剩余数据
            if batch_data:
                insert_batch(cursor, batch_data)
                conn.commit()
            
            print(f"成功导入 {count} 条数据")
        
        # 查看导入结果
        cursor.execute("SELECT COUNT(*) FROM water_quality")
        total = cursor.fetchone()[0]
        print(f"表中共有 {total} 条数据")
        
    except Exception as e:
        print(f"导入过程中出错: {e}")
        if conn:
            conn.rollback()
    finally:
        # 关闭连接
        if cursor:
            cursor.close()
        if conn:
            conn.close()
        print("数据库连接已关闭")
    
    end_time = time.time()
    print(f"导入完成，用时 {end_time - start_time:.2f} 秒")

def insert_batch(cursor, batch_data):
    """批量插入数据"""
    insert_sql = """
    INSERT INTO water_quality (
        sea_area, province, city, station_code, longitude, latitude, 
        monitor_time, ph, dissolved_oxygen, chemical_oxygen_demand, 
        inorganic_nitrogen, active_phosphate, petroleum, water_quality_category
    ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
    """
    cursor.executemany(insert_sql, batch_data)

if __name__ == "__main__":
    main()