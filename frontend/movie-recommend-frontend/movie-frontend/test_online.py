import time
import requests

base = "http://localhost:8080"
endpoints = {
    "热门推荐": "/api/recommend/hot",
    "相似推荐": "/api/recommend/similar?userId=2",
    "收藏推荐": "/api/recommend/favorite?userId=2",
    "个性化推荐": "/api/recommend/user?userId=2"
}

for name, path in endpoints.items():
    url = f"{base}{path}"
    times = []
    for _ in range(100):   # 冷启动过后取100次
        start = time.perf_counter()
        resp = requests.get(url)
        elapsed = time.perf_counter() - start
        times.append(elapsed * 1000)
    avg = sum(times) / len(times)
    p99 = sorted(times)[int(0.99 * len(times))]
    print(f"{name:　<8} 平均 {avg:.1f} ms, P99 {p99:.1f} ms")