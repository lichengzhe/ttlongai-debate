USE debate;

-- 插入测试用户
INSERT INTO user (name, avatar, level, level_name) VALUES
('张小明', NULL, 5, '思辨达人'),
('李小红', NULL, 2, '思辨新手'),
('王大力', NULL, 8, '思辨专家'),
('陈小美', NULL, 6, '思辨达人');

-- 插入辩题
INSERT INTO topic (title, description, difficulty, category, is_hot, participant_count, opinion_count) VALUES
('AI是否会取代人类的创造力？', '探讨人工智能在艺术创作、文学写作等领域的应用，以及人类创造力的独特性和不可替代性。', 'medium', 'hot', TRUE, 156, 89),
('传统教育模式是否已经过时？', '分析传统教育模式在数字化时代的适应性。', 'easy', 'hot', TRUE, 98, 67),
('社交媒体是否在削弱真实社交能力？', '探讨社交媒体对人际交往的影响。', 'easy', 'hot', TRUE, 124, 78),
('人工智能发展是否应该受到伦理限制？', 'AI技术快速发展，你认为是否应该设置伦理边界来限制其发展？', 'medium', 'hot', TRUE, 89, 56);

-- 插入观点
INSERT INTO opinion (topic_id, user_id, stance, content, like_count, reply_count) VALUES
(1, 1, 'support', 'AI确实在创作领域展现出了惊人的能力，比如AI绘画、AI写作等。但我认为AI只是工具，真正的创造力来源于人类的情感和体验。', 23, 5),
(1, 2, 'oppose', '我不同意这个观点。AI虽然能生成内容，但它缺乏真正的情感和生活体验。人类的创造力是独特的。', 18, 3),
(1, 3, 'support', '从技术发展的角度看，AI的创作能力确实在不断提升。但我们需要区分"生成"和"创造"。', 31, 8),
(1, 4, 'oppose', '我认为AI永远无法取代人类的创造力，因为创造力不仅仅是技术问题，更是哲学问题。', 27, 6);
