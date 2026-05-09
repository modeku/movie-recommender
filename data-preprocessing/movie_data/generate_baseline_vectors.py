"""
生成 Text-Only / Image-Only / Concat / Attention 四个方案的电影特征向量文件
用法：python generate_baseline_vectors.py --feat_dir out_feats --out_dir baseline_vectors
"""
import os
import argparse
import numpy as np
import torch
from train_cross_model import FusionModel, CrossModalAttention  # 复用你的模型定义

def generate_text_only(txt_feats, out_path):
    np.save(out_path, txt_feats)
    print(f"Text-Only 保存至 {out_path}")

def generate_image_only(vis_feats, out_path):
    np.save(out_path, vis_feats)
    print(f"Image-Only 保存至 {out_path}")

def generate_concat(vis_feats, txt_feats, out_path, device='cpu'):
    # 用训练好的 FusionModel 中的投影层，将两个特征投影到 512 维，然后简单拼接后平均（等效拼接降维）
    # 更直接：创建不带注意力的简单融合模型
    class ConcatModel(torch.nn.Module):
        def __init__(self, vis_dim=2048, txt_dim=768, hidden=512):
            super().__init__()
            self.img_proj = torch.nn.Sequential(
                torch.nn.Linear(vis_dim, hidden),
                torch.nn.LayerNorm(hidden),
                torch.nn.ReLU(),
            )
            self.txt_proj = torch.nn.Sequential(
                torch.nn.Linear(txt_dim, hidden),
                torch.nn.LayerNorm(hidden),
                torch.nn.ReLU(),
            )
        def forward(self, v, t):
            return (self.img_proj(v) + self.txt_proj(t)) / 2.0  # 简单求和归一

    model = ConcatModel()
    # 加载你训练好的 attention 模型的权重，只取投影层参数
    state = torch.load("model_bpr.pth", map_location='cpu')
    fusion_state = {k.replace('model.', ''): v for k, v in state['model'].items() if 'model.' in k}
    model.load_state_dict(fusion_state, strict=False)  # 只加载匹配的部分
    model.to(device)
    model.eval()

    vis_tensor = torch.tensor(vis_feats).float().to(device)
    txt_tensor = torch.tensor(txt_feats).float().to(device)
    batch_size = 512
    feats = []
    with torch.no_grad():
        for i in range(0, len(vis_tensor), batch_size):
            v_batch = vis_tensor[i:i+batch_size]
            t_batch = txt_tensor[i:i+batch_size]
            out = model(v_batch, t_batch).cpu().numpy()
            feats.append(out)
    feats = np.vstack(feats)
    np.save(out_path, feats)
    print(f"Concat 保存至 {out_path}")

def generate_attention(vis_feats, txt_feats, model_path, out_path, device='cpu'):
    # 直接加载你训练好的 FusionModel，生成 fused_feats.npy （如果尚未生成）
    model = FusionModel(vis_feats.shape[1], txt_feats.shape[1])
    state = torch.load(model_path, map_location='cpu')
    model.load_state_dict(state['model'])
    model.to(device)
    model.eval()

    vis_tensor = torch.tensor(vis_feats).float().to(device)
    txt_tensor = torch.tensor(txt_feats).float().to(device)
    batch_size = 512
    feats = []
    with torch.no_grad():
        for i in range(0, len(vis_tensor), batch_size):
            v_batch = vis_tensor[i:i+batch_size]
            t_batch = txt_tensor[i:i+batch_size]
            out = model(v_batch, t_batch).cpu().numpy()
            feats.append(out)
    feats = np.vstack(feats)
    np.save(out_path, feats)
    print(f"Attention 保存至 {out_path}")

def main(feat_dir, out_dir, model_path):
    os.makedirs(out_dir, exist_ok=True)
    mids = np.load(os.path.join(feat_dir, "movie_ids.npy"))
    vis = np.load(os.path.join(feat_dir, "visual_feats.npy"))
    txt = np.load(os.path.join(feat_dir, "text_feats.npy"))

    device = 'cuda' if torch.cuda.is_available() else 'cpu'

    # 1. Text-Only
    generate_text_only(txt, os.path.join(out_dir, "text_only.npy"))
    # 2. Image-Only
    generate_image_only(vis, os.path.join(out_dir, "image_only.npy"))
    # 3. Concat
    generate_concat(vis, txt, os.path.join(out_dir, "concat.npy"), device)
    # 4. Attention (就是你已有的 fused_feats.npy，可以直接复制过来)
    generate_attention(vis, txt, model_path, os.path.join(out_dir, "attention.npy"), device)

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--feat_dir", required=True, help="原始特征目录，包含 movie_ids.npy, visual_feats.npy, text_feats.npy")
    parser.add_argument("--out_dir", default="baseline_vectors", help="输出对比向量目录")
    parser.add_argument("--model", default="model_bpr.pth", help="训练好的 BPR 模型权重")
    args = parser.parse_args()
    main(args.feat_dir, args.out_dir, args.model)