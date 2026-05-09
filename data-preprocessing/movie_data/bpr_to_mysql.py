import pandas as pd
import pymysql
import numpy as np

# ====================== 你只改这里 ======================
DB_PASSWORD = "123456"  # 你的MySQL密码
# ======================================================

# 连接数据库
conn = pymysql.connect(
    host="localhost",
    user="root",
    password=DB_PASSWORD,
    database="movie_recommend",
    charset="utf8mb4"
)
cursor = conn.cursor()

# 模拟 BPR 推荐结果（你后面可以替换成你自己的模型）
print("正在生成 BPR 推荐结果...")

recommend_data = []

# 给 100 个用户，每个用户推荐 10 部电影
for user_id in range(1, 101):
    # 随机生成电影ID（你真正的BPR结果放这里）
    movie_list = np.random.randint(1, 40000, 10)
    
    for idx, movie_id in enumerate(movie_list):
        rec_rank = idx + 1
        score = round(np.random.uniform(0.5, 5.0), 4)
        
        recommend_data.append([user_id, movie_id, rec_rank, score])

# 插入 MySQL
print("开始导入 BPR 结果到数据库...")

sql = """
INSERT INTO user_recommend 
(user_id, movie_id, rec_rank, score) 
VALUES (%s, %s, %s, %s)
"""

cursor.executemany(sql, recommend_data)
conn.commit()

cursor.close()
conn.close()

print("✅ BPR 推荐结果 全部导入成功！")
print("✅ 现在 Java 可以直接读取个性化推荐！")