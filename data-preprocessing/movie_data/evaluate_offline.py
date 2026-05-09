"""
离线向量检索评测脚本
模拟线上流程：加权用户向量 → 余弦相似度 Top-K → 计算指标
支持冷启动用户分组统计
用法：python evaluate_offline.py --feat_dir baseline_vectors --ratings prepared_ml25m/train_ratings.csv
"""
import os
import argparse
import numpy as np
import pandas as pd
from sklearn.model_selection import train_test_split
from collections import defaultdict

def load_ratings(csv_path):
    df = pd.read_csv(csv_path)
    # 格式：userId,movieId,rating,timestamp
    return df[['userId', 'movieId', 'rating']]

def split_users(ratings, test_size=0.2, seed=42):
    users = ratings['userId'].unique()
    train_u, test_u = train_test_split(users, test_size=test_size, random_state=seed)
    train_set = ratings[ratings['userId'].isin(train_u)]
    test_set = ratings[ratings['userId'].isin(test_u)]
    return train_set, test_set

def get_pos_items(test_ratings):
    """每个用户在测试集的正样本集合"""
    pos = defaultdict(set)
    for row in test_ratings.itertuples():
        pos[row.userId].add(row.movieId)
    return pos

def evaluate(feat_path, mid2idx, train_ratings, test_pos, K=10, weight_fav=5.0, weight_view=1.0):
    """
    feat_path: 电影向量文件 .npy (N, dim)
    mid2idx: 字典，movieId -> index
    train_ratings: 训练集评分 DataFrame
    test_pos: 测试集正样本 dict {userId: set(movieId)}
    """
    feats = np.load(feat_path)
    # 构建用户向量: 每用户取训练集中交互过的电影向量加权平均
    user_vecs = {}
    user_train = defaultdict(list)
    for row in train_ratings.itertuples():
        user_train[row.userId].append(row.movieId)

    for uid, mids in user_train.items():
        vecs = []
        wsum = 0.0
        for mid in mids:
            idx = mid2idx.get(mid)
            if idx is not None:
                # 假设所有训练交互等同权重（或者根据rating值加权，这里统一权重）
                vecs.append(feats[idx])
                wsum += 1.0
        if len(vecs) == 0:
            user_vecs[uid] = None
        else:
            user_vecs[uid] = np.mean(vecs, axis=0)

    # 评测
    precisions = []
    recalls = []
    ndcgs = []
    cold_start_stats = {'total': 0, 'precision': [], 'recall': []}

    # 预先计算所有电影向量用于快速相似度
    # 对每个用户计算
    for uid, true_set in test_pos.items():
        user_vec = user_vecs.get(uid, None)
        if user_vec is None:
            # 冷启动用户（训练集无交互） -> 直接跳过或记录为0
            cold_start_stats['total'] += 1
            continue
        # 计算与所有电影的余弦相似度
        sim = feats.dot(user_vec) / (np.linalg.norm(feats, axis=1) * np.linalg.norm(user_vec) + 1e-8)
        # 排除训练集中已交互的电影
        train_mids = set(user_train.get(uid, []))
        # 按相似度降序取前K个
        topk_indices = np.argpartition(-sim, K)[:K]
        topk_indices = topk_indices[np.argsort(-sim[topk_indices])]  # 排序
        topk_mids = [list(mid2idx.keys())[i] for i in topk_indices if list(mid2idx.keys())[i] not in train_mids]
        # 如果数量不足K，填充
        if len(topk_mids) < K:
            remain = K - len(topk_mids)
            # 从剩下的里面继续取
            for idx in range(len(sim)):
                mid_candidate = list(mid2idx.keys())[idx]
                if mid_candidate not in train_mids and mid_candidate not in topk_mids:
                    topk_mids.append(mid_candidate)
                    if len(topk_mids) == K:
                        break
        # 计算命中和NDCG
        hits = sum(1 for mid in topk_mids if mid in true_set)
        precisions.append(hits / K)
        recalls.append(hits / len(true_set) if len(true_set) > 0 else 0)
        # NDCG
        dcg = 0.0
        idcg = 0.0
        for i, mid in enumerate(topk_mids):
            rel = 1 if mid in true_set else 0
            dcg += rel / np.log2(i + 2)
        sorted_rels = sorted([1 if mid in true_set else 0 for mid in topk_mids], reverse=True)
        for i, rel in enumerate(sorted_rels):
            idcg += rel / np.log2(i + 2)
        ndcg = dcg / idcg if idcg > 0 else 0.0
        ndcgs.append(ndcg)

        # 冷启动判断（训练集交互≤4）
        if len(user_train[uid]) <= 4:
            cold_start_stats['total'] += 1
            cold_start_stats['precision'].append(hits / K)
            cold_start_stats['recall'].append(hits / len(true_set) if len(true_set) > 0 else 0)

    avg_p = np.mean(precisions) if precisions else 0
    avg_r = np.mean(recalls) if recalls else 0
    avg_n = np.mean(ndcgs) if ndcgs else 0
    cs_p = np.mean(cold_start_stats['precision']) if cold_start_stats['precision'] else 0
    cs_r = np.mean(cold_start_stats['recall']) if cold_start_stats['recall'] else 0

    return avg_p, avg_r, avg_n, cs_p, cs_r, cold_start_stats['total']

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--feat_dir", default="baseline_vectors", help="包含各方案 .npy 的目录")
    parser.add_argument("--ratings", default="prepared_ml25m/train_ratings.csv", help="全量评分文件")
    parser.add_argument("--movie_ids_path", default="out_feats/movie_ids.npy", help="原始电影ID列表（对齐顺序）")
    args = parser.parse_args()

    # 加载原始 movieId 列表（与向量文件顺序一致）
    movie_ids = np.load(args.movie_ids_path).astype(int)
    mid2idx = {mid: i for i, mid in enumerate(movie_ids)}

    # 加载评分
    ratings = load_ratings(args.ratings)
    train_ratings, test_ratings = split_users(ratings, test_size=0.2)

    test_pos = get_pos_items(test_ratings)

    # 四个方案
    methods = {
        "Text-Only": "text_only.npy",
        "Image-Only": "image_only.npy",
        "Concat": "concat.npy",
        "Attention (本文)": "attention.npy"
    }

    print("方案\tPrecision@10\tRecall@10\tNDCG@10\t冷启动P@10\t冷启动R@10\t冷启动用户数")
    for name, fname in methods.items():
        fpath = os.path.join(args.feat_dir, fname)
        p, r, ndcg, cs_p, cs_r, cs_num = evaluate(fpath, mid2idx, train_ratings, test_pos, K=10)
        print(f"{name}\t{p:.4f}\t{r:.4f}\t{ndcg:.4f}\t{cs_p:.4f}\t{cs_r:.4f}\t{cs_num}")

if __name__ == "__main__":
    main()