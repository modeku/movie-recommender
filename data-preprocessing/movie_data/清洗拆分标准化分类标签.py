import pandas as pd

# ======================
# 1. 用正确编码读取，保证读到所有列
# ======================
df = pd.read_csv("movie_final_with_score.csv", encoding="utf-8")
print("✅ 数据读取成功")
print("📋 所有列名：")
print(df.columns.tolist())

# ======================
# 2. 清洗分类标签
# ======================
def split_genres(genre_str):
    if pd.isna(genre_str):
        return []
    genres = str(genre_str).split("|")
    genres = [g.strip() for g in genres if g.strip() and g != "(no genres listed)"]
    return genres

df["genre_list"] = df["genres_x"].apply(split_genres)

# ======================
# 3. 评分档位分层（现在一定能读到！）
# ======================
def score_level(score):
    try:
        s = float(score)
        if s >= 8.0:
            return "顶级神作"
        elif s >= 7.0:
            return "高分佳作"
        elif s >= 6.0:
            return "口碑尚可"
        else:
            return "普通影片"
    except:
        return "暂无评分"

df['score_tag'] = df['score'].apply(score_level)
print("\n✅ 评分分层完成")

# ======================
# 4. 年代标签分层
# ======================
def year_tag(year_str):
    try:
        year_str = str(year_str)
        y = int(year_str[:4])
        
        if y >= 2020:
            return "近年新片"
        elif y >= 2010:
            return "10年代"
        elif y >= 2000:
            return "00年代"
        elif y >= 1990:
            return "90年代经典"
        else:
            return "老片典藏"
    except:
        return "年代未知"

df['era_tag'] = df['release_date'].apply(year_tag)
print("\n✅ 年代分层完成")

# ======================
# 5. 预览结果
# ======================
print("\n======================================")
print("📊 数据清洗全部完成！预览 5 行：")
print("======================================")
print(df[["title_x", "score", "score_tag", "release_date", "era_tag"]].head())

# ======================
# 6. 保存清洗完成的最终数据
# ======================
df.to_csv("movie_detail_cleaned.csv", index=False, encoding="utf-8-sig")
print("\n✅ 全部完成！文件已保存：movie_detail_cleaned.csv")