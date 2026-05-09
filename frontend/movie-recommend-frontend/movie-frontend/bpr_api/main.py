import torch
import json
import numpy as np
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

# ======================
# 模型结构（和训练时完全一致）
# ======================
class CrossModalAttention(torch.nn.Module):
    def __init__(self, dim, heads=8):
        super().__init__()
        self.att = torch.nn.MultiheadAttention(embed_dim=dim, num_heads=heads, batch_first=True)
        self.norm = torch.nn.LayerNorm(dim)
        self.dropout = torch.nn.Dropout(0.1)
    def forward(self, img, txt):
        x = torch.stack([img, txt], dim=1)
        att_out, _ = self.att(x, x, x)
        x = self.norm(att_out + x)
        return x.mean(dim=1)

class FusionModel(torch.nn.Module):
    def __init__(self, vis_dim=2048, txt_dim=768, hidden=512, heads=8):
        super().__init__()
        self.img_proj = torch.nn.Sequential(
            torch.nn.Linear(vis_dim, hidden),
            torch.nn.LayerNorm(hidden),
            torch.nn.ReLU(),
            torch.nn.Dropout(0.1)
        )
        self.txt_proj = torch.nn.Sequential(
            torch.nn.Linear(txt_dim, hidden),
            torch.nn.LayerNorm(hidden),
            torch.nn.ReLU(),
            torch.nn.Dropout(0.1)
        )
        self.cm_att = CrossModalAttention(hidden, heads)
    def forward(self, vis, txt):
        v = self.img_proj(vis)
        t = self.txt_proj(txt)
        return self.cm_att(v, t)

# ======================
# FastAPI 服务
# ======================
app = FastAPI()
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ======================
# 路径（按你自己的路径填写）
# ======================
MODEL_PATH      = r"D:/ideaProjects/movie-project/movie-frontend/recommend_model/model_bpr.pth"
FUSED_FEATS     = r"D:/ideaProjects/movie-project/movie-frontend/recommend_model/fused_feats.npy"
MOVIE_IDS       = r"D:/ideaProjects/movie-project/movie-frontend/recommend_model/movie_ids.npy"
ITEM_MAP_PATH   = r"D:/ideaProjects/movie-project/movie-frontend/recommend_model/item_map.json"
MOVIE_INFO_PATH = r"D:/ideaProjects/movie-project/movie-frontend/recommend_model/movie_info.json"

# ======================
# 加载资源 + 详细日志
# ======================
print("🔹 加载多模态BPR推荐模型...")

# 1. 加载电影ID映射
try:
    with open(ITEM_MAP_PATH, "r", encoding="utf-8") as f:
        item_map = json.load(f)
    print(f"✅ item_map.json 加载成功，共 {len(item_map)} 条")
except Exception as e:
    print(f"❌ item_map.json 加载失败: {e}")
    exit(1)

# 2. 加载电影详情
try:
    with open(MOVIE_INFO_PATH, "r", encoding="utf-8") as f:
        movie_info = json.load(f)
    print(f"✅ movie_info.json 加载成功，共 {len(movie_info)} 条")
except Exception as e:
    print(f"❌ movie_info.json 加载失败: {e}")
    exit(1)

# 3. 加载融合特征和ID
try:
    fused_feats = np.load(FUSED_FEATS)
    movie_ids   = np.load(MOVIE_IDS)
    mid2idx     = {int(mid): i for i, mid in enumerate(movie_ids)}
    print(f"✅ fused_feats.npy 加载成功，形状: {fused_feats.shape}")
    print(f"✅ movie_ids.npy 加载成功，共 {len(movie_ids)} 个ID")
except Exception as e:
    print(f"❌ 特征文件加载失败: {e}")
    exit(1)

# 4. 加载模型
device = torch.device("cpu")
model = FusionModel()
score = torch.nn.Linear(512, 1)

try:
    checkpoint = torch.load(MODEL_PATH, map_location=device)
    model.load_state_dict(checkpoint["model"])
    score.load_state_dict(checkpoint["score"])
    model.eval()
    score.eval()
    print("✅ BPR模型加载成功！")
except Exception as e:
    print(f"❌ 模型加载失败: {e}")
    exit(1)

feats_tensor = torch.tensor(fused_feats, dtype=torch.float32).to(device)

# ======================
# 推荐请求体
# ======================
class RecommendRequest(BaseModel):
    history: list[int]

# ======================
# 核心推荐逻辑（强制兼容 + 降级推荐）
# ======================
@app.post("/bpr_recommend")
def recommend(req: RecommendRequest):
    history_ids = req.history
    print(f"\n📥 收到请求，浏览历史: {history_ids}")

    # 1. 检查有效ID
    idx_list = []
    for mid in history_ids:
        if mid in mid2idx:
            idx_list.append(mid2idx[mid])
        else:
            print(f"⚠️ 电影ID {mid} 不在模型数据中，已忽略")
    print(f"🔍 有效ID数: {len(idx_list)} / {len(history_ids)}")

    # 2. 如果没有有效ID，直接返回热门推荐（降级方案）
    if not idx_list:
        print("ℹ️ 无有效浏览历史，返回热门推荐")
        # 取前20部电影作为热门推荐
        result = []
        for i, mid in enumerate(movie_ids[:20]):
            for item in movie_info:
                if item["movieId"] == mid:
                    result.append(item)
                    break
        return {"code": 200, "data": result}

    # 3. 构建用户向量并打分
    try:
        user_feat = feats_tensor[idx_list].mean(dim=0).unsqueeze(0)
        print(f"🧠 用户向量构建成功，形状: {user_feat.shape}")

        with torch.no_grad():
            scores = score(user_feat @ feats_tensor.T).squeeze()
            print(f"📊 所有电影打分完成，共 {len(scores)} 个")

            # 过滤已看电影
            seen_ids = set(str(mid) for mid in history_ids)
            # 排序并取前30个
            ranked_idx = torch.argsort(scores, descending=True)[:30]
            rec_mids = [int(movie_ids[i]) for i in ranked_idx]
            # 去掉已看的，保留前20个未看的
            filtered_mids = []
            for mid in rec_mids:
                if str(mid) not in seen_ids:
                    filtered_mids.append(mid)
                    if len(filtered_mids) >= 20:
                        break
            print(f"🏆 生成前20推荐ID: {filtered_mids}")

    except Exception as e:
        print(f"❌ 模型打分失败: {e}")
        return {"code": 500, "data": []}

    # 4. 组装返回结果
    result = []
    for mid in filtered_mids:
        for item in movie_info:
            if item["movieId"] == mid:
                result.append(item)
                break

    print(f"✅ 成功组装 {len(result)} 条推荐结果")
    return {"code": 200, "data": result}

if __name__ == "__main__":
    import uvicorn
    print("🚀 服务启动中...")
    print("地址: http://127.0.0.1:8001")
    uvicorn.run(app, host="127.0.0.1", port=8001)