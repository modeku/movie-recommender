"""
生成 Text-Only / Image-Only / Concat / Attention 四个方案的电影特征向量文件
用法：python generate_baseline_vectors.py
"""
import os
import argparse
import numpy as np
import torch
import torch.nn as nn
import torch.nn.functional as F

# ======================== 模型定义（从 train_cross_model.py 复制） ========================
class CrossModalAttention(nn.Module):
    def __init__(self, dim, heads=8):
        super().__init__()
        self.att = nn.MultiheadAttention(embed_dim=dim, num_heads=heads, batch_first=True)
        self.norm = nn.LayerNorm(dim)
        self.dropout = nn.Dropout(0.1)

    def forward(self, img, txt):
        x = torch.stack([img, txt], dim=1)          # (B, 2, dim)
        att_out, _ = self.att(x, x, x)
        x = self.norm(att_out + x)
        x = self.dropout(x)
        return x.mean(dim=1)

class FusionModel(nn.Module):
    def __init__(self, vis_dim=2048, txt_dim=768, hidden=512, heads=8):
        super().__init__()
        self.img_proj = nn.Sequential(
            nn.Linear(vis_dim, hidden),
            nn.LayerNorm(hidden),
            nn.ReLU(),
            nn.Dropout(0.1)
        )
        self.txt_proj = nn.Sequential(
            nn.Linear(txt_dim, hidden),
            nn.LayerNorm(hidden),
            nn.ReLU(),
            nn.Dropout(0.1)
        )
        self.cm_att = CrossModalAttention(hidden, heads)

    def forward(self, vis, txt):
        v = self.img_proj(vis)
        t = self.txt_proj(txt)
        return self.cm_att(v, t)

# ======================== 各方案生成函数 ========================
def generate_text_only(txt_feats, out_path):
    np.save(out_path, txt_feats)
    print(f"Text-Only 保存至 {out_path}")

def generate_image_only(vis_feats, out_path):
    np.save(out_path, vis_feats)
    print(f"Image-Only 保存至 {out_path}")

def generate_concat(vis_feats, txt_feats, model_path, out_path, device='cpu'):
    # 构建只做投影+求平均的简化模型（无注意力）
    class ConcatModel(nn.Module):
        def __init__(self, vis_dim=2048, txt_dim=768, hidden=512):
            super().__init__()
            self.img_proj = nn.Sequential(
                nn.Linear(vis_dim, hidden),
                nn.LayerNorm(hidden),
                nn.ReLU(),
            )
            self.txt_proj = nn.Sequential(
                nn.Linear(txt_dim, hidden),
                nn.LayerNorm(hidden),
                nn.ReLU(),
            )
        def forward(self, v, t):
            return (self.img_proj(v) + self.txt_proj(t)) / 2.0

    model = ConcatModel()
    # 从训练好的 Attention 模型中提取投影层权重（保证公平比较）
    state = torch.load(model_path, map_location='cpu')
    # state 结构：{"model": ..., "score": ...}
    fusion_state = state['model']
    # 只取 img_proj 和 txt_proj 部分，去掉 cm_att 前缀
    concat_state = {}
    for k, v in fusion_state.items():
        if k.startswith('img_proj') or k.startswith('txt_proj'):
            concat_state[k] = v
    model.load_state_dict(concat_state, strict=True)
    model.to(device)
    model.eval()

    vis_tensor = torch.tensor(vis_feats).float().to(device)
    txt_tensor = torch.tensor(txt_feats).float().to(device)
    bs = 512
    feats = []
    with torch.no_grad():
        for i in range(0, len(vis_tensor), bs):
            v_batch = vis_tensor[i:i+bs]
            t_batch = txt_tensor[i:i+bs]
            out = model(v_batch, t_batch).cpu().numpy()
            feats.append(out)
    feats = np.vstack(feats)
    np.save(out_path, feats)
    print(f"Concat 保存至 {out_path}")

def generate_attention(vis_feats, txt_feats, model_path, out_path, device='cpu'):
    # 加载完整 FusionModel
    model = FusionModel(vis_feats.shape[1], txt_feats.shape[1])
    state = torch.load(model_path, map_location='cpu')
    model.load_state_dict(state['model'])
    model.to(device)
    model.eval()

    vis_tensor = torch.tensor(vis_feats).float().to(device)
    txt_tensor = torch.tensor(txt_feats).float().to(device)
    bs = 512
    feats = []
    with torch.no_grad():
        for i in range(0, len(vis_tensor), bs):
            v_batch = vis_tensor[i:i+bs]
            t_batch = txt_tensor[i:i+bs]
            out = model(v_batch, t_batch).cpu().numpy()
            feats.append(out)
    feats = np.vstack(feats)
    np.save(out_path, feats)
    print(f"Attention 保存至 {out_path}")

# ======================== 主函数 ========================
def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--feat_dir", default="out_feats",
                        help="包含 movie_ids.npy, visual_feats.npy, text_feats.npy 的目录")
    parser.add_argument("--out_dir", default="baseline_vectors",
                        help="输出对比向量目录")
    parser.add_argument("--model", default="model_bpr.pth",
                        help="训练好的 BPR 模型权重文件路径")
    args = parser.parse_args()

    os.makedirs(args.out_dir, exist_ok=True)
    device = 'cuda' if torch.cuda.is_available() else 'cpu'
    print(f"使用设备: {device}")

    # 加载原始特征
    mids_path = os.path.join(args.feat_dir, "movie_ids.npy")
    vis_path = os.path.join(args.feat_dir, "visual_feats.npy")
    txt_path = os.path.join(args.feat_dir, "text_feats.npy")
    if not os.path.exists(mids_path):
        raise FileNotFoundError(f"找不到 {mids_path}")
    if not os.path.exists(vis_path):
        raise FileNotFoundError(f"找不到 {vis_path}")
    if not os.path.exists(txt_path):
        raise FileNotFoundError(f"找不到 {txt_path}")

    mids = np.load(mids_path)
    vis = np.load(vis_path)
    txt = np.load(txt_path)
    print(f"电影数量: {len(mids)}, 视觉特征: {vis.shape}, 文本特征: {txt.shape}")

    # 生成四种向量
    generate_text_only(txt, os.path.join(args.out_dir, "text_only.npy"))
    generate_image_only(vis, os.path.join(args.out_dir, "image_only.npy"))
    generate_concat(vis, txt, args.model, os.path.join(args.out_dir, "concat.npy"), device)
    generate_attention(vis, txt, args.model, os.path.join(args.out_dir, "attention.npy"), device)

    print("✅ 所有对比向量已生成。")

if __name__ == "__main__":
    main()