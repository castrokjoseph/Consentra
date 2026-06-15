-- Consentra Database Migration V011
-- Seed Data: Initial badges, share templates

-- ============================================
-- SEED BADGES
-- ============================================
INSERT INTO badges (badge_name, badge_type, description, requirement_type, requirement_value, display_order) VALUES
-- Streak Badges
('First Step', 'streak', 'Complete your first activity', 'streak', 1, 1),
('Week Warrior', 'streak', 'Maintain a 7-day streak', 'streak', 7, 2),
('Fortnight Fighter', 'streak', 'Maintain a 14-day streak', 'streak', 14, 3),
('Monthly Master', 'streak', 'Maintain a 30-day streak', 'streak', 30, 4),
('Quarterly Champion', 'streak', 'Maintain a 90-day streak', 'streak', 90, 5),
('Half Year Hero', 'streak', 'Maintain a 180-day streak', 'streak', 180, 6),
('Annual Achiever', 'streak', 'Maintain a 365-day streak', 'streak', 365, 7),

-- Consistency Badges
('Consistent Starter', 'consistency', 'Achieve 50% weekly consistency', 'consistency_score', 50, 10),
('Reliable Regular', 'consistency', 'Achieve 70% weekly consistency', 'consistency_score', 70, 11),
('Discipline Master', 'consistency', 'Achieve 90% weekly consistency', 'consistency_score', 90, 12),
('Perfect Week', 'consistency', 'Achieve 100% weekly consistency', 'consistency_score', 100, 13),

-- Activity Badges
('Multi-Tasker', 'activity', 'Track 5 different activities', 'activity_count', 5, 20),
('Habit Builder', 'activity', 'Track 10 different activities', 'activity_count', 10, 21),
('Routine Architect', 'activity', 'Track 20 different activities', 'activity_count', 20, 22),

-- Focus Badges
('Focus Starter', 'focus', 'Complete 10 focus sessions', 'session_count', 10, 30),
('Deep Worker', 'focus', 'Complete 50 focus sessions', 'session_count', 50, 31),
('Focus Master', 'focus', 'Complete 100 focus sessions', 'session_count', 100, 32),
('Marathon Mind', 'focus', 'Complete a 2-hour focus session', 'session_duration', 120, 33),

-- Social Badges
('Community Member', 'social', 'Share your first report', 'share_count', 1, 40),
('Inspiration', 'social', 'Get 10 followers', 'follower_count', 10, 41),
('Influencer', 'social', 'Get 100 followers', 'follower_count', 100, 42),

-- Special Badges
('Early Adopter', 'special', 'Joined during early access', 'special', 0, 50),
('Comeback King', 'special', 'Rebuilt a streak after losing it', 'special', 0, 51);

-- ============================================
-- SEED SHARE TEMPLATES
-- ============================================
INSERT INTO share_templates (name, template_type, category, configuration_json, display_order) VALUES
('Minimal Streak', 'streak', 'minimal', '{"style": "minimal", "showActivity": true, "showDays": true, "colorScheme": "dark"}', 1),
('Bold Streak', 'streak', 'bold', '{"style": "bold", "showActivity": true, "showDays": true, "colorScheme": "gradient"}', 2),
('Clean Consistency', 'consistency', 'minimal', '{"style": "minimal", "showPercentage": true, "showPeriod": true}', 3),
('Weekly Summary Card', 'summary', 'card', '{"style": "card", "period": "weekly", "showActivities": true, "showFocusTime": true}', 4),
('Monthly Report', 'summary', 'report', '{"style": "report", "period": "monthly", "showChart": true, "showTopActivities": true}', 5),
('Achievement Showcase', 'badge', 'showcase', '{"style": "showcase", "showDate": true, "showDescription": true}', 6),
('Focus Time Card', 'focus', 'minimal', '{"style": "minimal", "showHours": true, "showSessions": true}', 7),
('Story Format', 'story', 'vertical', '{"style": "vertical", "aspectRatio": "9:16", "animated": false}', 8);
