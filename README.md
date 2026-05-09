# CineU — 多模态电影推荐系统

基于跨模态注意力融合与离线向量检索的个性化电影推荐系统。该系统实现了“离线特征学习 + 在线向量检索”的轻量化架构，可在纯 CPU 环境下运行，个性化推荐响应约 137 ms，JVM 内存占用约 130 MB。

## 论文

本系统是毕业论文《基于多模态数据的个性化电影推荐系统的设计与实现》的工程实现，详见论文文件（可附链接或 docs 目录）。

## 项目结构

- `backend/` : Spring Boot 推荐服务
- `frontend/` : Vue3 前端页面
- `training/` : 离线训练脚本（数据处理、特征提取、模型训练、向量导出）
- `data-preprocessing/` : 数据预处理脚本（评分清洗、导入 MySQL 等）

## 数据集准备

本项目依赖两个公开数据集，请自行下载并放置到对应位置：

1. **MovieLens-25M**  
   https://grouplens.org/datasets/movielens/25m/

2. **TMDB 电影元数据**  
   需通过 TMDB API 获取，或使用 Kaggle 镜像：  
   https://www.kaggle.com/datasets/tmdb/tmdb-movie-metadata

下载后按照 `training/` 目录下的脚本说明进行数据预处理和特征提取。

## 生成电影向量文件

离线训练完成后，将生成的以下文件复制到 `backend/src/main/resources/` 目录：

- `fused_feats.npy`（电影融合向量，约 90 MB）
- `movie_info.json`（电影元数据，约 32 MB）
- `item_map.json`（电影 ID 到索引映射）

> 这些文件因体积过大而未包含在仓库中，请自行生成或从发布页下载（如有）。

## 快速开始

### 后端

```bash
cd backend/movie-recommend-backend
mvn spring-boot:run
