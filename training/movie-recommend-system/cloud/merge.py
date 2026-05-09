import csv
import os

data_dir = "./prepared_ml25m"

# 读取官方电影信息（有标题、类型）
movies_dict = {}
with open(os.path.join(data_dir, "movies.csv"), encoding="utf-8") as f:
    reader = csv.DictReader(f)
    for row in reader:
        mid = int(row["movieId"])
        movies_dict[mid] = {
            "title": row["title"],
            "genres": row["genres"]
        }

# 读取你对齐好的 ID 文件
aligned_list = []
with open(os.path.join(data_dir, "aligned_movies.csv"), encoding="utf-8") as f:
    reader = csv.DictReader(f)
    for row in reader:
        mid = int(row["movieId"])
        imdb = row["imdbId"]
        tmdb = row["tmdbId"]
        
        # 把标题、类型补进去！
        title = movies_dict[mid]["title"]
        genres = movies_dict[mid]["genres"]
        
        aligned_list.append({
            "movieId": mid,
            "imdbId": imdb,
            "tmdbId": tmdb,
            "title": title,
            "genres": genres
        })

# 写入最终完美版
with open(os.path.join(data_dir, "aligned_movies_final.csv"), "w", encoding="utf-8", newline="") as f:
    writer = csv.DictWriter(f, fieldnames=["movieId","imdbId","tmdbId","title","genres"])
    writer.writeheader()
    writer.writerows(aligned_list)

print("✅ 合并完成！生成：aligned_movies_final.csv")