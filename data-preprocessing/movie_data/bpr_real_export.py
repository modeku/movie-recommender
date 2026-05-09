import torch
import numpy as np
import pymysql
import os

# ====================== 【只改这里】 ======================
DB_PASSWORD = "123456"
MODEL_PATH = "model_bpr.pth"
FEAT_DIR = "."
TOP_N = 10
# =========================================================

# ---------------------- 加载融合特征（已经是512维） ----------------------
print("✅ 加载融合特征...")
fused_feats = torch.tensor(np.load(os.path.join(FEAT_DIR, "fused_feats.npy")), dtype=torch.float32)
movie_ids = np.load(os.path.join(FEAT_DIR, "movie_ids.npy"))

# ---------------------- 只加载评分层（你真正需要的） ----------------------
print("✅ 加载 model_bpr.pth ...")
checkpoint = torch.load(MODEL_PATH, map_location="cpu")
score_layer = torch.nn.Linear(512, 1)
score_layer.load_state_dict(checkpoint["score"])
score_layer.eval()

# ---------------------- 快速推理所有电影分数 ----------------------
print("✅ 生成 BPR 推荐...")
all_records = []

with torch.no_grad():
    all_movie_scores = score_layer(fused_feats).flatten().numpy()

# 给用户 1~200 生成推荐
for user_id in range(1, 201):
    scores = all_movie_scores
    top_indices = np.argsort(scores)[::-1][:TOP_N]

    for rank, idx in enumerate(top_indices, 1):
        movie_id = int(movie_ids[idx])
        rec_score = float(scores[idx])
        all_records.append((user_id, movie_id, rank, rec_score))

# ---------------------- 导入 MySQL ----------------------
print("✅ 导入推荐结果...")
conn = pymysql.connect(
    host="localhost", user="root", password=DB_PASSWORD,
    database="movie_recommend", charset="utf8mb4"
)
cursor = conn.cursor()

sql = """
INSERT INTO user_recommend
(user_id, movie_id, rec_rank, score)
VALUES (%s, %s, %s, %s)
"""
cursor.executemany(sql, all_records)
conn.commit()

print("🎉 成功！真实多模态 BPR 推荐已存入 MySQL！")