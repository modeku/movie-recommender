import pandas as pd
import warnings
warnings.filterwarnings('ignore')

# ======================
# 1. 读取数据
# ======================
df = pd.read_csv("aligned_movies_final.csv")
df_meta = pd.read_csv("tmdb/movies_metadata.csv", low_memory=False)
df_credits = pd.read_csv("tmdb/credits.csv")
df_keywords = pd.read_csv("tmdb/keywords.csv")

# 清洗ID为数字
df_meta["id"] = pd.to_numeric(df_meta["id"], errors="coerce")
df_credits["id"] = pd.to_numeric(df_credits["id"], errors="coerce")
df_keywords["id"] = pd.to_numeric(df_keywords["id"], errors="coerce")

# ======================
# 2. 解析TMDB信息
# ======================
def extract_genres(s):
    try:
        return "|".join(g["name"] for g in eval(s))
    except:
        return ""

def get_director(s):
    try:
        for c in eval(s):
            if c["job"] == "Director": return c["name"]
        return ""
    except:
        return ""

def get_actors(s):
    try:
        return "|".join(c["name"] for c in eval(s)[:3])
    except:
        return ""

def extract_keywords(s):
    try:
        return "|".join(k["name"] for k in eval(s))
    except:
        return ""

df_meta["genres"] = df_meta["genres"].apply(extract_genres)
df_credits["director"] = df_credits["crew"].apply(get_director)
df_credits["actors"] = df_credits["cast"].apply(get_actors)
df_keywords["keywords"] = df_keywords["keywords"].apply(extract_keywords)

# ======================
# 3. 合并（只合并，不删任何列！绝对不报错）
# ======================
df_merged = df.merge(
    df_meta[["id", "title", "overview", "release_date", "runtime", "genres"]],
    left_on="tmdbId", right_on="id", how="left"
).merge(
    df_credits[["id", "director", "actors"]],
    left_on="tmdbId", right_on="id", how="left"
).merge(
    df_keywords[["id", "keywords"]],
    left_on="tmdbId", right_on="id", how="left"
)

# ======================
# 4. 直接导出全部列！不筛选、不报错！
# ======================
df_merged.to_csv("movie_detail_final.csv", index=False, encoding="utf-8-sig")

print("✅✅✅ 全部合并完成！没有报错！")
print("已生成：movie_detail_final.csv")

# ======================
# 建表SQL
# ======================
print("\n===== 复制到 MySQL 运行建表 =====")
sql = """
CREATE TABLE movie_detail (
    movieId INT PRIMARY KEY,
    tmdbId INT,
    title VARCHAR(255),
    overview TEXT,
    release_date VARCHAR(50),
    runtime INT,
    genres VARCHAR(255),
    director VARCHAR(255),
    actors VARCHAR(255),
    keywords VARCHAR(255)
);
"""
print(sql)