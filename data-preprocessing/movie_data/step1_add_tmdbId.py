import pandas as pd

# 读取你已经对齐好的电影
df_aligned = pd.read_csv("aligned_movies_final.csv")

# 读取关联表：movieId → tmdbId
df_links = pd.read_csv("links.csv")

# 只做一件事：加上 tmdbId
df_with_tmdb = df_aligned.merge(
    df_links[["movieId", "tmdbId"]],
    on="movieId",
    how="left"
)

# 保存
df_with_tmdb.to_csv("step1_with_tmdbId.csv", index=False, encoding="utf-8-sig")

print("✅ 第一步完成！")
print("已生成：step1_with_tmdbId.csv")
print("包含列名：", list(df_with_tmdb.columns))