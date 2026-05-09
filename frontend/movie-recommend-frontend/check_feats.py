import json

# 你的文件路径（自己改对！）
INPUT_PATH = r"D:/ideaProjects/movie-project/movie-frontend/recommend_model/movie_info.json"
OUTPUT_PATH = r"D:/ideaProjects/movie-project/movie-frontend/recommend_model/movie_info_fixed.json"

# 读取旧JSON
with open(INPUT_PATH, "r", encoding="utf-8") as f:
    data = json.load(f)

# 批量替换字段名
new_data = []
for item in data:
    new_item = {
        "movieId": item["movieId"],
        "tmdbId": item["tmdbId"],
        "title_x": item.get("title", ""),   # 改名 ✅
        "genres_x": item.get("genres", ""), # 改名 ✅
        "poster": item.get("poster", "")
    }
    new_data.append(new_item)

# 保存新文件
with open(OUTPUT_PATH, "w", encoding="utf-8") as f:
    json.dump(new_data, f, ensure_ascii=False, indent=2)

print("✅ 修复完成！新文件已生成：")
print(OUTPUT_PATH)
print("\n🔧 已替换：")
print("title      →  title_x")
print("genres     →  genres_x")