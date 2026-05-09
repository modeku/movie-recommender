import pandas as pd

# 你的最终电影表
df = pd.read_csv("movie_detail_final.csv")

# 评分表
ratings = pd.read_csv("ratings.csv")

# 计算平均分
avg_score = ratings.groupby("movieId")["rating"].mean().reset_index()
avg_score.columns = ["movieId", "score"]
avg_score["score"] = avg_score["score"].round(2)

# 合并评分
result = pd.merge(df, avg_score, on="movieId", how="left")

# 【重点】没有评分的保持为空，不赋值！
# 这里不写 fillna！！！

# 输出
result.to_csv("movie_final_with_score.csv", index=False, encoding="utf-8-sig")

print("✅ 完成！无评分的电影分数 = 空值（NaN）")
print("🎬 电影总数：", len(result))