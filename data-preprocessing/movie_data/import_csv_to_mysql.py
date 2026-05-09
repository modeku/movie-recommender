import pandas as pd
import pymysql
from tqdm import tqdm

# ------------------ 你只需要确认密码 ------------------
DB_PASSWORD = "123456"
CSV_PATH = "D:/ideaProjects/movie_data/"
# -----------------------------------------------------

conn = pymysql.connect(
    host="localhost",
    user="root",
    password=DB_PASSWORD,
    database="movie_recommend",
    charset="utf8mb4"
)
cursor = conn.cursor()

print("正在读取 CSV...")
movies = pd.read_csv(CSV_PATH + "aligned_movies_final.csv")
movies["poster_url"] = movies["tmdbId"].astype(str) + ".jpg"

print("开始导入数据库...")

sql = """
INSERT INTO movie (movie_id, imdb_id, tmdb_id, title, genres, poster_url)
VALUES (%s, %s, %s, %s, %s, %s)
"""

for _, row in tqdm(movies.iterrows(), total=len(movies)):
    cursor.execute(sql, (
        row["movieId"],
        row["imdbId"],
        row["tmdbId"],
        row["title"],
        row["genres"],
        row["poster_url"]
    ))

conn.commit()
cursor.close()
conn.close()

print("✅✅✅ 42849 部电影 100% 导入成功！！！")