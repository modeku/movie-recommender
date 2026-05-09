import time
import requests

base = "http://localhost:8080"
# 假设推荐接口类似：/api/recommend/recForYou?userId=2
url = f"{base}/api/recommend/recForYou?userId=2"
times = []
for _ in range(100):
    start = time.perf_counter()
    resp = requests.get(url)
    elapsed = time.perf_counter() - start
    times.append(elapsed * 1000)
    # 可检查状态码
avg = sum(times)/len(times)
p99 = sorted(times)[int(0.99*len(times))]
print(f"平均: {avg:.1f} ms, P99: {p99:.1f} ms")