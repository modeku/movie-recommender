package org.example.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.entity.Movie;
import org.example.entity.RecommendFeedback;
import org.example.entity.RecommendResult;
import org.example.entity.User;
import org.example.entity.UserProfile;
import org.example.mapper.FavoriteMapper;
import org.example.mapper.RecommendFeedbackMapper;
import org.example.mapper.SearchHistoryMapper;
import org.example.mapper.UserBrowseHistoryMapper;
import org.example.mapper.UserMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendService {

    private final FavoriteMapper favoriteMapper;
    private final UserBrowseHistoryMapper browseHistoryMapper;
    private final SearchHistoryMapper searchHistoryMapper;
    private final UserMapper userMapper;
    private final JdbcTemplate jdbcTemplate;
    private final RecommendFeedbackMapper feedbackMapper;

    public RecommendService(FavoriteMapper favoriteMapper,
                            UserBrowseHistoryMapper browseHistoryMapper,
                            SearchHistoryMapper searchHistoryMapper,
                            UserMapper userMapper,
                            JdbcTemplate jdbcTemplate,
                            RecommendFeedbackMapper feedbackMapper) {
        this.favoriteMapper = favoriteMapper;
        this.browseHistoryMapper = browseHistoryMapper;
        this.searchHistoryMapper = searchHistoryMapper;
        this.userMapper = userMapper;
        this.jdbcTemplate = jdbcTemplate;
        this.feedbackMapper = feedbackMapper;
    }

    private float[][] fusedFeats;
    private Map<Integer, Integer> mid2idx;
    private List<Movie> allMovies;

    private static final double SIM_THRESHOLD = 0.15;
    private static final int MAX_PER_GENRE = 3;

    private static final float WEIGHT_NORMAL_VIEW = 1.0f;
    private static final float WEIGHT_FAVORITE    = 5.0f;
    private static final float WEIGHT_CLICK       = 3.0f;   // 点击反馈权重
    private static final float WEIGHT_SEARCH      = 2.0f;   // 搜索匹配权重

    private static final int AUTO_BECOME_OLD_USER = 5;

    @PostConstruct
    public void init() {
        try {
            System.out.println("=== 推荐系统初始化开始 ===");

            ObjectMapper mapper = new ObjectMapper();
            InputStream movieStream = new ClassPathResource("movie_info.json").getInputStream();
            allMovies = mapper.readValue(movieStream, new TypeReference<List<Movie>>() {});
            System.out.println("加载电影数量：" + allMovies.size());

            mid2idx = new HashMap<>();
            for (int i = 0; i < allMovies.size(); i++) {
                mid2idx.put(allMovies.get(i).getMovieId().intValue(), i);
            }

            InputStream featStream = new ClassPathResource("fused_feats_cosine.npy").getInputStream();
            fusedFeats = NpyLoader.readFloat2D(featStream);
            System.out.println("加载BPR向量完成，向量数量：" + fusedFeats.length);
            System.out.println("=== 推荐系统初始化成功 ===");

        } catch (Exception e) {
            System.out.println("推荐系统初始化失败！");
            e.printStackTrace();
        }
    }

    public List<Integer> getBrowseHistory(Integer userId) {
        return browseHistoryMapper.getRecentBrowseIds(userId, 15);
    }

    public List<Integer> getFavoriteHistory(Integer userId) {
        return favoriteMapper.getFavoriteMovieIdsByUserId(userId);
    }

    public List<String> getSearchHistory(Integer userId) {
        return searchHistoryMapper.getRecentSearchWord(userId);
    }

    private boolean isNewUser(Integer userId) {
        User user = userMapper.getUserById(userId);
        if (user == null) {
            return true;
        }

        Map<Integer, Float> behaviors = getUserBehaviorWithWeight(userId);
        int totalBehavior = behaviors.size();

        boolean newUser = user.isNewUser();

        if (newUser && totalBehavior >= AUTO_BECOME_OLD_USER) {
            System.out.println("用户行为达标，自动升级为老用户");
            userMapper.updateNewUserStatus(userId, false);
            newUser = false;
        }

        System.out.println("用户 ID：" + userId + " | 是否新用户：" + newUser);
        return newUser;
    }

    public UserProfile buildUserProfile(Integer userId) {
        List<Integer> history = getFavoriteHistory(userId);
        if (history == null || history.isEmpty()) {
            history = getBrowseHistory(userId);
        }
        if (history == null || history.isEmpty()) return new UserProfile();

        Map<String, Integer> genreCount = new HashMap<>();
        Map<String, Integer> actorCount = new HashMap<>();
        Map<String, Integer> directorCount = new HashMap<>();

        for (Integer mid : history) {
            Movie m = getMovieById(mid);
            if (m == null) continue;

            if (m.getGenres_x() != null && !m.getGenres_x().isEmpty()) {
                for (String g : m.getGenres_x().split(",")) {
                    String genre = g.trim();
                    if (!genre.isEmpty() && !genre.equals("(no genres listed)")) {
                        genreCount.put(genre, genreCount.getOrDefault(genre, 0) + 1);
                    }
                }
            }

            if (m.getActors() != null && !m.getActors().isEmpty()) {
                String[] actorArr = m.getActors().split(",");
                for (int i = 0; i < Math.min(3, actorArr.length); i++) {
                    String actor = actorArr[i].trim();
                    if (!actor.isEmpty()) {
                        actorCount.put(actor, actorCount.getOrDefault(actor, 0) + 1);
                    }
                }
            }

            if (m.getDirector() != null && !m.getDirector().isEmpty()) {
                String director = m.getDirector().trim();
                if (!director.isEmpty()) {
                    directorCount.put(director, directorCount.getOrDefault(director, 0) + 1);
                }
            }
        }

        UserProfile p = new UserProfile();
        p.setGenres(topN(genreCount, 3));
        p.setActors(topN(actorCount, 2));
        p.setDirectors(topN(directorCount, 2));

        System.out.println("[用户画像] 偏好类型：" + p.getGenres());
        System.out.println("[用户画像] 偏好演员：" + p.getActors());
        System.out.println("[用户画像] 偏好导演：" + p.getDirectors());
        return p;
    }

    private float[] buildWeightedUserVector(Map<Integer, Float> movieWeightMap) {
        if (movieWeightMap == null || movieWeightMap.isEmpty()) return null;

        int dim = fusedFeats[0].length;
        float[] sumVec = new float[dim];
        float totalWeight = 0.0f;

        for (Map.Entry<Integer, Float> entry : movieWeightMap.entrySet()) {
            Integer mid = entry.getKey();
            Float weight = entry.getValue();

            Integer idx = mid2idx.get(mid);
            if (idx == null) continue;

            float[] vec = fusedFeats[idx];
            for (int i = 0; i < dim; i++) {
                sumVec[i] += vec[i] * weight;
            }
            totalWeight += weight;
        }

        if (totalWeight > 0) {
            for (int i = 0; i < dim; i++) {
                sumVec[i] /= totalWeight;
            }
            float norm = 0;
            for (int i = 0; i < dim; i++) {
                norm += sumVec[i] * sumVec[i];
            }
            norm = (float) Math.sqrt(norm);
            if (norm > 1e-8) {
                for (int i = 0; i < dim; i++) {
                    sumVec[i] /= norm;
                }
            }
        }

        System.out.println("[加权向量] 参与电影：" + movieWeightMap.size() + " 部 | 总权重：" + totalWeight);
        return sumVec;
    }

    private List<Integer> findMoviesByKeyword(String keyword) {
        String lowerKeyword = keyword.toLowerCase();
        return allMovies.stream()
                .filter(m -> {
                    if (m.getTitle_x() != null && m.getTitle_x().toLowerCase().contains(lowerKeyword)) return true;
                    if (m.getTitle_y() != null && m.getTitle_y().toLowerCase().contains(lowerKeyword)) return true;
                    if (m.getKeywords() != null && m.getKeywords().toLowerCase().contains(lowerKeyword)) return true;
                    return false;
                })
                .map(Movie::getMovieId)
                .map(Long::intValue)
                .distinct()
                .limit(3)
                .collect(Collectors.toList());
    }

    public Map<Integer, Float> getUserBehaviorWithWeight(Integer userId) {
        Map<Integer, Float> weightMap = new HashMap<>();

        List<Integer> browse = getBrowseHistory(userId);
        List<Integer> fav = getFavoriteHistory(userId);

        if (browse != null) {
            for (Integer mid : browse) {
                weightMap.put(mid, weightMap.getOrDefault(mid, 0f) + WEIGHT_NORMAL_VIEW);
            }
        }

        if (fav != null) {
            for (Integer mid : fav) {
                weightMap.put(mid, weightMap.getOrDefault(mid, 0f) + WEIGHT_FAVORITE);
            }
        }

        List<RecommendFeedback> feedbacks = feedbackMapper.getRecentByUserId(userId.longValue(), 7);
        if (feedbacks != null) {
            for (RecommendFeedback fb : feedbacks) {
                if (fb.getMovieId() == null) continue;
                int mid = fb.getMovieId().intValue();
                if ("click".equals(fb.getAction())) {
                    float oldWeight = weightMap.getOrDefault(mid, 0f);
                    weightMap.put(mid, oldWeight + WEIGHT_CLICK);
                }
            }
        }

        List<String> searchWords = getSearchHistory(userId);
        if (searchWords != null && !searchWords.isEmpty()) {
            List<String> recentWords = searchWords.stream().limit(5).collect(Collectors.toList());
            for (String word : recentWords) {
                if (word == null || word.trim().isEmpty()) continue;
                List<Integer> matchedMovieIds = findMoviesByKeyword(word.trim());
                for (Integer mid : matchedMovieIds) {
                    weightMap.put(mid, weightMap.getOrDefault(mid, 0f) + WEIGHT_SEARCH);
                }
            }
        }

        System.out.println("[行为加权] 有效行为电影：" + weightMap.size() + " 部 (含浏览/收藏/反馈/搜索)");
        return weightMap;
    }

    private float sim(float[] a, float[] b) {
        if (a == null || b == null) return 0;
        float dot = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
        }
        float s = dot;
        if (s >= 0.995) s = 0.85f + (s - 0.995f) * 20;
        else if (s >= 0.99) s = 0.75f + (s - 0.99f) * 20;
        else if (s >= 0.9) s = 0.6f + (s - 0.9f) * 1.66f;
        return Math.max(0, Math.min(0.98f, s));
    }

    public List<Movie> hotMovies() {
        String sql = "SELECT *, score * 0.8 + (IF(release_date IS NULL OR release_date = '', 1990, YEAR(release_date)) - 1990) * 0.02 AS hot_score " +
                "FROM movie_detail WHERE score > 3.8 " +
                "ORDER BY hot_score DESC, RAND() LIMIT 12";
        List<Movie> hot = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Movie.class));
        System.out.println("[高分热门] " + hot.size() + " 部");
        return hot;
    }

    public List<Movie> recByFavorite(Integer userId) {
        List<Integer> fav = getFavoriteHistory(userId);
        if (fav == null || fav.isEmpty()) return new ArrayList<>();

        Map<Integer, Float> wm = new HashMap<>();
        for (Integer mid : fav) wm.put(mid, WEIGHT_FAVORITE);
        List<Movie> res = simRec(buildWeightedUserVector(wm), fav, 10);
        System.out.println("[收藏推荐] " + res.size() + " 部");
        return res;
    }

    // ========== 修改后的相似推荐，基于最近3部浏览电影 ==========
    public List<Movie> recByLastView(Integer userId) {
        List<Integer> hist = getBrowseHistory(userId);
        if (hist == null || hist.isEmpty()) return new ArrayList<>();

        // 取最近3部浏览电影作为源
        List<Integer> sourceMovies = hist.stream().limit(3).collect(Collectors.toList());
        Set<Integer> excludeSet = new HashSet<>(hist); // 排除所有浏览过的
        excludeSet.addAll(getFavoriteHistory(userId));

        // 为避免重复电影，使用 movieId 作为 key 保存最佳匹配（相似度最高、保留源电影标题）
        Map<Integer, Movie> candidateMap = new LinkedHashMap<>(); // 保持顺序

        for (Integer sourceId : sourceMovies) {
            float[] sourceVec = getVec(sourceId);
            if (sourceVec == null) continue;
            Movie sourceMovie = getMovieById(sourceId);
            String sourceTitle = sourceMovie != null ? sourceMovie.getTitle_x() : "未知电影";

            // 为当前源电影找相似电影（最多贡献4部）
            List<Movie> simMovies = simRec(sourceVec, new ArrayList<>(excludeSet), 4);
            for (Movie m : simMovies) {
                if (!candidateMap.containsKey(m.getMovieId().intValue())) {
                    m.setReason("与《" + sourceTitle + "》相似");
                    candidateMap.put(m.getMovieId().intValue(), m);
                }
            }
        }

        List<Movie> result = new ArrayList<>(candidateMap.values());
        // 按匹配度排序（如果仍然有）
        result.sort(Comparator.comparingDouble((Movie m) -> m.getMatchScore() != null ? m.getMatchScore() : 0).reversed());
        if (result.size() > 8) result = result.subList(0, 8);

        System.out.println("[相似推荐] " + result.size() + " 部 (基于最近 " + sourceMovies.size() + " 部浏览)");
        return result;
    }

    public List<Movie> recForYou(Integer userId) {
        Map<Integer, Float> weightMap = getUserBehaviorWithWeight(userId);
        if (weightMap.isEmpty()) return new ArrayList<>();

        Set<Integer> exclude = new HashSet<>();
        exclude.addAll(getBrowseHistory(userId));
        exclude.addAll(getFavoriteHistory(userId));

        List<Movie> res = simRec(buildWeightedUserVector(weightMap), new ArrayList<>(exclude), 12);
        System.out.println("[为你推荐] " + res.size() + " 部");
        return res;
    }

    private List<Movie> simRec(float[] userVec, List<Integer> exclude, int top) {
        if (userVec == null) return new ArrayList<>();
        Set<Integer> excludeSet = new HashSet<>(exclude);

        return allMovies.parallelStream()
                .filter(m -> {
                    Integer idx = mid2idx.get(m.getMovieId().intValue());
                    return idx != null && !excludeSet.contains(m.getMovieId().intValue());
                })
                .map(m -> {
                    Integer idx = mid2idx.get(m.getMovieId().intValue());
                    float s = sim(userVec, fusedFeats[idx]);
                    return new MovieScore(m, s);
                })
                .filter(ms -> ms.getScore() >= SIM_THRESHOLD)
                .sorted(Comparator.comparingDouble(MovieScore::getScore).reversed())
                .limit(top)
                .peek(ms -> ms.getMovie().setMatchScore(ms.getScore()))
                .map(MovieScore::getMovie)
                .collect(Collectors.toList());
    }

    private float[] getVec(Integer mid) {
        Integer idx = mid2idx.get(mid);
        return idx == null ? null : fusedFeats[idx];
    }

    private void attachReasons(List<Movie> movies, UserProfile profile) {
        if (movies == null || movies.isEmpty() || profile == null) return;

        Set<String> preferGenres = new HashSet<>(profile.getGenres());
        Set<String> preferActors = new HashSet<>(profile.getActors());
        Set<String> preferDirectors = new HashSet<>(profile.getDirectors());

        for (Movie movie : movies) {
            String reason = null;

            if (movie.getDirector() != null && preferDirectors.contains(movie.getDirector().trim())) {
                reason = "你喜爱的导演 " + movie.getDirector().trim() + " 执导";
            }
            if (reason == null && movie.getActors() != null) {
                String[] actors = movie.getActors().split(",");
                for (int i = 0; i < Math.min(3, actors.length); i++) {
                    String actor = actors[i].trim();
                    if (!actor.isEmpty() && preferActors.contains(actor)) {
                        reason = "你喜爱的演员 " + actor + " 出演";
                        break;
                    }
                }
            }
            if (reason == null && movie.getGenres_x() != null) {
                for (String g : movie.getGenres_x().split(",")) {
                    String genre = g.trim();
                    if (!genre.isEmpty() && preferGenres.contains(genre)) {
                        reason = "符合你偏好的类型 " + genre;
                        break;
                    }
                }
            }

            if (reason == null) {
                Double score = movie.getMatchScore();
                if (score != null) {
                    if (score >= 0.7) {
                        reason = "高匹配度推荐";
                    } else if (score >= 0.4) {
                        reason = "你可能感兴趣";
                    } else if (score >= 0.2) {
                        reason = "探索新类型";
                    } else {
                        reason = "冷门佳片发现";
                    }
                } else {
                    reason = "你可能感兴趣";
                }
            }

            movie.setReason(reason);
        }
    }

    public void saveFeedback(Long userId, Long movieId, String action, String recommendType, Double matchScore) {
        RecommendFeedback feedback = new RecommendFeedback();
        feedback.setUserId(userId);
        feedback.setMovieId(movieId);
        feedback.setAction(action);
        feedback.setRecommendType(recommendType);
        feedback.setMatchScore(matchScore);
        feedbackMapper.insert(feedback);
        System.out.println("[反馈记录] 用户" + userId + " 电影" + movieId + " " + action);
    }

    public RecommendResult getFullRecommend(Integer userId) {
        System.out.println("\n--- 开始为用户【" + userId + "】生成推荐 ---");

        RecommendResult r = new RecommendResult();
        r.setHot(hotMovies());

        boolean newUser = isNewUser(userId);
        UserProfile profile = buildUserProfile(userId);
        List<Integer> browseHistory = getBrowseHistory(userId);

        if (newUser) {
            r.setSimilar(new ArrayList<>());
            r.setFavorite(new ArrayList<>());
            r.setLastMovieName("");
        } else {
            // 相似推荐已经为每部电影设置了个性化理由，无需再覆盖
            List<Movie> similar = recByLastView(userId);
            r.setSimilar(similar);

            List<Movie> favoriteRec = recByFavorite(userId);
            for (Movie m : favoriteRec) {
                m.setReason("基于你的收藏偏好");
            }
            r.setFavorite(favoriteRec);

            if (browseHistory != null && !browseHistory.isEmpty()) {
                Movie last = getMovieById(browseHistory.get(0));
                r.setLastMovieName(last != null ? last.getTitle_x() : "");
            }
        }

        List<Movie> forYou = recForYou(userId);
        attachReasons(forYou, profile);
        r.setMovies(forYou);

        r.setProfile(profile.getGenres());
        r.setActors(profile.getActors());
        r.setDirectors(profile.getDirectors());

        System.out.println("--- 推荐完成 --- 为你：" + r.getMovies().size()
                + " | 相似：" + r.getSimilar().size()
                + " | 收藏：" + r.getFavorite().size() + "\n");

        return r;
    }

    public RecommendResult getRecommendForUser(Integer userId) {
        return getFullRecommend(userId);
    }

    private Movie getMovieById(Integer mid) {
        for (Movie m : allMovies) if (m.getMovieId().intValue() == mid) return m;
        return null;
    }

    private List<String> topN(Map<String, Integer> map, int n) {
        return map.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    static class MovieScore {
        Movie movie; double score;
        public MovieScore(Movie m, double s) { movie = m; score = s; }
        public Movie getMovie() { return movie; }
        public double getScore() { return score; }
    }
}