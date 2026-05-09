import pandas as pd
from sqlalchemy import create_engine

# ----------------------
# 👉 只需要改这里：你的MySQL密码
# ----------------------
MYSQL_USER = "root"
MYSQL_PASSWORD = "123456"  # 改成你自己的
MYSQL_HOST = "localhost"
MYSQL_DB = "movie_recommend"  # 你的数据库名

# 连接MySQL
engine = create_engine(f"mysql+pymysql://{MYSQL_USER}:{MYSQL_PASSWORD}@{MYSQL_HOST}/{MYSQL_DB}?charset=utf8mb4")

# 读取你已经生成好的 完整详情表
df = pd.read_csv("movie_final_with_score.csv")

# 一键导入数据库（会自动覆盖）
df.to_sql(
    name="movie_detail",    # 表名
    con=engine,
    if_exists="replace",    # 有表就替换
    index=False
)

print("✅ 导入成功！所有电影详情数据已经进入 MySQL！")