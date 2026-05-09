"""
✅ 终极稳定版：适配你的 TMDB 电影 + 4万张海报 + 自动跳过脏数据
路径：tmdb_api_posters/123.jpg
"""
import os
import csv
import argparse
import numpy as np
import torch
from torchvision import models, transforms
from PIL import Image
from transformers import BertTokenizer, BertModel
from tqdm import tqdm

# ====================== 你自己的路径 ======================
POSTER_DIR = "tmdb_api_posters"

# ============================================================

def extract_visual(image_paths, batch_size=32, device='cuda'):
    model = models.resnet50(pretrained=True)
    model = torch.nn.Sequential(*list(model.children())[:-1])
    model.eval().to(device)
    preprocess = transforms.Compose([
        transforms.Resize((224, 224)),
        transforms.ToTensor(),
        transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225])
    ])
    feats = []
    for i in tqdm(range(0, len(image_paths), batch_size), desc="视觉特征"):
        batch = image_paths[i:i+batch_size]
        imgs = []
        for p in batch:
            try:
                img = Image.open(p).convert('RGB')
            except:
                img = Image.new('RGB', (224,224), color=(128,128,128))
            imgs.append(preprocess(img))
        x = torch.stack(imgs).to(device)
        with torch.no_grad():
            out = model(x).squeeze(-1).squeeze(-1)
            feats.append(out.cpu().numpy())
    return np.vstack(feats).astype(np.float32)

def extract_text(text_list, batch_size=32, device='cuda'):
    tokenizer = BertTokenizer.from_pretrained('bert-base-uncased')
    model = BertModel.from_pretrained('bert-base-uncased')
    model.eval().to(device)
    feats = []
    for i in tqdm(range(0, len(text_list), batch_size), desc="文本特征"):
        batch_text = text_list[i:i+batch_size]
        inputs = tokenizer(batch_text, padding=True, truncation=True, max_length=256, return_tensors='pt').to(device)
        with torch.no_grad():
            out = model(**inputs).pooler_output
            feats.append(out.cpu().numpy())
    return np.vstack(feats).astype(np.float32)

# ------------------- 主函数 -------------------
def main(csv_path, out_dir="out_feats"):
    os.makedirs(out_dir, exist_ok=True)

    ids = []
    poster_paths = []
    texts = []

    with open(csv_path, 'r', encoding='utf-8') as f:
        reader = csv.DictReader(f)
        for row in reader:
            # 自动跳过脏行（重复表头）
            if row['id'] == 'id':
                continue

            # 安全转 ID
            try:
                mid = int(row['id'])
            except:
                continue

            # 海报路径
            poster_path = os.path.join(POSTER_DIR, f"{mid}.jpg")

            # 文本
            title = str(row.get('title', ''))
            overview = str(row.get('overview', ''))
            text = (title + ' ' + overview).strip()

            if not text:
                text = "no description"

            ids.append(mid)
            poster_paths.append(poster_path)
            texts.append(text)

    print(f"✅ 有效电影数量：{len(ids)}")

    device = 'cuda' if torch.cuda.is_available() else 'cpu'
    print("🖥️  使用设备:", device)

    # 提取特征
    v_feats = extract_visual(poster_paths, device=device)
    t_feats = extract_text(texts, device=device)

    # 保存
    np.save(os.path.join(out_dir, "movie_ids.npy"), np.array(ids))
    np.save(os.path.join(out_dir, "visual_feats.npy"), v_feats)
    np.save(os.path.join(out_dir, "text_feats.npy"), t_feats)

    print("\n🎉 全部完成！")
    print("📁 输出路径：", out_dir)

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--metadata", required=True)
    args = parser.parse_args()
    main(args.metadata)