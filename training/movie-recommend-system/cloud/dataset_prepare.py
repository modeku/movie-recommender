import os
import numpy as np
import pandas as pd


class MovieDatasetPreparer:
    def __init__(self, root_dir="/MRS/movie-recommend-system/cloud"):
        # 基础路径配置（统一管理，修改只改这里）
        self.root_dir = root_dir
        self.feature_dir = os.path.join(root_dir, "out_feats")
        self.ml25m_dir = os.path.join(root_dir, "data/ml-25m")
        self.output_dir = os.path.join(root_dir, "prepared_ml25m")

        # 自动创建输出目录
        os.makedirs(self.output_dir, exist_ok=True)

    def load_tmdb_features(self):
        """加载本地全部TMDB电影ID与特征"""
        print("1️⃣ 加载本地 TMDB 电影特征ID...")
        tmdb_ids = np.load(os.path.join(self.feature_dir, "movie_ids.npy")).astype(int)
        tmdb_set = set(tmdb_ids)
        print(f"✅ TMDB 总电影数量：{len(tmdb_ids)}")
        return tmdb_ids, tmdb_set

    def load_ml25m_mapping(self):
        """加载MovieLens25M官方ID映射表"""
        print("\n2️⃣ 加载 MovieLens-25M 官方ID映射...")
        links = pd.read_csv(os.path.join(self.ml25m_dir, "links.csv"))
        links = links.dropna(subset=["tmdbId"])
        links["tmdbId"] = links["tmdbId"].astype(int)
        print(f"✅ 映射表总条目：{len(links)}")
        return links

    def align_movie_ids(self, links, tmdb_set):
        """双向精准ID对齐"""
        print("\n3️⃣ 执行 ML-ID ↔ TMDB-ID 对齐...")
        aligned_df = links[links["tmdbId"].isin(tmdb_set)].copy()
        print(f"🎯 对齐成功、可训练电影：{len(aligned_df)} 部")
        return aligned_df

    def build_index_dict(self, aligned_df, tmdb_ids):
        """构建全局索引映射字典"""
        print("\n4️⃣ 构建索引映射字典...")
        mlid_to_tmdb = dict(zip(aligned_df["movieId"], aligned_df["tmdbId"]))
        tmdb_to_feature_idx = {int(mid): idx for idx, mid in enumerate(tmdb_ids)}
        print("✅ 映射字典构建完成")
        return mlid_to_tmdb, tmdb_to_feature_idx

    def filter_valid_ratings(self, mlid_to_tmdb):
        """过滤出有效可用于训练的评分数据"""
        print("\n5️⃣ 加载&过滤用户评分数据...")
        ratings = pd.read_csv(os.path.join(self.ml25m_dir, "ratings.csv"))
        valid_ratings = ratings[ratings["movieId"].isin(mlid_to_tmdb)]
        print(f"✅ 有效训练评分总数：{len(valid_ratings):,} 条")
        return valid_ratings

    def save_all_output(self, aligned_df, valid_ratings, mlid_to_tmdb, tmdb_to_feature_idx):
        """永久保存全部预处理结果"""
        print("\n6️⃣ 保存预处理成品文件...")
        aligned_df.to_csv(os.path.join(self.output_dir, "aligned_movies.csv"), index=False)
        valid_ratings.to_csv(os.path.join(self.output_dir, "train_ratings.csv"), index=False)
        np.save(os.path.join(self.output_dir, "mlid_to_tmdb.npy"), mlid_to_tmdb)
        np.save(os.path.join(self.output_dir, "tmdb_to_feature_index.npy"), tmdb_to_feature_idx)
        print(f"✅ 所有文件已保存至：{self.output_dir}")

    def run_full_pipeline(self):
        """一键执行完整预处理流水线"""
        print("======= 开始全量数据集预处理流水线 =======\n")
        tmdb_ids, tmdb_set = self.load_tmdb_features()
        links = self.load_ml25m_mapping()
        aligned_df = self.align_movie_ids(links, tmdb_set)
        mlid_to_tmdb, tmdb_to_feature_idx = self.build_index_dict(aligned_df, tmdb_ids)
        valid_ratings = self.filter_valid_ratings(mlid_to_tmdb)
        self.save_all_output(aligned_df, valid_ratings, mlid_to_tmdb, tmdb_to_feature_idx)
        print("\n======= 🎉 预处理流水线 100% 全部完成 =======")
        print("💡 训练集：对齐后的带评分电影")
        print("💡 冷启动库：全部45463部全量TMDB电影特征")


if __name__ == "__main__":
    # 实例化并一键运行
    preparer = MovieDatasetPreparer()
    preparer.run_full_pipeline()